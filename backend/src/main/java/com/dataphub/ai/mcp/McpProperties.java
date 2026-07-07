package com.dataphub.ai.mcp;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * MCP 配置
 * <p>
 * 在 application.yml 中配置：
 * <pre>
 * datahub:
 *   ai:
 *     mcp:
 *       server-enabled: true
 *       client-enabled: true
 *       remote-servers:
 *         - server-id: weather
 *           server-url: http://localhost:8090/api/mcp/v1
 *         - server-id: search
 *           server-url: http://localhost:8091/api/mcp/v1
 * </pre>
 *
 * @author DataHub
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "datahub.ai.mcp")
public class McpProperties {

    /** 是否启用 MCP Server（暴露本地能力） */
    private boolean serverEnabled = true;

    /** 是否启用 MCP Client（接入外部工具） */
    private boolean clientEnabled = false;

    /** 外部 MCP Server 列表 */
    private List<RemoteServer> remoteServers = new ArrayList<>();

    @Data
    public static class RemoteServer {
        private String serverId;
        private String serverUrl;
    }

}
