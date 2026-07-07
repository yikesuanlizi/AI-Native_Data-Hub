package com.dataphub.ai.skills.impl;

import com.dataphub.ai.models.ModelConfig;
import com.dataphub.ai.skills.Skill;
import com.dataphub.ai.skills.SkillInput;
import com.dataphub.ai.skills.SkillOutput;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * SQL 代码审查 Skill：审查 SQL 规范性、安全性（SQL 注入）、命名规范、可读性
 */
@Slf4j
@Component
public class SqlReviewSkill implements Skill<SkillInput> {

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    @Override
    public String name() {
        return "sql-review";
    }

    @Override
    public String description() {
        return "SQL 代码审查，规范检查、安全检查";
    }

    @Override
    public String recommendModelType() {
        return "small";
    }

    @Override
    public SkillOutput execute(SkillInput input, ModelConfig modelConfig) {
        String sql = input.getContent();
        if (sql == null || sql.trim().isEmpty()) {
            return SkillOutput.builder().success(false).content("SQL 语句不能为空").build();
        }

        if (dataHubAgent == null) {
            return SkillOutput.builder()
                    .success(false)
                    .content("AI Agent 未初始化，请检查模型配置")
                    .build();
        }

        try {
            StringBuilder prompt = new StringBuilder();
            prompt.append("请对以下 SQL 语句进行代码审查：\n\n");
            prompt.append("```sql\n").append(sql).append("\n```\n\n");
            prompt.append("审查维度：\n");
            prompt.append("1. 规范性检查（关键字大小写、缩进、SELECT *、别名使用）\n");
            prompt.append("2. 安全性检查（SQL 注入风险、动态拼接、未参数化、越权访问）\n");
            prompt.append("3. 命名规范（表名、字段名、别名是否符合团队规范）\n");
            prompt.append("4. 可读性（复杂度、注释、JOIN 顺序、WHERE 条件顺序）\n");
            prompt.append("5. 问题清单（按 严重/警告/建议 分级列出，并给出修改建议）\n");

            if (input.getContextJson() != null && !input.getContextJson().isBlank()) {
                prompt.append("\n参考上下文：\n").append(input.getContextJson());
            }

            Msg result = dataHubAgent.call(Msg.builder()
                    .role(MsgRole.USER)
                    .textContent(prompt.toString())
                    .build()).block();

            String content = result != null ? result.getTextContent() : "无返回内容";
            int inputTokens = estimateTokens(prompt.toString());
            int outputTokens = estimateTokens(content);

            log.info("SqlReviewSkill 执行成功, tokens: {}+{}", inputTokens, outputTokens);

            return SkillOutput.builder()
                    .content(content)
                    .success(true)
                    .fallback(false)
                    .inputTokens(inputTokens)
                    .outputTokens(outputTokens)
                    .model(modelConfig != null ? modelConfig.getModelName() : "default")
                    .build();

        } catch (Exception e) {
            log.error("SqlReviewSkill 执行失败: {}", e.getMessage(), e);
            return SkillOutput.builder()
                    .success(false)
                    .content("SQL 审查失败: " + e.getMessage())
                    .build();
        }
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }

}
