package com.dataphub.ai.monitor;

import lombok.Builder;
import lombok.Data;

/**
 * AI 调用记录
 *
 * @author DataHub
 */
@Data
@Builder
public class AiCallRecord {

    private String skillName;
    private Long tenantId;
    private Long userId;
    private String model;
    private int inputTokens;
    private int outputTokens;
    private long costMs;
    private String status;     // success / fail:xxx / cache / rule
}
