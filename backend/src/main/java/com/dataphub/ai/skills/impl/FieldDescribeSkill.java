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
 * 字段含义解释 Skill：根据字段名、表名、数据类型推断字段业务含义，给出中英文描述
 */
@Slf4j
@Component
public class FieldDescribeSkill implements Skill<SkillInput> {

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    @Override
    public String name() {
        return "field-describe";
    }

    @Override
    public String description() {
        return "字段含义解释，根据字段名和上下文推断业务含义";
    }

    @Override
    public String recommendModelType() {
        return "small";
    }

    @Override
    public SkillOutput execute(SkillInput input, ModelConfig modelConfig) {
        String content = input.getContent();
        if (content == null || content.trim().isEmpty()) {
            return SkillOutput.builder().success(false).content("字段信息不能为空").build();
        }

        if (dataHubAgent == null) {
            return SkillOutput.builder()
                    .success(false)
                    .content("AI Agent 未初始化，请检查模型配置")
                    .build();
        }

        try {
            StringBuilder prompt = new StringBuilder();
            prompt.append("请根据以下字段信息推断其业务含义：\n\n");
            prompt.append(content).append("\n\n");
            prompt.append("请输出：\n");
            prompt.append("1. 字段中文含义（基于字段名、表名、数据类型综合推断）\n");
            prompt.append("2. 字段英文描述（业务术语，简洁准确）\n");
            prompt.append("3. 数据类型与业务语义对应关系（如枚举值含义、单位、精度）\n");
            prompt.append("4. 可能的取值范围或示例值\n");
            prompt.append("5. 与其他字段的潜在关联（如外键、派生字段）\n");

            if (input.getContextJson() != null && !input.getContextJson().isBlank()) {
                prompt.append("\n参考上下文：\n").append(input.getContextJson());
            }

            Msg result = dataHubAgent.call(Msg.builder()
                    .role(MsgRole.USER)
                    .textContent(prompt.toString())
                    .build()).block();

            String resultContent = result != null ? result.getTextContent() : "无返回内容";
            int inputTokens = estimateTokens(prompt.toString());
            int outputTokens = estimateTokens(resultContent);

            log.info("FieldDescribeSkill 执行成功, tokens: {}+{}", inputTokens, outputTokens);

            return SkillOutput.builder()
                    .content(resultContent)
                    .success(true)
                    .fallback(false)
                    .inputTokens(inputTokens)
                    .outputTokens(outputTokens)
                    .model(modelConfig != null ? modelConfig.getModelName() : "default")
                    .build();

        } catch (Exception e) {
            log.error("FieldDescribeSkill 执行失败: {}", e.getMessage(), e);
            return SkillOutput.builder()
                    .success(false)
                    .content("字段含义解释失败: " + e.getMessage())
                    .build();
        }
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }

}
