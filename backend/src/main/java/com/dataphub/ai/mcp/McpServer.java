package com.dataphub.ai.mcp;

import java.util.List;
import java.util.Map;

/**
 * MCP Server 接口
 * <p>
 * Phase 6.3 实现：将本系统 Domain 能力（Skills + Tools）暴露为 MCP 协议工具，
 * 供外部 LLM 客户端（如 Claude Desktop / 其他 Agent）调用。
 *
 * @author DataHub
 */
public interface McpServer {

    /**
     * 列出所有可用工具
     */
    List<McpToolDefinition> listTools();

    /**
     * 调用工具
     *
     * @param toolName 工具名
     * @param arguments 调用参数
     * @return 调用结果
     */
    McpToolResult callTool(String toolName, Map<String, Object> arguments);

    /**
     * 检查工具是否可用
     */
    boolean hasTool(String toolName);

    /**
     * Server 标识
     */
    String serverId();

}
