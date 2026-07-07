package com.dataphub.ai.tools;

import com.dataphub.metadata.entity.MetaTable;
import com.dataphub.metadata.entity.MetaColumn;
import com.dataphub.metadata.service.MetadataService;
import com.dataphub.datasource.service.DatasourceService;
import com.dataphub.datasource.entity.DataSource;
import com.dataphub.common.TenantContext;
import com.dataphub.common.PageResult;
import io.agentscope.core.tool.Tool;
import io.agentscope.core.tool.ToolParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MetadataTools {

    private final MetadataService metadataService;
    private final DatasourceService datasourceService;

    @Tool(
            name = "list_tables",
            description = "列出指定数据源下的所有数据表，返回表名和表注释"
    )
    public String listTables(
            @ToolParam(name = "datasourceId", description = "数据源ID") Long datasourceId,
            @ToolParam(name = "keyword", description = "表名关键词过滤，可选") String keyword) {
        try {
            if (datasourceId == null) {
                List<DataSource> dsList = datasourceService.listAll();
                if (dsList.isEmpty()) return "当前租户没有可用数据源";
                datasourceId = dsList.get(0).getId();
            }
            PageResult<MetaTable> page = metadataService.listTables(1, 100, datasourceId, keyword);
            List<MetaTable> tables = page.getRecords();
            if (tables == null || tables.isEmpty()) {
                return "未找到数据表";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("数据源ID: ").append(datasourceId).append("，共").append(page.getTotal()).append("张表：\n\n");
            for (MetaTable table : tables) {
                sb.append("- ").append(table.getTableName());
                if (table.getTableComment() != null && !table.getTableComment().isEmpty()) {
                    sb.append("（").append(table.getTableComment()).append("）");
                }
                sb.append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("listTables 工具调用失败", e);
            return "查询失败: " + e.getMessage();
        }
    }

    @Tool(
            name = "describe_table",
            description = "获取指定表的详细结构信息，包括字段名、类型、注释、是否可为空等"
    )
    public String describeTable(
            @ToolParam(name = "datasourceId", description = "数据源ID") Long datasourceId,
            @ToolParam(name = "tableName", description = "表名") String tableName) {
        try {
            if (tableName == null || tableName.isBlank()) {
                return "请指定表名";
            }
            List<MetaColumn> columns = metadataService.listColumnsByTable(datasourceId, tableName);
            if (columns == null || columns.isEmpty()) {
                return "未找到表 " + tableName + " 的字段信息";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("表名: ").append(tableName).append("，共").append(columns.size()).append("个字段：\n\n");
            sb.append("| 字段名 | 数据类型 | 是否为空 | 注释 |\n");
            sb.append("|--------|----------|----------|------|\n");
            for (MetaColumn col : columns) {
                sb.append("| ").append(col.getColumnName())
                        .append(" | ").append(col.getDataType())
                        .append(" | ").append(col.getNullable() != null && col.getNullable() == 1 ? "是" : "否")
                        .append(" | ").append(col.getColumnComment() != null ? col.getColumnComment() : "")
                        .append(" |\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("describeTable 工具调用失败", e);
            return "查询失败: " + e.getMessage();
        }
    }

    @Tool(
            name = "list_datasources",
            description = "列出当前租户下所有可用的数据源，返回数据源ID、名称和类型"
    )
    public String listDatasources() {
        try {
            List<DataSource> dsList = datasourceService.listAll();
            if (dsList == null || dsList.isEmpty()) {
                return "当前租户没有可用数据源";
            }
            StringBuilder sb = new StringBuilder();
            sb.append("当前租户可用数据源（共").append(dsList.size()).append("个）：\n\n");
            for (DataSource ds : dsList) {
                sb.append("- ID: ").append(ds.getId())
                        .append("，名称: ").append(ds.getSourceName())
                        .append("，类型: ").append(ds.getSourceType())
                        .append("，主机: ").append(ds.getHost())
                        .append(":").append(ds.getPort())
                        .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("listDatasources 工具调用失败", e);
            return "查询失败: " + e.getMessage();
        }
    }

}
