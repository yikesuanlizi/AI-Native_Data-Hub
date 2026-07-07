package com.dataphub.ai.monitor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 监控统计概览 VO
 *
 * @author DataHub
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitorStatsVO {

    private Long totalCalls;
    private Long todayCalls;
    private Long totalTokens;
    private Long promptTokens;
    private Long completionTokens;
    private Double totalCost;
    private Double todayCost;
    private Double failRate;
    private Long failCount;
}
