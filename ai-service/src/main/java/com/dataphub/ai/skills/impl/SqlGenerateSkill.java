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

@Slf4j
@Component
public class SqlGenerateSkill implements Skill<SkillInput> {

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    @Override
    public String name() {
        return "sql-generate";
    }

    @Override
    public String description() {
        return "根据自然语言生成 SQL 语句，支持自动查表结构和多表关联";
    }

    @Override
    public String recommendModelType() {
        return "large";
    }

    @Override
    public SkillOutput execute(SkillInput input, ModelConfig modelConfig) {
        String question = input.getContent();
        if (question == null || question.trim().isEmpty()) {
            return SkillOutput.builder().success(false).content("查询需求不能为空").build();
        }

        if (dataHubAgent == null) {
            return SkillOutput.builder()
                    .success(false)
                    .content("AI Agent 未初始化，请检查模型配置")
                    .build();
        }

        try {
            StringBuilder prompt = new StringBuilder();
            prompt.append("请根据以下需求生成 SQL 查询语句：\n\n");
            prompt.append("**需求：** ").append(question).append("\n\n");

            if (input.getContextJson() != null && !input.getContextJson().isBlank()) {
                prompt.append("**参考表结构：**\n").append(input.getContextJson()).append("\n\n");
            }

            prompt.append("生成要求：\n");
            prompt.append("1. 先调用 list_datasources 查看可用数据源\n");
            prompt.append("2. 需要时调用 list_tables 查看表列表\n");
            prompt.append("3. 需要时调用 describe_table 查看表结构\n");
            prompt.append("4. 生成准确的 SELECT 语句，注意表名和字段名必须正确\n");
            prompt.append("5. 用 ```sql ``` 包裹 SQL 代码块\n");
            prompt.append("6. 给出简短的逻辑说明\n");
            prompt.append("7. 注意 SQL 注入防护\n");

            Msg result = dataHubAgent.call(Msg.builder()
                    .role(MsgRole.USER)
                    .textContent(prompt.toString())
                    .build()).block();

            String content = result != null ? result.getTextContent() : "无返回内容";
            int inputTokens = estimateTokens(prompt.toString());
            int outputTokens = estimateTokens(content);

            log.info("SqlGenerateSkill 执行成功, tokens: {}+{}", inputTokens, outputTokens);

            return SkillOutput.builder()
                    .content(content)
                    .success(true)
                    .fallback(false)
                    .inputTokens(inputTokens)
                    .outputTokens(outputTokens)
                    .model(modelConfig != null ? modelConfig.getModelName() : "default")
                    .build();

        } catch (Exception e) {
            log.error("SqlGenerateSkill 执行失败: {}", e.getMessage(), e);
            return SkillOutput.builder()
                    .success(false)
                    .content("SQL 生成失败: " + e.getMessage())
                    .build();
        }
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }

}
