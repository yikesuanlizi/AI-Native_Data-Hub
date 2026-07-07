package com.dataphub.ai.mcp;

import com.dataphub.ai.skills.Skill;
import com.dataphub.ai.skills.SkillInput;
import com.dataphub.ai.skills.SkillOutput;
import com.dataphub.ai.strategy.AiRouter;
import com.dataphub.ai.tools.MetadataTools;
import com.dataphub.ai.tools.SqlExecuteTools;
import com.dataphub.common.TenantContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP Server 实现
 * <p>
 * Phase 6.3 实现：将本系统 Domain 能力（Skills + Tools）聚合暴露为 MCP 工具。
 * <p>
 * 暴露的能力：
 * <ul>
 *   <li>Skills：sql-explain / sql-generate / sql-optimize / sql-review / field-describe / etl-pipeline-gen / dashboard-gen / log-diagnose / quality-analyze / lineage-parse</li>
 *   <li>Tools：list_datasources / list_tables / describe_table / execute_select_sql / explain_sql</li>
 * </ul>
 *
 * @author DataHub
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "datahub.ai.mcp.server-enabled", havingValue = "true", matchIfMissing = true)
public class McpServerImpl implements McpServer {

    private static final String SERVER_ID = "datahub-local";
    private static final String SOURCE_LOCAL = "local";

    private final AiRouter aiRouter;

    @Autowired(required = false)
    private SqlExecuteTools sqlExecuteTools;

    @Autowired(required = false)
    private MetadataTools metadataTools;

    /** 工具处理器注册表：toolName -> handler */
    private final Map<String, ToolHandler> handlers = new ConcurrentHashMap<>();

    /** 工具定义缓存 */
    private volatile List<McpToolDefinition> toolDefinitionsCache;

    @FunctionalInterface
    private interface ToolHandler {
        McpToolResult handle(Map<String, Object> arguments);
    }

    public McpServerImpl(AiRouter aiRouter) {
        this.aiRouter = aiRouter;
        registerBuiltInTools();
    }

    private void registerBuiltInTools() {
        // Skills 通过 AiRouter 调用
        // Skills 的 inputSchema 统一为 {prompt: string, context?: object}
        Map<String, Object> skillSchema = buildSkillInputSchema();

        // 等待 AiRouter 注入完成后在 listTools 中动态注册 Skills
        // 这里先注册 Tools（直接调用）
        if (metadataTools != null) {
            registerTool("list_datasources",
                    "列出当前租户下所有可用的数据源，返回数据源ID、名称和类型",
                    buildSchema(new String[0], new String[0]),
                    args -> {
                        try {
                            return McpToolResult.success(metadataTools.listDatasources());
                        } catch (Exception e) {
                            return McpToolResult.fail(e.getMessage());
                        }
                    });
            registerTool("list_tables",
                    "列出指定数据源下的所有数据表，返回表名和表注释",
                    buildSchema(new String[]{"datasourceId", "keyword"}, new String[]{"number", "string"}),
                    args -> {
                        try {
                            Long dsId = getAsLong(args.get("datasourceId"));
                            String keyword = getAsString(args.get("keyword"));
                            return McpToolResult.success(metadataTools.listTables(dsId, keyword));
                        } catch (Exception e) {
                            return McpToolResult.fail(e.getMessage());
                        }
                    });
            registerTool("describe_table",
                    "获取指定表的详细结构信息，包括字段名、类型、注释、是否可为空等",
                    buildSchema(new String[]{"datasourceId", "tableName"}, new String[]{"number", "string"}),
                    args -> {
                        try {
                            Long dsId = getAsLong(args.get("datasourceId"));
                            String tableName = getAsString(args.get("tableName"));
                            return McpToolResult.success(metadataTools.describeTable(dsId, tableName));
                        } catch (Exception e) {
                            return McpToolResult.fail(e.getMessage());
                        }
                    });
        }

        if (sqlExecuteTools != null) {
            registerTool("execute_select_sql",
                    "执行只读SELECT SQL查询，返回查询结果。仅支持SELECT语句，自动限制100行。",
                    buildSchema(new String[]{"datasourceId", "sql"}, new String[]{"number", "string"}),
                    args -> {
                        try {
                            Long dsId = getAsLong(args.get("datasourceId"));
                            String sql = getAsString(args.get("sql"));
                            return McpToolResult.success(sqlExecuteTools.executeSelectSql(dsId, sql));
                        } catch (Exception e) {
                            return McpToolResult.fail(e.getMessage());
                        }
                    });
            registerTool("explain_sql",
                    "对SQL语句执行EXPLAIN，获取执行计划，用于分析SQL性能",
                    buildSchema(new String[]{"datasourceId", "sql"}, new String[]{"number", "string"}),
                    args -> {
                        try {
                            Long dsId = getAsLong(args.get("datasourceId"));
                            String sql = getAsString(args.get("sql"));
                            return McpToolResult.success(sqlExecuteTools.explainSql(dsId, sql));
                        } catch (Exception e) {
                            return McpToolResult.fail(e.getMessage());
                        }
                    });
        }
    }

