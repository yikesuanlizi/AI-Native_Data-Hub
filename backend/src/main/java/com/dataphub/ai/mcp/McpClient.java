package com.dataphub.ai.mcp;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * MCP Client 接口
 * <p>
 * Phase 6.3 实现：让本系统 Agent 可以调用外部 MCP Server 提供的工具。
 * 支持注册多个外部 Server，并统一暴露为本地可调用的工具集。
 *
 * @author DataHub
 */
public interface McpClient {

    /**
     * 注册外部 MCP Server
     *
     * @param serverId 本地标识
     * @param serverUrl MCP Server HTTP 地址（如 http://localhost:8081/api/mcp/v1）
     */
    void registerServer(String serverId, String serverUrl);

    /**
     * 注销外部 Server
     */
    void unregisterServer(String serverId);

    /**
     * 列出已注册的外部 Server
     */
    List<String> listServers();

    /**
     * 列出所有外部 Server 提供的工具
     * <p>
     * 异步执行：会向每个已注册的外部 MCP Server 发起 HTTP 请求拉取工具列表。
     *
     * @return CompletableFuture，完成时返回所有外部 Server 提供的工具列表
     */
    CompletableFuture<List<McpToolDefinition>> listRemoteTools();

    /**
     * 调用外部工具
     * <p>
     * 异步执行：通过 mcpExecutor 线程池发起对指定外部 MCP Server 的 HTTP 调用。
     *
     * @param serverId 外部 Server ID
     * @param toolName 工具名
     * @param arguments 调用参数
     * @return CompletableFuture，完成时返回调用结果
     */
    CompletableFuture<McpToolResult> callRemoteTool(String serverId, String toolName, Map<String, Object> arguments);

    /**
     * 根据工具名自动路由到对应的外部 Server 并调用
     * <p>
     * 异步执行：通过 mcpExecutor 线程池发起对路由命中的外部 MCP Server 的 HTTP 调用。
     *
     * @param toolName 工具名（需在全量工具列表中唯一）
     * @param arguments 调用参数
     * @return CompletableFuture，完成时返回调用结果
     */
    CompletableFuture<McpToolResult> callRemoteToolByName(String toolName, Map<String, Object> arguments);

}
