package com.dataphub.common.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 异步任务配置
 * <p>
 * Phase 7.3 性能优化：为 AI 调用、向量化、日志写入等异步任务提供独立线程池，
 * 避免阻塞 Tomcat 主线程。
 * <p>
 * 线程池策略：
 * <ul>
 *   <li>aiExecutor：AI 调用专用（长耗时，低并发）</li>
 *   <li>ragExecutor：RAG 检索/向量化专用（CPU 密集型）</li>
 *   <li>logExecutor：日志写入专用（IO 密集型）</li>
 *   <li>mcpExecutor：MCP 远程调用专用（IO 密集型）</li>
 *   <li>engineExecutor：执行引擎专用（ETL/工作流/调度/质量/数仓DDL，重量级长任务）</li>
 * </ul>
 *
 * @author DataHub
 */
@Slf4j
@Configuration
@EnableAsync
@lombok.RequiredArgsConstructor
@ConfigurationProperties(prefix = "datahub.executors")
public class AsyncExecutorConfig {

    private final TenantContextTaskDecorator taskDecorator;

    /** AI 调用线程池配置 */
    private PoolConfig ai = new PoolConfig(2, 8, 100, "ai-");
    /** RAG 检索/向量化线程池配置 */
    private PoolConfig rag = new PoolConfig(2, 8, 200, "rag-");
    /** 日志写入线程池配置 */
    private PoolConfig logPool = new PoolConfig(2, 4, 500, "log-");
    /** MCP 远程调用线程池配置 */
    private PoolConfig mcp = new PoolConfig(2, 8, 100, "mcp-");
    /** 执行引擎线程池配置（ETL/工作流/调度/质量/数仓DDL） */
    private PoolConfig engine = new PoolConfig(4, 16, 200, "engine-");

    @lombok.Data
    public static class PoolConfig {
        private int core;
        private int max;
        private int queue;
        private String prefix;

        public PoolConfig() {}

        public PoolConfig(int core, int max, int queue, String prefix) {
            this.core = core;
            this.max = max;
            this.queue = queue;
            this.prefix = prefix;
        }
    }

    /**
     * AI 调用线程池（异步执行 AiRouter.route 等）
     */
    @Bean("aiExecutor")
    public Executor aiExecutor() {
        return buildExecutor(ai, "aiExecutor");
    }

    /**
     * RAG 检索/向量化线程池
     */
    @Bean("ragExecutor")
    public Executor ragExecutor() {
        return buildExecutor(rag, "ragExecutor");
    }

    /**
     * 日志写入线程池
     */
    @Bean("logExecutor")
    public Executor logExecutor() {
        return buildExecutor(logPool, "logExecutor");
    }

    /**
     * MCP 远程调用线程池
     */
    @Bean("mcpExecutor")
    public Executor mcpExecutor() {
        return buildExecutor(mcp, "mcpExecutor");
    }

    /**
     * 执行引擎线程池（ETL/工作流/调度/质量/数仓DDL）
     */
    @Bean("engineExecutor")
    public Executor engineExecutor() {
        return buildExecutor(engine, "engineExecutor");
    }

    private Executor buildExecutor(PoolConfig cfg, String name) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(cfg.getCore());
        executor.setMaxPoolSize(cfg.getMax());
        executor.setQueueCapacity(cfg.getQueue());
        executor.setThreadNamePrefix(cfg.getPrefix());
        // 队列满后由调用线程执行（避免任务丢失）
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 优雅停机
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        // 传递租户/用户上下文到异步线程
        executor.setTaskDecorator(taskDecorator);
        executor.initialize();
        log.info("线程池 {} 初始化完成: core={}, max={}, queue={}, prefix={}",
                name, cfg.getCore(), cfg.getMax(), cfg.getQueue(), cfg.getPrefix());
        return executor;
    }

    public PoolConfig getAi() { return ai; }
    public void setAi(PoolConfig ai) { this.ai = ai; }
    public PoolConfig getRag() { return rag; }
    public void setRag(PoolConfig rag) { this.rag = rag; }
    public PoolConfig getLogPool() { return logPool; }
    public void setLogPool(PoolConfig logPool) { this.logPool = logPool; }
    public PoolConfig getMcp() { return mcp; }
    public void setMcp(PoolConfig mcp) { this.mcp = mcp; }
    public PoolConfig getEngine() { return engine; }
    public void setEngine(PoolConfig engine) { this.engine = engine; }

}
