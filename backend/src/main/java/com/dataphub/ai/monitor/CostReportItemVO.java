package com.dataphub.ai.monitor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 成本报表条目 VO
 *
 * @author DataHub
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CostReportItemVO {

    private String dimension;
    private Long callCount;
    private Long totalTokens;
    private Long promptTokens;
    private Long completionTokens;
    private Double totalCost;
    private Double avgCost;
    private Long avgDuration;
}
