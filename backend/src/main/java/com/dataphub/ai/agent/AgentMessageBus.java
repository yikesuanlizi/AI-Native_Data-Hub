package com.dataphub.ai.agent;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Agent 间消息传递总线
 * 使用内存队列（BlockingQueue）维护每个 Agent 的消息队列，简化实现。
 */
@Slf4j
@Component
public class AgentMessageBus {

    private final Map<String, BlockingQueue<AgentMessage>> queues = new ConcurrentHashMap<>();

    /**
     * 注册 Agent 消息队列
     */
    public void registerAgent(String agentName) {
        queues.putIfAbsent(agentName, new LinkedBlockingQueue<>());
        log.info("Agent 消息队列已注册: {}", agentName);
    }

    /**
     * 发送消息到目标 Agent 队列
     */
    public void send(AgentMessage msg) {
        if (msg == null || msg.getToAgent() == null) {
            log.warn("消息或目标 Agent 为空，丢弃: {}", msg);
            return;
        }
        BlockingQueue<AgentMessage> queue = queues.get(msg.getToAgent());
        if (queue == null) {
            log.warn("目标 Agent 未注册，丢弃消息: toAgent={}", msg.getToAgent());
            return;
        }
        queue.offer(msg);
        log.debug("消息已发送: {} -> {} (type={}, taskId={})",
                msg.getFromAgent(), msg.getToAgent(), msg.getMessageType(), msg.getTaskId());
    }

    /**
     * 从指定 Agent 队列拉取消息，超时返回 null
     */
    public AgentMessage receive(String agentName, long timeoutMs) {
        BlockingQueue<AgentMessage> queue = queues.get(agentName);
        if (queue == null) {
            log.warn("Agent 未注册，无法接收消息: {}", agentName);
            return null;
        }
        try {
            return queue.poll(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("接收消息被中断: agent={}", agentName);
            return null;
        }
    }

    /**
     * 广播消息给所有已注册 Agent（除发送方外）
     */
    public void broadcast(AgentMessage msg) {
        if (msg == null) return;
        queues.forEach((name, queue) -> {
            if (!name.equals(msg.getFromAgent())) {
                queue.offer(msg.toBuilder().toAgent(name).build());
            }
        });
        log.debug("消息已广播: from={}, 接收方数量={}", msg.getFromAgent(), queues.size() - 1);
    }

    /**
     * 获取已注册的 Agent 名称列表
     */
    public java.util.Set<String> registeredAgents() {
        return java.util.Collections.unmodifiableSet(queues.keySet());
    }
}