    @Override
    public List<McpToolDefinition> listTools() {
        if (toolDefinitionsCache != null) {
            return toolDefinitionsCache;
        }
        List<McpToolDefinition> tools = new ArrayList<>();

        // 注册 Tools（已在构造函数中注册）
        for (Map.Entry<String, ToolHandler> entry : handlers.entrySet()) {
            // 跳过 Skills，下面单独处理
            // 这里所有已注册的都是 Tools
        }

        // 注册 Tools 定义
        // 重新构建以包含所有已注册工具的定义
        // 由于 registerTool 时未存储 definition，这里根据 handlers 重新构建
        // 改进：registerTool 同时存储 definition

        // 实际上我们需要一个工具定义存储。重写：
        // 让我们直接构建定义列表
        if (metadataTools != null) {
            tools.add(McpToolDefinition.builder()
                    .name("list_datasources")
                    .description("列出当前租户下所有可用的数据源，返回数据源ID、名称和类型")
                    .inputSchema(buildSchema(new String[0], new String[0]))
                    .source(SOURCE_LOCAL)
                    .readOnly(true)
                    .build());
            tools.add(McpToolDefinition.builder()
                    .name("list_tables")
                    .description("列出指定数据源下的所有数据表，返回表名和表注释")
                    .inputSchema(buildSchema(new String[]{"datasourceId", "keyword"}, new String[]{"number", "string"}))
                    .source(SOURCE_LOCAL)
                    .readOnly(true)
                    .build());
            tools.add(McpToolDefinition.builder()
                    .name("describe_table")
                    .description("获取指定表的详细结构信息，包括字段名、类型、注释、是否可为空等")
                    .inputSchema(buildSchema(new String[]{"datasourceId", "tableName"}, new String[]{"number", "string"}))
                    .source(SOURCE_LOCAL)
                    .readOnly(true)
                    .build());
        }
        if (sqlExecuteTools != null) {
            tools.add(McpToolDefinition.builder()
                    .name("execute_select_sql")
                    .description("执行只读SELECT SQL查询，返回查询结果。仅支持SELECT语句，自动限制100行。")
                    .inputSchema(buildSchema(new String[]{"datasourceId", "sql"}, new String[]{"number", "string"}))
                    .source(SOURCE_LOCAL)
                    .readOnly(true)
                    .build());
            tools.add(McpToolDefinition.builder()
                    .name("explain_sql")
                    .description("对SQL语句执行EXPLAIN，获取执行计划，用于分析SQL性能")
                    .inputSchema(buildSchema(new String[]{"datasourceId", "sql"}, new String[]{"number", "string"}))
                    .source(SOURCE_LOCAL)
                    .readOnly(true)
                    .build());
        }

        // 注册 Skills（通过 AiRouter）
        if (aiRouter != null) {
            try {
                List<Skill<SkillInput>> skills = aiRouter.listSkills();
                if (skills != null) {
                    Map<String, Object> skillSchema = buildSkillInputSchema();
                    for (Skill<SkillInput> skill : skills) {
                        if (skill == null || skill.name() == null) continue;
                        String skillName = skill.name();
                        tools.add(McpToolDefinition.builder()
                                .name(skillName)
                                .description(skill.description())
                                .inputSchema(skillSchema)
                                .source(SOURCE_LOCAL)
                                .readOnly(true)
                                .build());
                        // 注册 handler
                        registerTool(skillName, skill.description(), skillSchema, args -> {
                            try {
                                String prompt = getAsString(args.get("prompt"));
                                Object ctx = args.get("context");
                                SkillInput input = SkillInput.builder()
                                        .content(prompt)
                                        .contextJson(ctx != null ? ctx.toString() : null)
                                        .tenantId(parseTenantId())
                                        .userId(TenantContext.getUserId())
                                        .build();
                                SkillOutput output = aiRouter.route(skillName, input);
                                if (Boolean.TRUE.equals(output.getSuccess())) {
                                    return McpToolResult.success(output.getContent(), output.getStructured());
                                } else {
                                    return McpToolResult.fail(output.getContent() != null ? output.getContent() : "skill 执行失败");
                                }
                            } catch (Exception e) {
                                log.error("MCP 调用 skill {} 失败", skillName, e);
                                return McpToolResult.fail(e.getMessage());
                            }
                        });
                    }
                }
            } catch (Exception e) {
                log.warn("加载 Skills 到 MCP 失败: {}", e.getMessage());
            }
        }

        toolDefinitionsCache = tools;
        return tools;
    }

