package com.dataphub.ai.skills;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SkillOutput {

    private String content;

    private String structured;

    private Boolean success;

    private Boolean fallback;

    private int inputTokens;

    private int outputTokens;

    private String model;

    private String strategyLevel;

    private Long latencyMs;

}
