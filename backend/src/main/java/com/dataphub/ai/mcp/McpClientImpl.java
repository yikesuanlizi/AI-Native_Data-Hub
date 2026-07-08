package com.dataphub.ai.mcp;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP Client 实现
 * <p>
 * Phase 6.3 实现：通过 HTTP 调用外部 MCP Server，注册并调用远程工具。
 * <p>
 * 协议约定（兼容 MCP JSON-RPC 风格）：
 * <ul>
 *   <li>GET  {serverUrl}/tools/list  → List&lt;McpToolDefinition&gt;</li>
 *   <li>POST {serverUrl}/tools/call  body:{toolName, arguments} → McpToolResult</li>
 * </ul>
 *
 * @author DataHub
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "datahub.ai.mcp.client-enabled", havingValue = "true")
public class McpClientImpl implements McpClient {

    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    /** 外部 Server 注册表：serverId -> serverUrl */
    private final Map<String, String> serverRegistry = new ConcurrentHashMap<>();

    /** 工具到 Server 的反向索引：toolName -> serverId（用于按工具名路由） */
    private final Map<String, String> toolToServerIndex = new ConcurrentHashMap<>();

    @Autowired
    public McpClientImpl(ObjectMapper objectMapper, McpProperties mcpProperties) {
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder()
                .requestFactory(new org.springframework.http.client.SimpleClientHttpRequestFactory() {{
                    setConnectTimeout((int) Duration.ofSeconds(10).toMillis());
                    setReadTimeout((int) Duration.ofSeconds(60).toMillis());
                }})
                .build();

        // 启动时注册配置文件中的外部 Server
        if (mcpProperties != null && mcpProperties.getRemoteServers() != null) {
            for (McpProperties.RemoteServer rs : mcpProperties.getRemoteServers()) {
                if (rs.getServerId() != null && rs.getServerUrl() != null) {
                    registerServer(rs.getServerId(), rs.getServerUrl());
                }
            }
        }
    }

    @Override
    public void registerServer(String serverId, String serverUrl) {
        if (serverId == null || serverUrl == null) {
            log.warn("注册 MCP Server 失败：serverId 或 serverUrl 为空");
            return;
        }
        serverRegistry.put(serverId, serverUrl);
        log.info("注册 MCP Server: {} -> {}", serverId, serverUrl);
        // 主动拉取工具列表建立索引
        try {
            refreshToolIndex(serverId, serverUrl);
        } catch (Exception e) {
            log.warn("拉取 MCP Server {} 工具列表失败: {}", serverId, e.getMessage());
        }
    }

    @Override
    public void unregisterServer(String serverId) {
        String removed = serverRegistry.remove(serverId);
        if (removed != null) {
            // 清理工具索引
            toolToServerIndex.entrySet().removeIf(e -> serverId.equals(e.getValue()));
            log.info("注销 MCP Server: {}", serverId);
        }
    }

    @Override
    public List<String> listServers() {
        return new ArrayList<>(serverRegistry.keySet());
    }

    @Async("mcpExecutor")
    @Override
    public CompletableFuture<List<McpToolDefinition>> listRemoteTools() {
        // 异步拉取所有外部 Server 的工具列表（GET /tools/list 网络调用）
        return CompletableFuture.supplyAsync(() -> {
            List<McpToolDefinition> all = new ArrayList<>();
            for (Map.Entry<String, String> entry : serverRegistry.entrySet()) {
                try {
                    List<McpToolDefinition> tools = fetchTools(entry.getKey(), entry.getValue());
                    all.addAll(tools);
                } catch (Exception e) {
                    log.warn("拉取 Server {} 工具列表失败: {}", entry.getKey(), e.getMessage());
                }
            }
            return all;
        });
    }

    @Async("mcpExecutor")
    @Override
    public CompletableFuture<McpToolResult> callRemoteTool(String serverId, String toolName, Map<String, Object> arguments) {
        String serverUrl = serverRegistry.get(serverId);
        if (serverUrl == null) {
            return CompletableFuture.completedFuture(McpToolResult.fail("未注册的 MCP Server: " + serverId));
        }
        // 异步发起对外部 MCP Server 的工具调用（POST /tools/call 网络调用）
        return CompletableFuture.supplyAsync(() -> invokeRemoteTool(serverId, serverUrl, toolName, arguments));
    }

