package com.dataphub.ai.agent;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 任务分解的数据结构
 */
@Data
@Builder
public class AgentTask {

    /** 任务状态常量 */
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    @Builder.Default
    private String taskId = java.util.UUID.randomUUID().toString();

    /** 父任务ID（顶层任务为 null） */
    private String parentTaskId;

    /** 任务描述 */
    private String description;

    /** 分配给哪个 Agent：planner / copilot / knowledge / workflow */
    private String assignedTo;

    @Builder.Default
    private String status = STATUS_PENDING;

    /** 子任务列表 */
    private List<AgentTask> subtasks;

    /** 执行结果 */
    private String result;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /** 完成时间 */
    private LocalDateTime completedAt;
}
