package com.dataphub.ai.skills;

import com.dataphub.ai.models.ModelConfig;

public interface Skill<I extends SkillInput> {

    String name();

    String description();

    String recommendModelType();

    SkillOutput execute(I input, ModelConfig modelConfig);

    default boolean enabled() {
        return true;
    }

}
