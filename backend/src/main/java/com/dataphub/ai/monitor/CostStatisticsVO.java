package com.dataphub.ai.monitor;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * AI 成本统计 VO
 *
 * @author DataHub
 */
@Data
@Builder
public class CostStatisticsVO {

    /** 租户ID */
    private Long tenantId;

    /** 统计日期（yyyy-MM-dd） */
    private String date;

    /** 总调用次数 */
    private Long totalCalls;

    /** 成功调用次数 */
    private Long successCalls;

    /** 失败调用次数 */
    private Long failedCalls;

    /** 缓存命中次数 */
    private Long cacheHits;

    /** 规则命中次数 */
    private Long ruleHits;

    /** 总输入 tokens */
    private Long totalInputTokens;

    /** 总输出 tokens */
    private Long totalOutputTokens;

    /** 总 token 数 */
    private Long totalTokens;

    /** 估算总成本（美元） */
    private Double estimatedCostUsd;

    /** 按 Skill 分布 */
    private Map<String, Long> callsBySkill;

    /** 按模型分布 */
    private Map<String, Long> callsByModel;

    /** 按策略级别分布 */
    private Map<String, Long> callsByStrategy;

    /** 平均耗时（毫秒） */
    private Double avgCostMs;
}
