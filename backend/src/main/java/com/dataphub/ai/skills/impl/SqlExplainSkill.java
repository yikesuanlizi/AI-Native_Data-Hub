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
public class SqlExplainSkill implements Skill<SkillInput> {

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    @Override
    public String name() {
        return "sql-explain";
    }

    @Override
    public String description() {
        return "SQL 语句解释与分析，提供执行流程、性能优化和安全建议";
    }

    @Override
    public String recommendModelType() {
        return "large";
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
            String prompt = String.format(
                    "请详细分析以下 SQL 语句：\n\n```sql\n%s\n```\n\n" +
                            "请从以下几个方面分析：\n" +
                            "1. 语句类型识别\n" +
                            "2. 执行流程分析\n" +
                            "3. 性能优化建议\n" +
                            "4. 安全风险提示\n" +
                            "5. 复杂度评估",
                    sql
            );

            if (input.getContextJson() != null && !input.getContextJson().isBlank()) {
                prompt += "\n\n参考表结构信息：\n" + input.getContextJson();
            }

            Msg result = dataHubAgent.call(Msg.builder()
                    .role(MsgRole.USER)
                    .textContent(prompt)
                    .build()).block();

            String content = result != null ? result.getTextContent() : "无返回内容";
            int inputTokens = estimateTokens(prompt);
            int outputTokens = estimateTokens(content);

            log.info("SqlExplainSkill 执行成功, tokens: {}+{}", inputTokens, outputTokens);

            return SkillOutput.builder()
                    .content(content)
                    .success(true)
                    .fallback(false)
                    .inputTokens(inputTokens)
                    .outputTokens(outputTokens)
                    .model(modelConfig != null ? modelConfig.getModelName() : "default")
                    .build();

        } catch (Exception e) {
            log.error("SqlExplainSkill 执行失败: {}", e.getMessage(), e);
            return SkillOutput.builder()
                    .success(false)
                    .content("SQL 解释失败: " + e.getMessage())
                    .build();
        }
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }

}
