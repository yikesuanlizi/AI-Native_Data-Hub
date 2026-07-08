package com.dataphub.ai.mcp;

import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * MCP Server HTTP 端点
 * <p>
 * Phase 6.3 实现：暴露 MCP 协议风格的工具列表和工具调用接口。
 * <p>
 * 端点：
 * <ul>
 *   <li>GET  /api/mcp/v1/tools/list  → 列出本地工具</li>
 *   <li>POST /api/mcp/v1/tools/call  → 调用本地工具</li>
 *   <li>GET  /api/mcp/v1/servers     → 列出已注册的外部 Server（需要 client-enabled）</li>
 *   <li>GET  /api/mcp/v1/remote/tools → 列出外部 Server 提供的所有工具</li>
 *   <li>POST /api/mcp/v1/remote/call  → 调用外部工具</li>
 *   <li>POST /api/mcp/v1/servers      → 注册外部 Server</li>
 *   <li>DELETE /api/mcp/v1/servers/{serverId} → 注销外部 Server</li>
 * </ul>
 *
 * @author DataHub
 */
@Slf4j
@RestController
@RequestMapping("/api/mcp/v1")
@RequiredArgsConstructor
public class McpServerController {

    @Autowired(required = false)
    private McpServer mcpServer;

    @Autowired(required = false)
    private McpClient mcpClient;

    /**
     * 列出本地工具
     */
    @GetMapping("/tools/list")
    public R<List<McpToolDefinition>> listTools() {
        if (mcpServer == null) {
            return R.ok(List.of());
        }
        return R.ok(mcpServer.listTools());
    }

    /**
     * 调用本地工具
     */
    @PostMapping("/tools/call")
    public R<McpToolResult> callTool(@RequestBody Map<String, Object> body) {
        if (mcpServer == null) {
            return R.fail("MCP Server 未启用");
        }
        String toolName = (String) body.get("toolName");
        @SuppressWarnings("unchecked")
        Map<String, Object> arguments = (Map<String, Object>) body.get("arguments");
        if (toolName == null || toolName.isEmpty()) {
            return R.fail("toolName 不能为空");
        }
        return R.ok(mcpServer.callTool(toolName, arguments));
    }

    /**
     * 列出已注册的外部 Server
     */
    @GetMapping("/servers")
    public R<List<String>> listServers() {
        if (mcpClient == null) {
            return R.ok(List.of());
        }
        return R.ok(mcpClient.listServers());
    }

    /**
     * 注册外部 Server
     */
    @PostMapping("/servers")
    public R<String> registerServer(@RequestBody Map<String, Object> body) {
        if (mcpClient == null) {
            return R.fail("MCP Client 未启用，请配置 datahub.ai.mcp.client-enabled=true");
        }
        String serverId = (String) body.get("serverId");
        String serverUrl = (String) body.get("serverUrl");
        if (serverId == null || serverUrl == null) {
            return R.fail("serverId 和 serverUrl 不能为空");
        }
        mcpClient.registerServer(serverId, serverUrl);
        return R.ok("已注册: " + serverId);
    }

    /**
     * 注销外部 Server
     */
    @DeleteMapping("/servers/{serverId}")
    public R<String> unregisterServer(@PathVariable String serverId) {
        if (mcpClient == null) {
            return R.fail("MCP Client 未启用");
        }
        mcpClient.unregisterServer(serverId);
        return R.ok("已注销: " + serverId);
    }

    /**
     * 列出外部 Server 提供的所有工具
     */
    @GetMapping("/remote/tools")
    public R<List<McpToolDefinition>> listRemoteTools() {
        if (mcpClient == null) {
            return R.ok(List.of());
        }
        try {
            // McpClient.listRemoteTools() 为异步方法，这里同步等待结果（超时 60s，与底层 HTTP 读超时一致）
            return R.ok(mcpClient.listRemoteTools().get(60, TimeUnit.SECONDS));
        } catch (Exception e) {
            log.error("拉取外部 MCP 工具列表超时或失败", e);
            return R.fail("拉取外部工具列表失败: " + e.getMessage());
        }
    }

    /**
     * 调用外部工具
     */
    @PostMapping("/remote/call")
    public R<McpToolResult> callRemoteTool(@RequestBody Map<String, Object> body) {
        if (mcpClient == null) {
            return R.fail("MCP Client 未启用");
        }
        String serverId = (String) body.get("serverId");
        String toolName = (String) body.get("toolName");
        @SuppressWarnings("unchecked")
        Map<String, Object> arguments = (Map<String, Object>) body.get("arguments");
        if (toolName == null || toolName.isEmpty()) {
            return R.fail("toolName 不能为空");
        }
        // McpClient 远程调用为异步方法，返回 CompletableFuture，这里同步等待结果（超时 60s）
        CompletableFuture<McpToolResult> future;
        if (serverId == null || serverId.isEmpty()) {
            future = mcpClient.callRemoteToolByName(toolName, arguments);
        } else {
            future = mcpClient.callRemoteTool(serverId, toolName, arguments);
        }
        try {
            return R.ok(future.get(60, TimeUnit.SECONDS));
        } catch (Exception e) {
            log.error("调用外部 MCP 工具超时或失败: server={} tool={}", serverId, toolName, e);
            return R.fail("远程调用失败: " + e.getMessage());
        }
    }

    /**
     * MCP 状态总览
     */
    @GetMapping("/status")
    public R<Map<String, Object>> status() {
        Map<String, Object> status = new HashMap<>();
        status.put("serverEnabled", mcpServer != null);
        status.put("clientEnabled", mcpClient != null);
        status.put("localToolCount", mcpServer == null ? 0 : mcpServer.listTools().size());
        status.put("remoteServerCount", mcpClient == null ? 0 : mcpClient.listServers().size());
        // listRemoteTools() 为异步方法，同步等待结果以统计工具数量
        int remoteToolCount = 0;
        if (mcpClient != null) {
            try {
                remoteToolCount = mcpClient.listRemoteTools().get(60, TimeUnit.SECONDS).size();
            } catch (Exception e) {
                log.warn("统计外部 MCP 工具数量失败: {}", e.getMessage());
            }
        }
        status.put("remoteToolCount", remoteToolCount);
        return R.ok(status);
    }

}
