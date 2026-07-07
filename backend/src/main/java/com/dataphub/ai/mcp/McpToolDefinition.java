package com.dataphub.ai.mcp;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * MCP 工具定义
 * <p>
 * 遵循 Model Context Protocol 工具定义规范：
 * <ul>
 *   <li>name：工具唯一标识</li>
 *   <li>description：工具描述（供 LLM 理解工具用途）</li>
 *   <li>inputSchema：输入参数 JSON Schema（供 LLM 构造调用参数）</li>
 * </ul>
 *
 * @author DataHub
 */
@Data
@Builder
public class McpToolDefinition {

    /** 工具名 */
    private String name;

    /** 工具描述 */
    private String description;

    /**
     * 输入参数 JSON Schema
     * 例：{"type":"object","properties":{"sql":{"type":"string"}},"required":["sql"]}
     */
    private Map<String, Object> inputSchema;

    /** 来源（local / remote:serverId） */
    private String source;

    /** 是否只读（用于权限控制） */
    @Builder.Default
    private boolean readOnly = true;

}
