package com.dataphub.ai.agent;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Agent 间消息传递的数据结构
 */
@Data
@Builder(toBuilder = true)
public class AgentMessage {

    /** 消息类型常量 */
    public static final String TYPE_TASK = "TASK";
    public static final String TYPE_RESULT = "RESULT";
    public static final String TYPE_QUERY = "QUERY";
    public static final String TYPE_CONTROL = "CONTROL";

    @Builder.Default
    private String id = java.util.UUID.randomUUID().toString();

    /** 发送方 Agent 名称 */
    private String fromAgent;

    /** 接收方 Agent 名称 */
    private String toAgent;

    /** 消息内容 */
    private String content;

    /** 消息类型：TASK / RESULT / QUERY / CONTROL */
    private String messageType;

    /** 关联任务ID */
    private String taskId;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /** 扩展元数据 */
    private Map<String, Object> metadata;
}
