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
 * SQL 性能优化 Skill：分析 SQL 性能瓶颈，给出索引建议、改写建议、预计提升效果
 */
@Slf4j
@Component
public class SqlOptimizeSkill implements Skill<SkillInput> {

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    @Override
    public String name() {
        return "sql-optimize";
    }

    @Override
    public String description() {
        return "SQL 性能优化建议，索引推荐、改写建议";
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
            StringBuilder prompt = new StringBuilder();
            prompt.append("请对以下 SQL 语句进行性能优化分析：\n\n");
            prompt.append("```sql\n").append(sql).append("\n```\n\n");
            prompt.append("请从以下几个方面给出优化建议：\n");
            prompt.append("1. 性能瓶颈分析（全表扫描、笛卡尔积、嵌套子查询、隐式类型转换等）\n");
            prompt.append("2. 索引推荐（指出需要创建的索引、复合索引顺序、冗余索引）\n");
            prompt.append("3. SQL 改写建议（给出改写后的 SQL 并说明改写理由）\n");
            prompt.append("4. 预计提升效果（估算执行时间下降比例、IO 减少量）\n");
            prompt.append("5. 风险提示（索引副作用、改写后语义差异）\n");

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

            log.info("SqlOptimizeSkill 执行成功, tokens: {}+{}", inputTokens, outputTokens);

            return SkillOutput.builder()
                    .content(content)
                    .success(true)
                    .fallback(false)
                    .inputTokens(inputTokens)
                    .outputTokens(outputTokens)
                    .model(modelConfig != null ? modelConfig.getModelName() : "default")
                    .build();

        } catch (Exception e) {
            log.error("SqlOptimizeSkill 执行失败: {}", e.getMessage(), e);
            return SkillOutput.builder()
                    .success(false)
                    .content("SQL 优化分析失败: " + e.getMessage())
                    .build();
        }
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }

}
