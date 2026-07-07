package com.dataphub.ai.monitor;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * AI 调用记录 VO
 *
 * @author DataHub
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiCallRecordVO {

    private Long id;
    private String traceId;
    private String skillName;
    private String model;
    private String username;
    private Integer promptTokens;
    private Integer completionTokens;
    private Integer totalTokens;
    private Double cost;
    private Integer duration;
    private Integer status;
    private String errorMessage;
    private String createTime;
    private String request;
    private String response;
}
