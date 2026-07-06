package com.dataphub.ai.mcp;

import lombok.Builder;
import lombok.Data;

/**
 * MCP 工具调用结果
 *
 * @author DataHub
 */
@Data
@Builder
public class McpToolResult {

    /** 是否成功 */
    private boolean success;

    /** 结果内容（文本） */
    private String content;

    /** 结构化结果（JSON 字符串，可选） */
    private String structured;

    /** 错误信息（失败时） */
    private String error;

    /** 耗时（毫秒） */
    private Long latencyMs;

    public static McpToolResult success(String content) {
        return McpToolResult.builder()
                .success(true)
                .content(content)
                .build();
    }

    public static McpToolResult success(String content, String structured) {
        return McpToolResult.builder()
                .success(true)
                .content(content)
                .structured(structured)
                .build();
    }

    public static McpToolResult fail(String error) {
        return McpToolResult.builder()
                .success(false)
                .error(error)
                .build();
    }

}
