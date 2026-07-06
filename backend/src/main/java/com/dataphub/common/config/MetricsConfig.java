package com.dataphub.common.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 监控指标配置
 * <p>
 * Phase 7.2 实现：自定义业务指标，通过 Micrometer 暴露给 Prometheus。
 * <p>
 * 指标体系：
 * <ul>
 *   <li>datahub.ai.calls.total：AI 调用总次数（按 skill/strategyLevel 维度）</li>
 *   <li>datahub.ai.call.duration：AI 调用耗时分布</li>
 *   <li>datahub.ai.tokens：AI Token 消耗（input/output）</li>
 *   <li>datahub.rag.retrieval.total：RAG 检索次数</li>
 *   <li>datahub.rag.retrieval.duration：RAG 检索耗时</li>
 *   <li>datahub.knowledge.ingest.total：知识库向量化次数</li>
 *   <li>datahub.sql.execute.total：SQL 执行次数</li>
 *   <li>datahub.sql.execute.duration：SQL 执行耗时</li>
 * </ul>
 *
 * @author DataHub
 */
@Configuration
public class MetricsConfig {

    /**
     * AI 调用次数计数器（按 skill 维度）
     */
    @Bean
    public Counter aiCallCounter(MeterRegistry registry) {
        return Counter.builder("datahub.ai.calls.total")
                .description("AI 调用总次数")
                .tag("component", "ai")
                .register(registry);
    }

    /**
     * AI 调用耗时分布
     */
    @Bean
    public Timer aiCallTimer(MeterRegistry registry) {
        return Timer.builder("datahub.ai.call.duration")
                .description("AI 调用耗时分布")
                .publishPercentiles(0.5, 0.9, 0.99)
                .register(registry);
    }

    /**
     * RAG 检索耗时分布
     */
    @Bean
    public Timer ragRetrievalTimer(MeterRegistry registry) {
        return Timer.builder("datahub.rag.retrieval.duration")
                .description("RAG 检索耗时分布")
                .publishPercentiles(0.5, 0.9, 0.99)
                .register(registry);
    }

    /**
     * SQL 执行耗时分布
     */
    @Bean
    public Timer sqlExecuteTimer(MeterRegistry registry) {
        return Timer.builder("datahub.sql.execute.duration")
                .description("SQL 执行耗时分布")
                .publishPercentiles(0.5, 0.9, 0.99)
                .register(registry);
    }

    /**
     * 知识库向量化次数计数器
     */
    @Bean
    public Counter knowledgeIngestCounter(MeterRegistry registry) {
        return Counter.builder("datahub.knowledge.ingest.total")
                .description("知识库向量化总次数")
                .tag("component", "rag")
                .register(registry);
    }

    /**
     * MCP 工具调用次数计数器
     */
    @Bean
    public Counter mcpToolCallCounter(MeterRegistry registry) {
        return Counter.builder("datahub.mcp.tool.calls.total")
                .description("MCP 工具调用总次数")
                .tag("component", "mcp")
                .register(registry);
    }

    /**
     * 将自定义 MeterBinder 注入 registry（用于绑定 JVM/缓存等指标）
     */
    @Bean
    public MeterBinder meterBinder() {
        return registry -> {
            // 这里可注册额外的自定义指标
            // JVM、HikariCP、Redis 等指标由各组件自动绑定
        };
    }

}
