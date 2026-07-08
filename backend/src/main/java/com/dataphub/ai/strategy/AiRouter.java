package com.dataphub.ai.strategy;

import cn.hutool.crypto.SecureUtil;
import com.dataphub.ai.models.ModelConfig;
import com.dataphub.ai.models.ModelConfigService;
import com.dataphub.ai.monitor.AiCallRecordService;
import com.dataphub.ai.skills.Skill;
import com.dataphub.ai.skills.SkillInput;
import com.dataphub.ai.skills.SkillOutput;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Slf4j
@Component
@RequiredArgsConstructor
public class AiRouter {

    private static final long LLM_TIMEOUT_SECONDS = 60;

    private final CacheStrategy cacheStrategy;
    private final RuleStrategy ruleStrategy;
    private final FallbackManager fallbackManager;
    private final ModelConfigService modelConfigService;
    private final AiCallRecordService aiCallRecordService;

    @Qualifier("aiExecutor")
    private final Executor aiExecutor;

    @Value("${datahub.ai.enabled:false}")
    private boolean aiEnabled;

    private final Map<String, Skill<SkillInput>> skillMap = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    public void registerSkill(String name, Skill<?> skill) {
        skillMap.put(name, (Skill<SkillInput>) skill);
    }

    public SkillOutput route(String skillName, SkillInput input) {
        long startTime = System.currentTimeMillis();
        SkillOutput result = doRoute(skillName, input, startTime);
        // 统一记录调用日志
        aiCallRecordService.recordCall(
                skillName,
                result.getModel(),
                result.getSuccess() != null && result.getSuccess(),
                result.getInputTokens(),
                result.getOutputTokens(),
                result.getLatencyMs() != null ? result.getLatencyMs() : 0,
                result.getSuccess() != null && !result.getSuccess() ? result.getContent() : null,
                input.getContent(),
                result.getContent()
        );
        return result;
    }

    private SkillOutput doRoute(String skillName, SkillInput input, long startTime) {
        Skill<SkillInput> skill = skillMap.get(skillName);
        if (skill == null) {
            return SkillOutput.builder()
                    .success(false)
                    .content("Skill not found: " + skillName)
                    .build();
        }

        String cacheKey = buildCacheKey(skillName, input);
        String modelKey = input.getTenantId() + ":" + skillName;

        SkillOutput result = tryCache(cacheKey);
        if (result != null) {
            result.setStrategyLevel("CACHE");
            result.setLatencyMs(System.currentTimeMillis() - startTime);
            log.debug("AI路由命中缓存: {}", skillName);
            return result;
        }

        result = tryRules(skillName, input);
        if (result != null) {
            cacheStrategy.put(cacheKey, result.getContent());
            result.setStrategyLevel("RULE");
            result.setLatencyMs(System.currentTimeMillis() - startTime);
            log.debug("AI路由命中规则: {}", skillName);
            return result;
        }

        // L3 小模型层：优先尝试小模型（成本低、速度快，适合简单任务）
        if (aiEnabled && !fallbackManager.isDegraded(modelKey)) {
            result = trySmallModel(skillName, skill, input);
            if (result != null && result.getSuccess()) {
                cacheStrategy.put(cacheKey, result.getContent());
                fallbackManager.recordSuccess(modelKey);
                result.setStrategyLevel("SMALL_MODEL");
                result.setLatencyMs(System.currentTimeMillis() - startTime);
                log.debug("AI路由命中小模型: {}, 模型: {}", skillName, result.getModel());
                return result;
            }
            // 小模型失败不计数为 degraded，让大模型有机会处理
        }

        // L4 大模型层
        if (!aiEnabled || fallbackManager.isDegraded(modelKey)) {
            result = SkillOutput.builder()
                    .success(false)
                    .content("AI 服务暂不可用，请稍后再试或使用规则模式")
                    .fallback(true)
                    .strategyLevel("FALLBACK")
                    .latencyMs(System.currentTimeMillis() - startTime)
                    .build();
            return result;
        }

        result = trySkill(skillName, skill, input);
        if (result != null && result.getSuccess()) {
            cacheStrategy.put(cacheKey, result.getContent());
            fallbackManager.recordSuccess(modelKey);
            result.setStrategyLevel("MODEL");
            result.setLatencyMs(System.currentTimeMillis() - startTime);
            log.debug("AI路由命中大模型: {}, 模型: {}", skillName, result.getModel());
            return result;
        }

        fallbackManager.recordFailure(modelKey);
        result = tryRules(skillName, input);
        if (result != null) {
            result.setFallback(true);
            result.setStrategyLevel("RULE_FALLBACK");
            result.setLatencyMs(System.currentTimeMillis() - startTime);
            log.warn("模型调用失败，降级到规则引擎: {}", skillName);
            return result;
        }

        return SkillOutput.builder()
                .success(false)
                .content("AI 服务不可用，且规则引擎也无法处理此请求")
                .fallback(true)
                .strategyLevel("ALL_FAILED")
                .latencyMs(System.currentTimeMillis() - startTime)
                .build();
    }

