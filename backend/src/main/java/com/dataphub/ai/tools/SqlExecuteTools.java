package com.dataphub.ai.tools;

import com.dataphub.sqlstudio.service.SqlStudioService;
import com.dataphub.sqlstudio.dto.SqlExecuteResult;
import com.dataphub.common.TenantContext;
import io.agentscope.core.tool.Tool;
import io.agentscope.core.tool.ToolParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class SqlExecuteTools {

    private final SqlStudioService sqlStudioService;

    @Tool(
            name = "execute_select_sql",
            description = "执行只读SELECT SQL查询，返回查询结果。仅支持SELECT语句，自动限制100行。"
    )
    public String executeSelectSql(
            @ToolParam(name = "datasourceId", description = "数据源ID") Long datasourceId,
            @ToolParam(name = "sql", description = "要执行的SELECT SQL语句") String sql) {
        try {
            if (sql == null || sql.isBlank()) {
                return "SQL语句不能为空";
            }
            String trimmed = sql.trim().toUpperCase();
            if (!trimmed.startsWith("SELECT") && !trimmed.startsWith("WITH") && !trimmed.startsWith("SHOW") && !trimmed.startsWith("DESCRIBE") && !trimmed.startsWith("EXPLAIN")) {
                return "安全限制：仅支持 SELECT / WITH / SHOW / DESCRIBE / EXPLAIN 等只读语句。";
            }
            Long userId = TenantContext.getUserId() != null ? TenantContext.getUserId() : 0L;
            SqlExecuteResult result = sqlStudioService.execute(datasourceId, sql, 100);
            if (result == null) {
                return "执行失败，无返回结果";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("SQL执行结果：\n\n");
            sb.append("执行状态：").append(result.isSuccess() ? "成功" : "失败").append("\n");
            if (result.getRows() != null) {
                sb.append("返回行数：").append(result.getRows().size()).append("\n");
            }
            if (result.getExecuteTime() != null) {
                sb.append("耗时：").append(result.getExecuteTime()).append("ms\n");
            }
            sb.append("\n");
            if (result.getColumns() != null && !result.getColumns().isEmpty()) {
                sb.append("| ");
                for (String col : result.getColumns()) {
                    sb.append(col).append(" | ");
                }
                sb.append("\n");
                sb.append("|");
                for (int i = 0; i < result.getColumns().size(); i++) {
                    sb.append("---|");
                }
                sb.append("\n");
                if (result.getRows() != null) {
                    int rowCount = 0;
                    for (Map<String, Object> row : result.getRows()) {
                        if (rowCount >= 20) {
                            sb.append("| ... 共").append(result.getRows().size()).append("行，仅显示前20行 ... |\n");
                            break;
                        }
                        sb.append("| ");
                        for (String col : result.getColumns()) {
                            Object val = row.get(col);
                            sb.append(val == null ? "NULL" : val.toString().replace("|", "\\|")).append(" | ");
                        }
                        sb.append("\n");
                        rowCount++;
                    }
                }
            }
            if (result.getErrorMessage() != null && !result.getErrorMessage().isEmpty()) {
                sb.append("\n错误信息：").append(result.getErrorMessage());
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("executeSelectSql 工具调用失败", e);
            return "执行失败: " + e.getMessage();
        }
    }

    @Tool(
            name = "explain_sql",
            description = "对SQL语句执行EXPLAIN，获取执行计划，用于分析SQL性能"
    )
    public String explainSql(
            @ToolParam(name = "datasourceId", description = "数据源ID") Long datasourceId,
            @ToolParam(name = "sql", description = "要分析的SQL语句") String sql) {
        return executeSelectSql(datasourceId, "EXPLAIN " + sql);
    }

}
