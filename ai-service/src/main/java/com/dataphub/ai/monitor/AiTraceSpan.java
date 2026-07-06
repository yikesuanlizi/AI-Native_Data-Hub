package com.dataphub.ai.monitor;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 调用链路 Span（OpenTelemetry 风格简化版）
 * <p>
 * 记录一次请求从入口到 Skill 执行的完整链路
 *
 * @author DataHub
 */
@Data
@Builder
public class AiTraceSpan {

    /** Span 唯一ID */
    private String spanId;

    /** 父 Span ID（用于构建调用链树） */
    private String parentSpanId;

    /** 追踪 ID（同一次请求共享） */
    private String traceId;

    /** 租户ID */
    private Long tenantId;

    /** 用户ID */
    private Long userId;

    /** Span 名称：如 ai-router / skill-execute / agent-call / rag-retrieve */
    private String spanName;

    /** Skill 名称（如果是 Skill 执行） */
    private String skillName;

    /** Agent 名称（如果是 Agent 调用） */
    private String agentName;

    /** 模型名称 */
    private String model;

    /** 策略级别：CACHE/RULE/SMALL_MODEL/MODEL/RULE_FALLBACK */
    private String strategyLevel;

    /** 开始时间 */
    private LocalDateTime startTime;

    /** 结束时间 */
    private LocalDateTime endTime;

    /** 耗时（毫秒） */
    private long costMs;

    /** 状态：SUCCESS/FAILED/CACHED */
    private String status;

    /** 输入 tokens */
    private int inputTokens;

    /** 输出 tokens */
    private int outputTokens;

    /** 错误信息（失败时） */
    private String errorMessage;

    /** 附加属性 */
    private String attributesJson;
}