    private SkillOutput tryCache(String cacheKey) {
        String cached = cacheStrategy.get(cacheKey);
        if (cached != null) {
            return SkillOutput.builder()
                    .content(cached)
                    .success(true)
                    .model("cache")
                    .build();
        }
        return null;
    }

    private SkillOutput tryRules(String skillName, SkillInput input) {
        return ruleStrategy.tryRules(skillName, input);
    }

    private SkillOutput trySkill(String skillName, Skill<SkillInput> skill, SkillInput input) {
        try {
            ModelConfig modelConfig = modelConfigService.getLargeModel(input.getTenantId());
            if (modelConfig == null) {
                return null;
            }
            CompletableFuture<SkillOutput> future = CompletableFuture.supplyAsync(() ->
                    skill.execute(input, modelConfig), aiExecutor
            );
            return future.orTimeout(LLM_TIMEOUT_SECONDS, TimeUnit.SECONDS).exceptionally(ex -> {
                if (ex.getCause() instanceof TimeoutException) {
                    log.error("LLM调用超时: skillName={}", skillName);
                } else {
                    log.error("LLM调用超时或异常: skillName={}", skillName, ex);
                }
                return SkillOutput.builder()
                        .success(false)
                        .content("LLM 调用超时或异常: " + ex.getMessage())
                        .fallback(true)
                        .build();
            }).join();
        } catch (Exception e) {
            log.error("trySkill异常: skillName={}", skillName, e);
            return null;
        }
    }

    /**
     * L3 小模型层尝试：用 modelType=small 的模型执行
     * 仅当 Skill.recommendModelType() 返回 "small" 或 "any" 时尝试
     */
    private SkillOutput trySmallModel(String skillName, Skill<SkillInput> skill, SkillInput input) {
        try {
            // Skill 推荐大模型的，跳过小模型层
            String recommend = skill.recommendModelType();
            if ("large".equalsIgnoreCase(recommend)) {
                return null;
            }
            ModelConfig smallModel = modelConfigService.getSmallModel(input.getTenantId());
            if (smallModel == null) {
                return null;
            }
            log.debug("尝试小模型执行 Skill: {}, 模型: {}", skillName, smallModel.getModelName());
            // 复用 trySkill 的超时保护模式：supplyAsync + orTimeout(60s) + exceptionally
            CompletableFuture<SkillOutput> future = CompletableFuture.supplyAsync(() ->
                    skill.execute(input, smallModel), aiExecutor
            );
            return future.orTimeout(LLM_TIMEOUT_SECONDS, TimeUnit.SECONDS).exceptionally(ex -> {
                if (ex.getCause() instanceof TimeoutException) {
                    log.error("小模型调用超时: skillName={}", skillName);
                } else {
                    log.error("小模型调用超时或异常: skillName={}", skillName, ex);
                }
                return SkillOutput.builder()
                        .success(false)
                        .content("小模型调用超时或异常: " + ex.getMessage())
                        .fallback(true)
                        .build();
            }).join();
        } catch (Exception e) {
            log.warn("小模型执行失败，将降级到大模型: {}", e.getMessage());
            return null;
        }
    }

    private String buildCacheKey(String skillName, SkillInput input) {
        String raw = skillName + ":" + input.cacheKey();
        return SecureUtil.md5(raw);
    }

    public List<Skill<SkillInput>> listSkills() {
        return List.copyOf(skillMap.values());
    }

}
