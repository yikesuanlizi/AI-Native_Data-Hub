package com.dataphub.ai.agent;

import com.dataphub.ai.strategy.AiRouter;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Multi-Agent 编排核心
 * 流程：workflowAgent 接收请求 → plannerAgent 分解 → 分发到 copilot/knowledge 执行 → 汇总结果
 * AI 未启用时返回降级提示，保证程序可启动。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AgentOrchestrator {

    /** LLM 调用超时阈值（秒），与 AiRouter 保持一致 */
    private static final long LLM_TIMEOUT_SECONDS = 60;

    private final AiRouter aiRouter;
    private final AgentMessageBus messageBus;
    private final ObjectMapper objectMapper;

    @Autowired(required = false)
    @Qualifier("plannerAgent")
    private ReActAgent plannerAgent;

    @Autowired(required = false)
    @Qualifier("copilotAgent")
    private ReActAgent copilotAgent;

    @Autowired(required = false)
    @Qualifier("workflowAgent")
    private ReActAgent workflowAgent;

    @Autowired(required = false)
    @Qualifier("knowledgeAgent")
    private ReActAgent knowledgeAgent;

    @PostConstruct
    public void init() {
        // 注册可用 Agent 到消息总线
        if (plannerAgent != null) messageBus.registerAgent("datahub-planner");
        if (copilotAgent != null) messageBus.registerAgent("datahub-copilot");
        if (workflowAgent != null) messageBus.registerAgent("datahub-workflow");
        if (knowledgeAgent != null) messageBus.registerAgent("datahub-knowledge");
        log.info("AgentOrchestrator 初始化完成，已注册 Agent: {}", messageBus.registeredAgents());
    }

    /**
     * 主入口：编排 Multi-Agent 执行用户请求
     */
    public String orchestrate(String userQuery, Long tenantId) {
        log.info("Multi-Agent 编排启动, tenantId={}, query={}", tenantId, userQuery);

        if (!isAgentAvailable()) {
            return "多 Agent 服务未启用（datahub.ai.enabled=false 或模型未配置），无法编排。请启用 AI 后重试。";
        }

        try {
            // 1. workflowAgent 接收用户请求
            log.info("workflowAgent 接收用户请求");
            AgentMessage inbound = AgentMessage.builder()
                    .fromAgent("user")
                    .toAgent("datahub-workflow")
                    .content(userQuery)
                    .messageType(AgentMessage.TYPE_TASK)
                    .build();
            messageBus.send(inbound);

            // 2. plannerAgent 分解任务
            List<AgentTask> subtasks = decomposeTask(userQuery, tenantId);
            log.info("plannerAgent 分解出 {} 个子任务", subtasks.size());

            // 3. 分发执行
            List<AgentTask> executed = new ArrayList<>();
            for (AgentTask task : subtasks) {
                AgentTask done = dispatchTask(task);
                executed.add(done);
            }

            // 4. 汇总结果
            return aggregateResults(executed);
        } catch (Exception e) {
            log.error("Multi-Agent 编排失败: {}", e.getMessage(), e);
            return "Multi-Agent 编排失败: " + e.getMessage();
        }
    }

    /**
     * 调 plannerAgent 分解任务，返回子任务列表
     * agent 不可用时返回单任务降级
     */
    public List<AgentTask> decomposeTask(String description, Long tenantId) {
        log.info("plannerAgent 分解任务: {}", description);

        if (plannerAgent == null) {
            log.warn("plannerAgent 不可用，降级为单任务");
            return List.of(buildFallbackTask(description));
        }

        try {
            // 用 CompletableFuture + orTimeout 包装，避免 plannerAgent 调用无限阻塞；
            // 超时或异常时 exceptionally 返回 null，由下方 null 检查降级为单任务
            Msg response = CompletableFuture.supplyAsync(() -> plannerAgent.call(Msg.builder()
                            .role(MsgRole.USER)
                            .textContent("请将以下需求拆解为子任务：\n" + description)
                            .build()).block())
                    .orTimeout(LLM_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .exceptionally(ex -> {
                        log.error("plannerAgent 调用超时或异常: {}", ex.getMessage(), ex);
                        return null;
                    }).join();

            if (response == null || response.getTextContent() == null
                    || response.getTextContent().isBlank()) {
                log.warn("plannerAgent 无响应，降级为单任务");
                return List.of(buildFallbackTask(description));
            }

            return parseTasks(response.getTextContent(), description);
        } catch (Exception e) {
            log.error("plannerAgent 调用失败: {}", e.getMessage(), e);
            return List.of(buildFallbackTask(description));
        }
    }

    /**
     * 根据 task.assignedTo 分发到对应 Agent 执行
     */
    public AgentTask dispatchTask(AgentTask task) {
        task.setStatus(AgentTask.STATUS_RUNNING);
        ReActAgent target = selectAgent(task.getAssignedTo());

        if (target == null) {
            task.setStatus(AgentTask.STATUS_FAILED);
            task.setResult("目标 Agent 不可用: " + task.getAssignedTo());
            task.setCompletedAt(LocalDateTime.now());
            log.warn("任务分发失败，Agent 不可用: taskId={}, assignedTo={}",
                    task.getTaskId(), task.getAssignedTo());
            return task;
        }

        // 通过消息总线通知目标 Agent
        messageBus.send(AgentMessage.builder()
                .fromAgent("datahub-workflow")
                .toAgent(agentQueueName(task.getAssignedTo()))
                .content(task.getDescription())
                .messageType(AgentMessage.TYPE_TASK)
                .taskId(task.getTaskId())
                .build());

        try {
            // 用 CompletableFuture + orTimeout 包装，避免目标 Agent 调用无限阻塞；
            // 超时或异常时 exceptionally 返回 null，由下方 null 检查按降级处理
            Msg resp = CompletableFuture.supplyAsync(() -> target.call(Msg.builder()
                            .role(MsgRole.USER)
                            .textContent(task.getDescription())
                            .build()).block())
                    .orTimeout(LLM_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                    .exceptionally(ex -> {
                        log.error("Agent 调用超时或异常: taskId={}, assignedTo={}, err={}",
                                task.getTaskId(), task.getAssignedTo(), ex.getMessage(), ex);
                        return null;
                    }).join();
            if (resp == null) {
                // 超时或异常返回 null，按降级处理：标记任务失败
                task.setResult("Agent 调用超时或异常，请稍后重试");
                task.setStatus(AgentTask.STATUS_FAILED);
                log.warn("任务降级（超时/异常）: taskId={}, assignedTo={}",
                        task.getTaskId(), task.getAssignedTo());
            } else {
                String result = resp.getTextContent() != null ? resp.getTextContent() : "无响应";
                task.setResult(result);
                task.setStatus(AgentTask.STATUS_SUCCESS);
                log.info("任务执行成功: taskId={}, assignedTo={}", task.getTaskId(), task.getAssignedTo());
            }
        } catch (Exception e) {
            task.setResult("执行失败: " + e.getMessage());
            task.setStatus(AgentTask.STATUS_FAILED);
            log.error("Agent 执行任务失败: taskId={}, assignedTo={}, err={}",
                    task.getTaskId(), task.getAssignedTo(), e.getMessage(), e);
        }
        task.setCompletedAt(LocalDateTime.now());
        return task;
    }

    /**
     * 汇总子任务结果
     */
    public String aggregateResults(List<AgentTask> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            return "无任务结果可汇总";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("## Multi-Agent 执行结果汇总\n\n");
        int successCount = 0;
        int idx = 1;
        for (AgentTask t : tasks) {
            sb.append("### 子任务 ").append(idx++).append("（").append(t.getAssignedTo()).append("）\n");
            sb.append("- 描述: ").append(t.getDescription()).append("\n");
            sb.append("- 状态: ").append(t.getStatus()).append("\n");
            sb.append("- 结果: \n").append(t.getResult() != null ? t.getResult() : "无").append("\n\n");
            if (AgentTask.STATUS_SUCCESS.equals(t.getStatus())) successCount++;
        }
        sb.append("---\n");
        sb.append("共 ").append(tasks.size()).append(" 个子任务，成功 ").append(successCount)
                .append(" 个，失败 ").append(tasks.size() - successCount).append(" 个。");
        return sb.toString();
    }

    /**
     * 列出当前注册的 Agent
     */
    public List<String> listAgents() {
        List<String> agents = new ArrayList<>();
        if (plannerAgent != null) agents.add("datahub-planner");
        if (copilotAgent != null) agents.add("datahub-copilot");
        if (workflowAgent != null) agents.add("datahub-workflow");
        if (knowledgeAgent != null) agents.add("datahub-knowledge");
        return agents;
    }

    // ===== 内部方法 =====

    private boolean isAgentAvailable() {
        return workflowAgent != null && plannerAgent != null
                && (copilotAgent != null || knowledgeAgent != null);
    }

    private ReActAgent selectAgent(String assignedTo) {
        if (assignedTo == null) return copilotAgent;
        return switch (assignedTo.toLowerCase()) {
            case "knowledge" -> knowledgeAgent;
            case "planner" -> plannerAgent;
            case "workflow" -> workflowAgent;
            default -> copilotAgent;
        };
    }

    private String agentQueueName(String assignedTo) {
        if (assignedTo == null) return "datahub-copilot";
        return switch (assignedTo.toLowerCase()) {
            case "knowledge" -> "datahub-knowledge";
            case "planner" -> "datahub-planner";
            case "workflow" -> "datahub-workflow";
            default -> "datahub-copilot";
        };
    }

    private AgentTask buildFallbackTask(String description) {
        return AgentTask.builder()
                .taskId(UUID.randomUUID().toString())
                .description(description)
                .assignedTo("copilot")
                .status(AgentTask.STATUS_PENDING)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private List<AgentTask> parseTasks(String text, String originalDesc) {
        String json = extractJsonArray(text);
        if (json == null) {
            log.warn("plannerAgent 输出未找到 JSON 数组，降级为单任务");
            return List.of(buildFallbackTask(originalDesc));
        }
        try {
            List<Map<String, String>> items = objectMapper.readValue(json, new TypeReference<>() {});
            List<AgentTask> tasks = new ArrayList<>();
            for (Map<String, String> item : items) {
                tasks.add(AgentTask.builder()
                        .taskId(UUID.randomUUID().toString())
                        .description(item.getOrDefault("description", originalDesc))
                        .assignedTo(item.getOrDefault("assignedTo", "copilot"))
                        .status(AgentTask.STATUS_PENDING)
                        .createdAt(LocalDateTime.now())
                        .build());
            }
            return tasks.isEmpty() ? List.of(buildFallbackTask(originalDesc)) : tasks;
        } catch (Exception e) {
            log.warn("任务 JSON 解析失败: {}", e.getMessage());
            return List.of(buildFallbackTask(originalDesc));
        }
    }

    private String extractJsonArray(String text) {
        if (text == null) return null;
        int start = text.indexOf('[');
        int end = text.lastIndexOf(']');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return null;
    }
}
