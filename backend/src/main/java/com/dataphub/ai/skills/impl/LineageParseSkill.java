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
 * 血缘解析 Skill：解析 SQL（INSERT/SELECT/JOIN/CTE），提取源表和目标表、字段映射关系，输出 JSON 格式血缘
 */
@Slf4j
@Component
public class LineageParseSkill implements Skill<SkillInput> {

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    @Override
    public String name() {
        return "lineage-parse";
    }

    @Override
    public String description() {
        return "从 SQL 语句解析表级和字段级血缘关系";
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
            prompt.append("请从以下 SQL 语句中解析表级和字段级血缘关系：\n\n");
            prompt.append("```sql\n").append(sql).append("\n```\n\n");
            prompt.append("解析要求：\n");
            prompt.append("1. 识别 SQL 类型（INSERT INTO ... SELECT、CREATE TABLE AS、WITH CTE、SELECT、JOIN、UNION）\n");
            prompt.append("2. 提取目标表（写入端）和源表（读取端），区分主表、JOIN 表、子查询表、CTE 临时表\n");
            prompt.append("3. 字段映射：目标字段 ← 源字段（含表达式派生字段、函数转换字段、常量字段）\n");
            prompt.append("4. 处理 CTE：WITH 子句定义的临时表需展开为内联视图，并追踪其字段来源\n");
            prompt.append("5. 处理 JOIN：标注 JOIN 类型（INNER/LEFT/RIGHT/FULL）、关联条件、影响字段\n");
            prompt.append("6. 输出 JSON 格式血缘，使用 ```json ``` 包裹，结构如下：\n");
            prompt.append("   {\n");
            prompt.append("     \"targetTables\": [...],\n");
            prompt.append("     \"sourceTables\": [...],\n");
            prompt.append("     \"tableLineage\": [{ \"target\": \"\", \"source\": \"\", \"type\": \"\" }],\n");
            prompt.append("     \"columnLineage\": [{ \"targetTable\": \"\", \"targetColumn\": \"\", \"sourceTable\": \"\", \"sourceColumn\": \"\", \"transform\": \"\" }]\n");
            prompt.append("   }\n");
            prompt.append("7. 在 JSON 之外补充血缘关系说明和潜在影响分析\n");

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

            log.info("LineageParseSkill 执行成功, tokens: {}+{}", inputTokens, outputTokens);

            return SkillOutput.builder()
                    .content(content)
                    .success(true)
                    .fallback(false)
                    .inputTokens(inputTokens)
                    .outputTokens(outputTokens)
                    .model(modelConfig != null ? modelConfig.getModelName() : "default")
                    .build();

        } catch (Exception e) {
            log.error("LineageParseSkill 执行失败: {}", e.getMessage(), e);
            return SkillOutput.builder()
                    .success(false)
                    .content("血缘解析失败: " + e.getMessage())
                    .build();
        }
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }

}
