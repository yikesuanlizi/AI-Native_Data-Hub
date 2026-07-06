package com.dataphub.ai.strategy;

import cn.hutool.core.util.StrUtil;
import com.dataphub.ai.skills.SkillInput;
import com.dataphub.ai.skills.SkillOutput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RuleStrategy {

    @Value("${datahub.ai.strategy.enable-rules:true}")
    private boolean enableRules;

    public SkillOutput tryRules(String skillName, SkillInput input) {
        if (!enableRules) {
            return null;
        }
        return switch (skillName) {
            case "sql-explain" -> trySqlExplainRules(input);
            case "sql-generate" -> trySqlGenerateRules(input);
            default -> null;
        };
    }

    private SkillOutput trySqlExplainRules(SkillInput input) {
        String sql = input.getContent();
        if (StrUtil.isBlank(sql)) return null;

        String upper = sql.trim().toUpperCase();
        StringBuilder explanation = new StringBuilder();
        explanation.append("## SQL 语句分析（规则引擎）\n\n");
        explanation.append("**SQL类型:** ").append(detectSqlType(upper)).append("\n\n");

        if (upper.contains("SELECT")) {
            explanation.append("**语句类型:** 查询语句\n\n");
            explanation.append("**执行逻辑:**\n");
            explanation.append("1. 从指定表中读取数据\n");
            if (upper.contains("WHERE")) explanation.append("2. 根据 WHERE 条件过滤行\n");
            if (upper.contains("JOIN")) explanation.append("3. 执行表连接操作\n");
            if (upper.contains("GROUP BY")) explanation.append("4. 按指定字段分组聚合\n");
            if (upper.contains("ORDER BY")) explanation.append("5. 对结果进行排序\n");
            if (upper.contains("LIMIT")) explanation.append("6. 限制返回行数\n");
        } else if (upper.contains("INSERT")) {
            explanation.append("**语句类型:** 插入语句\n\n");
            explanation.append("**执行逻辑:** 向表中插入新的数据行\n");
        } else if (upper.contains("UPDATE")) {
            explanation.append("**语句类型:** 更新语句\n\n");
            explanation.append("**执行逻辑:** 更新表中符合条件的数据行\n");
        } else if (upper.contains("DELETE")) {
            explanation.append("**语句类型:** 删除语句\n\n");
            explanation.append("**执行逻辑:** 删除表中符合条件的数据行\n");
        }

        explanation.append("\n---\n");
        explanation.append("*由规则引擎生成，开启 AI 模式可获得更详细分析*\n");

        return SkillOutput.builder()
                .content(explanation.toString())
                .success(true)
                .fallback(false)
                .model("rules-engine")
                .build();
    }

    private SkillOutput trySqlGenerateRules(SkillInput input) {
        String prompt = input.getContent() == null ? "" : input.getContent().toLowerCase().trim();

        if (prompt.contains("所有") && prompt.contains("表")) {
            String sql = "```sql\n" +
                    "SELECT table_name, table_comment\n" +
                    "FROM meta_table\n" +
                    "WHERE datasource_id = ?\n" +
                    "ORDER BY table_name;\n" +
                    "```\n\n*由规则模板生成，复杂查询请使用 AI 模式*";
            return SkillOutput.builder()
                    .content(sql)
                    .structured("SELECT table_name, table_comment FROM meta_table WHERE datasource_id = ? ORDER BY table_name")
                    .success(true)
                    .model("rules-template")
                    .build();
        }

        if (prompt.contains("表结构") || prompt.contains("字段")) {
            String sql = "```sql\n" +
                    "SELECT column_name, data_type, column_comment, is_nullable, column_default\n" +
                    "FROM meta_column\n" +
                    "WHERE table_name = ? AND datasource_id = ?\n" +
                    "ORDER BY ordinal_position;\n" +
                    "```\n\n*由规则模板生成，复杂查询请使用 AI 模式*";
            return SkillOutput.builder()
                    .content(sql)
                    .structured("SELECT column_name, data_type, column_comment FROM meta_column WHERE table_name = ?")
                    .success(true)
                    .model("rules-template")
                    .build();
        }

        if (prompt.contains("count") || prompt.contains("数量") || prompt.contains("多少")) {
            String sql = "```sql\n" +
                    "SELECT COUNT(*) AS total_count\n" +
                    "FROM table_name\n" +
                    "WHERE condition;\n" +
                    "```\n\n*基础模板，请替换表名和条件。复杂查询请使用 AI 模式*";
            return SkillOutput.builder()
                    .content(sql)
                    .structured("SELECT COUNT(*) FROM table_name WHERE condition")
                    .success(true)
                    .model("rules-template")
                    .build();
        }

        return null;
    }

    private String detectSqlType(String upper) {
        if (upper.startsWith("SELECT")) return "SELECT (数据查询)";
        if (upper.startsWith("INSERT")) return "INSERT (数据插入)";
        if (upper.startsWith("UPDATE")) return "UPDATE (数据更新)";
        if (upper.startsWith("DELETE")) return "DELETE (数据删除)";
        if (upper.startsWith("CREATE")) return "CREATE (对象创建)";
        if (upper.startsWith("ALTER")) return "ALTER (对象修改)";
        if (upper.startsWith("DROP")) return "DROP (对象删除)";
        return "OTHER";
    }

}
