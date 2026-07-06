package com.dataphub.ai.monitor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * AI 调用链路追踪器
 * <p>
 * 内存版链路追踪，按 traceId 聚合 Span，支持构建调用树
 * 生产环境可替换为 OpenTelemetry + Jaeger
 *
 * @author DataHub
 */
@Slf4j
@Component
public class AiTracer {

    /** traceId -> spans（最近 N 条，防止内存溢出） */
    private final ConcurrentHashMap<String, ConcurrentLinkedQueue<AiTraceSpan>> traceMap = new ConcurrentHashMap<>();

    /** 最近保留的 trace 数量 */
    private static final int MAX_TRACES = 1000;

    /** 单个 trace 最多 span 数 */
    private static final int MAX_SPANS_PER_TRACE = 100;

    /**
     * 创建一个新的 traceId
     */
    public String createTrace() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 记录一个 span
     */
    public void recordSpan(AiTraceSpan span) {
        if (span == null || span.getTraceId() == null) {
            return;
        }
        try {
            ConcurrentLinkedQueue<AiTraceSpan> spans = traceMap.computeIfAbsent(
                    span.getTraceId(), k -> new ConcurrentLinkedQueue<>());
            if (spans.size() >= MAX_SPANS_PER_TRACE) {
                // 超出限制，丢弃最早的
                spans.poll();
            }
            spans.add(span);
            // 控制总 trace 数量
            if (traceMap.size() > MAX_TRACES) {
                String oldest = traceMap.keys().nextElement();
                traceMap.remove(oldest);
            }
        } catch (Exception e) {
            log.warn("记录 trace span 失败: {}", e.getMessage());
        }
    }

    /**
     * 查询某次 trace 的全部 span（按时间排序）
     */
    public List<AiTraceSpan> getTrace(String traceId) {
        ConcurrentLinkedQueue<AiTraceSpan> spans = traceMap.get(traceId);
        if (spans == null) {
            return Collections.emptyList();
        }
        List<AiTraceSpan> list = new ArrayList<>(spans);
        list.sort((a, b) -> {
            if (a.getStartTime() == null) return 1;
            if (b.getStartTime() == null) return -1;
            return a.getStartTime().compareTo(b.getStartTime());
        });
        return list;
    }

    /**
     * 列出最近的 traceId（按最后更新时间倒序）
     */
    public List<String> listRecentTraces(int limit) {
        List<String> all = new ArrayList<>(traceMap.keySet());
        return all.size() <= limit ? all : all.subList(0, limit);
    }

    /**
     * 清理指定 trace
     */
    public void clearTrace(String traceId) {
        traceMap.remove(traceId);
    }

    /**
     * 清空全部
     */
    public void clearAll() {
        traceMap.clear();
    }
}
