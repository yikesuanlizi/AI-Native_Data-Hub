package com.dataphub.ai.controller;

import com.dataphub.ai.skills.DashboardGenService;
import com.dataphub.ai.skills.Skill;
import com.dataphub.ai.skills.SkillInput;
import com.dataphub.ai.skills.SkillOutput;
import com.dataphub.ai.strategy.AiRouter;
import com.dataphub.bi.entity.BiDashboard;
import com.dataphub.common.R;
import com.dataphub.common.TenantContext;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.agent.Event;
import io.agentscope.core.agent.EventType;
import io.agentscope.core.agent.StreamOptions;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@Slf4j
@RestController
@RequestMapping("/api/ai")
public class AiController {

    /** LLM 调用超时阈值（秒），与 AiRouter 保持一致 */
    private static final long LLM_TIMEOUT_SECONDS = 60;

    private final AiRouter aiRouter;
    private final DashboardGenService dashboardGenService;

    @Value("${datahub.ai.enabled:false}")
    private boolean aiEnabled;

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    /** AI 线程池：已挂载 TenantContextTaskDecorator，传递租户上下文 */
    @Autowired
    @Qualifier("aiExecutor")
    private Executor aiExecutor;

    public AiController(AiRouter aiRouter, DashboardGenService dashboardGenService) {
        this.aiRouter = aiRouter;
        this.dashboardGenService = dashboardGenService;
    }

    @PostMapping("/execute")
    public R<SkillOutput> execute(@RequestBody Map<String, Object> body) {
        String skillName = (String) body.get("skillName");
        String prompt = (String) body.get("prompt");
        Object context = body.get("context");

        SkillInput input = SkillInput.builder()
                .content(prompt)
                .contextJson(context != null ? context.toString() : null)
                .tenantId(parseTenantId())
                .userId(TenantContext.getUserId())
                .build();

        SkillOutput result = aiRouter.route(skillName, input);
        return R.ok(result);
    }

    @PostMapping("/skill/{skillName}")
    public R<SkillOutput> executeSkill(
            @PathVariable String skillName,
            @RequestBody Map<String, Object> body) {
        String prompt = (String) body.get("prompt");
        Object context = body.get("context");

        SkillInput input = SkillInput.builder()
                .content(prompt)
                .contextJson(context != null ? context.toString() : null)
                .tenantId(parseTenantId())
                .userId(TenantContext.getUserId())
                .build();

        SkillOutput result = aiRouter.route(skillName, input);
        return R.ok(result);
    }

    @GetMapping("/skills")
    public R<List<Skill<SkillInput>>> listSkills() {
        return R.ok(aiRouter.listSkills());
    }

    @GetMapping("/strategy/status")
    public R<Map<String, Object>> getStrategyStatus() {
        return R.ok(Map.of(
                "aiEnabled", aiEnabled,
                "agentReady", dataHubAgent != null,
                "cacheEnabled", true,
                "rulesEnabled", true,
                "smallModelEnabled", false
        ));
    }

    /**
     * 根据数据集生成仪表盘并入库
     * <p>
     * Phase 5.1 实现：调用 DashboardGenSkill 生成配置，解析后持久化到
     * bi_dashboard / bi_chart / bi_dashboard_chart 三张表，返回创建的仪表盘。
     *
     * @param body 包含 datasetId（必填）和 dashboardName（可选）
     */
    @PostMapping("/dashboard/generate")
    public R<BiDashboard> generateDashboard(@RequestBody Map<String, Object> body) {
        Object datasetIdObj = body.get("datasetId");
        if (datasetIdObj == null) {
            throw new IllegalArgumentException("datasetId 不能为空");
        }
        Long datasetId = Long.parseLong(datasetIdObj.toString());
        String dashboardName = (String) body.get("dashboardName");
        BiDashboard dashboard = dashboardGenService.generateAndSave(datasetId, dashboardName);
        return R.ok(dashboard);
    }

    @PostMapping("/chat")
    public R<String> chat(@RequestBody Map<String, Object> body) {
        if (dataHubAgent == null) {
            return R.ok("AI 服务未启用，请先配置模型");
        }
        String message = (String) body.get("message");

        // 用 CompletableFuture + orTimeout 包装，避免大模型调用无限阻塞；
        // 提交到 aiExecutor 线程池（已挂载 TenantContextTaskDecorator，传递租户上下文）
        Msg result = CompletableFuture.supplyAsync(() -> dataHubAgent.call(Msg.builder()
                        .role(MsgRole.USER)
                        .textContent(message)
                        .build()).block(), aiExecutor)
                .orTimeout(LLM_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .exceptionally(ex -> {
                    log.error("AI chat 调用超时或异常: {}", ex.getMessage(), ex);
                    return null;
                }).join();

        // exceptionally 返回 null（超时/异常）时，给用户友好提示而非 NPE
        if (result == null) {
            return R.ok("AI 响应超时，请稍后重试");
        }
        return R.ok(result.getTextContent() != null ? result.getTextContent() : "无响应");
    }

    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody Map<String, Object> body) {
        if (dataHubAgent == null) {
            return Flux.just("data: AI 服务未启用，请先配置模型\n\n");
        }
        String message = (String) body.get("message");

        return dataHubAgent.stream(
                        List.of(Msg.builder()
                                .role(MsgRole.USER)
                                .textContent(message)
                                .build()),
                        StreamOptions.defaults())
                .map(event -> {
                    if (event.getType() == EventType.REASONING) {
                        String delta = event.getMessage().getTextContent();
                        if (delta == null || delta.isEmpty()) return "";
                        return "data: " + delta.replace("\n", "\\n") + "\n\n";
                    } else if (event.getType() == EventType.TOOL_RESULT) {
                        String toolResult = event.getMessage().getTextContent();
                        return "data: [TOOL_RESULT] " + toolResult + "\n\n";
                    }
                    return "";
                })
                .filter(s -> !s.isEmpty())
                .concatWithValues("data: [DONE]\n\n");
    }

    private Long parseTenantId() {
        String tid = TenantContext.getTenantId();
        try {
            return tid != null ? Long.parseLong(tid) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
