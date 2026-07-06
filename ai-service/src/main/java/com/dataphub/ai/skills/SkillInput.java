package com.dataphub.ai.skills;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class SkillInput {

    private String content;

    private String contextJson;

    private String module;

    private Long tenantId;

    private Long userId;

    public String cacheKey() {
        return (content == null ? "" : content) + "::" + (contextJson == null ? "" : contextJson);
    }

}
