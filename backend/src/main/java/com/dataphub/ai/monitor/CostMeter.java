package com.dataphub.ai.monitor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 成本计量
 * <p>
 * 按 租户/模块/模型 维度记录 token 消耗
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CostMeter {

    private final StringRedisTemplate redis;

    public void record(AiCallRecord r) {
        try {
            String day = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
            // 总调用数
            redis.opsForValue().increment("ai:stats:" + day + ":calls:" + r.getTenantId());
            // 按 Skill
            redis.opsForHash().increment("ai:stats:" + day + ":skill:" + r.getTenantId(),
                    r.getSkillName(), 1);
            // Token 消耗
            redis.opsForHash().increment("ai:stats:" + day + ":tokens:" + r.getTenantId(),
                    r.getModel() + ":in", r.getInputTokens());
            redis.opsForHash().increment("ai:stats:" + day + ":tokens:" + r.getTenantId(),
                    r.getModel() + ":out", r.getOutputTokens());
        } catch (Exception e) {
            log.warn("成本计量写入失败: {}", e.getMessage());
        }
    }
}
