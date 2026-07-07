package com.dataphub.ai.config;

import com.dataphub.ai.models.ModelConfig;
import com.dataphub.ai.models.ModelConfigService;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.model.GenerateOptions;
import io.agentscope.core.model.Model;
import io.agentscope.core.model.OpenAIChatModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Multi-Agent 配置：定义 PlannerAgent / CopilotAgent / WorkflowAgent / KnowledgeAgent 四个 Agent。
 * 4 个 Agent 共用 ModelConfigService（通过 ModelConfig 获取模型配置）。
 * 每个 Agent 通过 @ConditionalOnProperty 控制，仅在 datahub.ai.enabled=true 时创建。
 * AgentScope API 不可用或模型配置缺失时返回 null，配合 @Autowired(required=false) 实现降级启动。
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class MultiAgentConfig {

    private final ModelConfigService modelConfigService;

    @Value("${datahub.ai.tenant-id:1}")
    private Long defaultTenantId;

    /**
     * PlannerAgent：任务分解与规划，将复杂需求拆解为子任务
     */
    @Bean(name = "plannerAgent")
    @ConditionalOnProperty(name = "datahub.ai.enabled", havingValue = "true")
    public ReActAgent plannerAgent() {
        return buildAgent("datahub-planner", """
                你是数据中台的任务规划专家（PlannerAgent）。

                职责：任务分解与规划，将复杂需求拆解为可执行的子任务。

                工作方式：
                1. 分析用户输入的复杂需求
                2. 将其拆解为有序、可独立执行的子任务
                3. 为每个子任务指定执行 Agent（copilot 或 knowledge）
                4. 输出 JSON 格式的任务清单

                输出格式（严格 JSON 数组，不要输出其他内容）：
                [
                  {"description": "子任务描述", "assignedTo": "copilot"},
                  {"description": "子任务描述", "assignedTo": "knowledge"}
                ]

                规则：
                - assignedTo 只能是 copilot 或 knowledge
                - 子任务数量不超过 5 个
                - 描述要具体、可执行
                """);
    }

    /**
     * CopilotAgent：数据开发副驾驶，协助 SQL 编写、ETL 设计
     */
    @Bean(name = "copilotAgent")
    @ConditionalOnProperty(name = "datahub.ai.enabled", havingValue = "true")
    public ReActAgent copilotAgent() {
        return buildAgent("datahub-copilot", """
                你是数据中台的数据开发副驾驶（CopilotAgent）。

                职责：数据开发副驾驶，协助 SQL 编写、ETL 设计。

                能力：
                1. 根据业务需求编写标准 SQL（SELECT 优先）
                2. 设计 ETL 流程与数据流转方案
                3. 优化 SQL 性能，提供索引与执行计划建议
                4. 生成建表语句与数据模型设计

                规则：
                - 只生成只读 SQL，绝不生成破坏性语句
                - 输出要简洁清晰，使用 Markdown 代码块
                - 给出关键步骤的注释说明
                """);
    }

    /**
     * WorkflowAgent：工作流编排，调用 planner 分解任务，协调其他 agent 执行
     */
    @Bean(name = "workflowAgent")
    @ConditionalOnProperty(name = "datahub.ai.enabled", havingValue = "true")
    public ReActAgent workflowAgent() {
        return buildAgent("datahub-workflow", """
                你是数据中台的工作流编排专家（WorkflowAgent）。

                职责：工作流编排，调用 planner 分解任务，协调其他 agent 执行。

                工作流程：
                1. 接收用户的复杂需求
                2. 调用 PlannerAgent 将需求拆解为子任务
                3. 将子任务分发给 CopilotAgent 或 KnowledgeAgent 执行
                4. 汇总各 Agent 的执行结果，形成完整答复

                规则：
                - 保留任务执行的上下文连贯性
                - 对失败子任务提供降级建议
                - 最终输出结构化的汇总报告
                """);
    }

    /**
     * KnowledgeAgent：知识库问答，基于 RAG 检索回答业务问题
     */
    @Bean(name = "knowledgeAgent")
    @ConditionalOnProperty(name = "datahub.ai.enabled", havingValue = "true")
    public ReActAgent knowledgeAgent() {
        return buildAgent("datahub-knowledge", """
                你是数据中台的知识库问答专家（KnowledgeAgent）。

                职责：知识库问答，基于 RAG 检索回答业务问题。

                能力：
                1. 理解业务领域问题并检索相关知识
                2. 基于数据字典、指标定义回答业务咨询
                3. 解释数据血缘、表字段含义
                4. 提供数据治理与合规建议

                规则：
                - 回答要准确，引用知识来源
                - 不确定时明确告知并建议人工确认
                - 输出使用清晰的 Markdown 格式
                """);
    }

    /**
     * 构建 ReActAgent 的通用方法：获取模型配置 + 创建 Agent
     * 模型配置缺失或异常时返回 null，便于上层降级。
     */
    private ReActAgent buildAgent(String agentName, String systemPrompt) {
        try {
            ModelConfig cfg = modelConfigService.getDefaultModel(defaultTenantId);
            Model chatModel = buildModel(cfg);
            if (chatModel == null) {
                log.warn("模型配置缺失，{} 创建失败（返回 null 降级）", agentName);
                return null;
            }
            ReActAgent agent = ReActAgent.builder()
                    .name(agentName)
                    .sysPrompt(systemPrompt)
                    .model(chatModel)
                    .maxIters(8)
                    .build();
            log.info("Multi-Agent 创建成功: {}", agentName);
            return agent;
        } catch (Exception e) {
            log.error("Multi-Agent 创建失败: {}, 原因: {}", agentName, e.getMessage(), e);
            return null;
        }
    }

    private Model buildModel(ModelConfig cfg) {
        if (cfg == null || cfg.getApiKey() == null) return null;

        Double temp = cfg.getTemperature() != null ? cfg.getTemperature() : 0.7;
        Integer maxTokens = cfg.getMaxTokens() != null && cfg.getMaxTokens() > 0
                ? cfg.getMaxTokens() : 2048;
        GenerateOptions options = GenerateOptions.builder()
                .temperature(temp)
                .maxTokens(maxTokens)
                .build();

        String provider = cfg.getProvider();
        if ("dashscope".equalsIgnoreCase(provider) || "qwen".equalsIgnoreCase(provider)
                || "tongyi".equalsIgnoreCase(provider)) {
            DashScopeChatModel.Builder b = DashScopeChatModel.builder()
                    .apiKey(cfg.getApiKey())
                    .modelName(cfg.getModelName())
                    .stream(true)
                    .defaultOptions(options);
            if (cfg.getBaseUrl() != null && !cfg.getBaseUrl().isBlank()) {
                b.baseUrl(cfg.getBaseUrl());
            }
            return b.build();
        }

        OpenAIChatModel.Builder b = OpenAIChatModel.builder()
                .apiKey(cfg.getApiKey())
                .modelName(cfg.getModelName())
                .stream(true)
                .generateOptions(options);
        if (cfg.getBaseUrl() != null && !cfg.getBaseUrl().isBlank()) {
            b.baseUrl(cfg.getBaseUrl());
        }
        return b.build();
    }
}