    @Async("mcpExecutor")
    @Override
    public CompletableFuture<McpToolResult> callRemoteToolByName(String toolName, Map<String, Object> arguments) {
        String serverId = toolToServerIndex.get(toolName);
        if (serverId == null) {
            // 索引未命中，全量刷新一次
            for (Map.Entry<String, String> entry : serverRegistry.entrySet()) {
                try {
                    refreshToolIndex(entry.getKey(), entry.getValue());
                } catch (Exception ignored) {}
            }
            serverId = toolToServerIndex.get(toolName);
        }
        if (serverId == null) {
            return CompletableFuture.completedFuture(McpToolResult.fail("未找到提供工具 " + toolName + " 的 MCP Server"));
        }
        String serverUrl = serverRegistry.get(serverId);
        if (serverUrl == null) {
            return CompletableFuture.completedFuture(McpToolResult.fail("未注册的 MCP Server: " + serverId));
        }
        final String resolvedServerId = serverId;
        final String resolvedServerUrl = serverUrl;
        // 注意：此处不能直接调用 this.callRemoteTool(...)，@Async 自调用不经过 Spring 代理会失效，
        // 因此直接异步执行 invokeRemoteTool 网络调用逻辑。
        return CompletableFuture.supplyAsync(() -> invokeRemoteTool(resolvedServerId, resolvedServerUrl, toolName, arguments));
    }

    // ============ 私有方法 ============

    private void refreshToolIndex(String serverId, String serverUrl) {
        List<McpToolDefinition> tools = fetchTools(serverId, serverUrl);
        for (McpToolDefinition tool : tools) {
            if (tool.getName() != null) {
                toolToServerIndex.put(tool.getName(), serverId);
            }
        }
    }

    private List<McpToolDefinition> fetchTools(String serverId, String serverUrl) {
        try {
            String json = restClient.get()
                    .uri(serverUrl + "/tools/list")
                    .retrieve()
                    .body(String.class);
            if (json == null || json.isEmpty()) {
                return new ArrayList<>();
            }
            // 兼容 R 包装和裸数组两种返回格式
            List<McpToolDefinition> tools = parseToolList(json);
            // 标记 source
            for (McpToolDefinition tool : tools) {
                tool.setSource("remote:" + serverId);
            }
            return tools;
        } catch (Exception e) {
            log.warn("拉取 Server {} ({}) 工具列表失败: {}", serverId, serverUrl, e.getMessage());
            return new ArrayList<>();
        }
    }

    @SuppressWarnings("unchecked")
    private List<McpToolDefinition> parseToolList(String json) {
        try {
            // 先尝试直接解析为数组
            return objectMapper.readValue(json, new TypeReference<List<McpToolDefinition>>() {});
        } catch (Exception e1) {
            try {
                // 尝试解析 R 包装格式 {code:200, data:[...]}
                Map<String, Object> wrapper = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
                Object data = wrapper.get("data");
                if (data == null) {
                    return new ArrayList<>();
                }
                return objectMapper.convertValue(data, new TypeReference<List<McpToolDefinition>>() {});
            } catch (Exception e2) {
                log.warn("解析工具列表失败: {}", e2.getMessage());
                return new ArrayList<>();
            }
        }
    }

    private McpToolResult invokeRemoteTool(String serverId, String serverUrl, String toolName, Map<String, Object> arguments) {
        long start = System.currentTimeMillis();
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("toolName", toolName);
            body.put("arguments", arguments == null ? new HashMap<>() : arguments);

            String json = restClient.post()
                    .uri(serverUrl + "/tools/call")
                    .header("Content-Type", "application/json")
                    .body(body)
                    .retrieve()
                    .body(String.class);

            if (json == null || json.isEmpty()) {
                return McpToolResult.builder()
                        .success(false)
                        .error("远程 Server 返回空响应")
                        .latencyMs(System.currentTimeMillis() - start)
                        .build();
            }

            McpToolResult result = parseResult(json);
            result.setLatencyMs(System.currentTimeMillis() - start);
            return result;
        } catch (Exception e) {
            log.error("调用远程 MCP 工具失败: server={} tool={}", serverId, toolName, e);
            return McpToolResult.builder()
                    .success(false)
                    .error("远程调用失败: " + e.getMessage())
                    .latencyMs(System.currentTimeMillis() - start)
                    .build();
        }
    }

    private McpToolResult parseResult(String json) {
        try {
            // 先尝试直接解析为 McpToolResult
            return objectMapper.readValue(json, McpToolResult.class);
        } catch (Exception e1) {
            try {
                // 尝试 R 包装格式
                Map<String, Object> wrapper = objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
                Object data = wrapper.get("data");
                if (data == null) {
                    McpToolResult r = McpToolResult.fail(wrapper.getOrDefault("message", "未知错误").toString());
                    return r;
                }
                return objectMapper.convertValue(data, McpToolResult.class);
            } catch (Exception e2) {
                return McpToolResult.fail("解析响应失败: " + e2.getMessage());
            }
        }
    }

}