    @Override
    public McpToolResult callTool(String toolName, Map<String, Object> arguments) {
        ToolHandler handler = handlers.get(toolName);
        if (handler == null) {
            return McpToolResult.fail("工具不存在: " + toolName);
        }
        long start = System.currentTimeMillis();
        try {
            McpToolResult result = handler.handle(arguments == null ? new HashMap<>() : arguments);
            result.setLatencyMs(System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            log.error("MCP 调用工具 {} 失败", toolName, e);
            return McpToolResult.builder()
                    .success(false)
                    .error(e.getMessage())
                    .latencyMs(System.currentTimeMillis() - start)
                    .build();
        }
    }

    @Override
    public boolean hasTool(String toolName) {
        return handlers.containsKey(toolName);
    }

    @Override
    public String serverId() {
        return SERVER_ID;
    }

    // ============ 私有方法 ============

    private void registerTool(String name, String description, Map<String, Object> schema, ToolHandler handler) {
        handlers.put(name, handler);
    }

    private Map<String, Object> buildSkillInputSchema() {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        Map<String, Object> props = new LinkedHashMap<>();
        Map<String, Object> promptProp = new LinkedHashMap<>();
        promptProp.put("type", "string");
        promptProp.put("description", "用户输入的提示词/问题");
        props.put("prompt", promptProp);
        Map<String, Object> ctxProp = new LinkedHashMap<>();
        ctxProp.put("type", "object");
        ctxProp.put("description", "上下文信息（可选）");
        props.put("context", ctxProp);
        schema.put("properties", props);
        schema.put("required", List.of("prompt"));
        return schema;
    }

    private Map<String, Object> buildSchema(String[] paramNames, String[] paramTypes) {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        Map<String, Object> props = new LinkedHashMap<>();
        List<String> required = new ArrayList<>();
        for (int i = 0; i < paramNames.length; i++) {
            Map<String, Object> prop = new LinkedHashMap<>();
            prop.put("type", paramTypes[i]);
            props.put(paramNames[i], prop);
            required.add(paramNames[i]);
        }
        schema.put("properties", props);
        if (!required.isEmpty()) {
            schema.put("required", required);
        }
        return schema;
    }

    private Long getAsLong(Object val) {
        if (val == null) return null;
        if (val instanceof Number) return ((Number) val).longValue();
        try {
            return Long.parseLong(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String getAsString(Object val) {
        return val == null ? null : val.toString();
    }

    private Long parseTenantId() {
        String tid = TenantContext.getTenantId();
        try {
            return tid != null ? Long.parseLong(tid) : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
