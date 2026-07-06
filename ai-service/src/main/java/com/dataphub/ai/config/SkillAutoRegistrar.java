package com.dataphub.ai.config;

import com.dataphub.ai.skills.Skill;
import com.dataphub.ai.strategy.AiRouter;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class SkillAutoRegistrar {

    private final AiRouter aiRouter;
    private final List<Skill<?>> skills;

    @PostConstruct
    public void register() {
        for (Skill<?> skill : skills) {
            aiRouter.registerSkill(skill.name(), skill);
            log.info("已注册 Skill: {} - {}", skill.name(), skill.description());
        }
        log.info("共注册 {} 个 Skill", skills.size());
    }

}
