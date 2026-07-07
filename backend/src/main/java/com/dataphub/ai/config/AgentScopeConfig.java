package com.dataphub.ai.config;

import com.dataphub.ai.tools.MetadataTools;
import com.dataphub.ai.tools.SqlExecuteTools;
import com.dataphub.system.entity.AiModelConfig;
import com.dataphub.system.service.AiModelConfigService;
import com.dataphub.common.AesEncryptor;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.model.GenerateOptions;
import io.agentscope.core.model.Model;
import io.agentscope.core.model.OpenAIChatModel;
import io.agentscope.core.tool.Toolkit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AgentScopeConfig {

    private final AiModelConfigService aiModelConfigService;
    private final MetadataTools metadataTools;
    private final SqlExecuteTools sqlExecuteTools;

    @Value("${datahub.ai.enabled:false}")
    private boolean aiEnabled;

    @Bean
    public Toolkit dataHubToolkit() {
        Toolkit toolkit = new Toolkit();
        toolkit.registerTool(metadataTools);
        toolkit.registerTool(sqlExecuteTools);
        log.info("AgentScope Toolkit 初始化完成，注册工具: list_tables, describe_table, list_datasources, execute_select_sql, explain_sql");
        return toolkit;
    }

    @Bean
    public ReActAgent dataHubAgent(Toolkit dataHubToolkit) {
        if (!aiEnabled) {
            log.warn("AI 功能未启用，创建仅规则模式的占位 Agent");
            return null;
        }

        try {
            List<AiModelConfig> configs = aiModelConfigService.listAvailable();
            AiModelConfig defaultConfig = configs.stream()
                    .filter(c -> c.getIsDefault() != null && c.getIsDefault() == 1)
                    .findFirst()
                    .orElse(configs.isEmpty() ? null : configs.get(0));

            if (defaultConfig == null) {
                log.warn("未找到可用的模型配置，AI Agent 创建失败");
                return null;
            }

            String apiKey = decryptKey(defaultConfig.getApiKey());
            String baseUrl = defaultConfig.getApiUrl();
            String modelName = defaultConfig.getModelName();
            String provider = defaultConfig.getProvider();

            Model chatModel = buildModel(provider, apiKey, baseUrl, modelName,
                    defaultConfig.getTemperature());

            ReActAgent agent = ReActAgent.builder()
                    .name("datahub-assistant")
                    .sysPrompt(buildSystemPrompt())
                    .model(chatModel)
                    .toolkit(dataHubToolkit)
                    .maxIters(10)
                    .build();

            log.info("DataHub AI Agent 创建成功，模型: {} (provider: {})", modelName, provider);
            return agent;

        } catch (Exception e) {
            log.error("AgentScope Agent 初始化失败: {}", e.getMessage(), e);
            return null;
        }
    }

    private Model buildModel(String provider, String apiKey, String baseUrl,
                             String modelName, Double temperature) {
        Double temp = temperature != null ? temperature : 0.7;
        GenerateOptions options = GenerateOptions.builder()
                .temperature(temp)
                .maxTokens(2048)
                .build();

        if ("dashscope".equalsIgnoreCase(provider) || "qwen".equalsIgnoreCase(provider)
                || "tongyi".equalsIgnoreCase(provider)) {
            DashScopeChatModel.Builder builder = DashScopeChatModel.builder()
                    .apiKey(apiKey)
                    .modelName(modelName)
                    .stream(true)
                    .defaultOptions(options);
            if (baseUrl != null && !baseUrl.isBlank()) {
                builder.baseUrl(baseUrl);
            }
            return builder.build();
        }

        OpenAIChatModel.Builder builder = OpenAIChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .stream(true)
                .generateOptions(options);

        if (baseUrl != null && !baseUrl.isBlank()) {
            builder.baseUrl(baseUrl);
        }

        return builder.build();
    }

    private String buildSystemPrompt() {
        return """
                你是一个专业的数据中台 AI 助手，帮助用户查询和分析数据库数据。

                你的能力：
                1. 查询数据源和表结构信息
                2. 根据用户需求生成 SQL 查询
                3. 执行只读 SQL 查询并返回结果
                4. 解释 SQL 语句和执行计划
                5. 提供数据分析建议

                工作流程：
                1. 先了解用户想查询哪个数据源
                2. 需要时调用 list_datasources 查看可用数据源
                3. 需要时调用 list_tables 查看表列表
                4. 需要时调用 describe_table 查看表结构
                5. 生成 SQL 后，可以调用 execute_select_sql 执行查询（仅限 SELECT）
                6. 最后用自然语言总结结果

                重要规则：
                - 只执行 SELECT 等只读语句，绝不执行 INSERT/UPDATE/DELETE/DROP
                - 查询结果限制 100 行，避免数据量过大
                - SQL 要简洁高效，注意使用索引
                - 回答要清晰易懂，用 Markdown 格式
                - 如果不确定，先向用户确认再执行
                """;
    }

    private String decryptKey(String encrypted) {
        if (encrypted == null || encrypted.isBlank()) return null;
        try {
            return AesEncryptor.decrypt(encrypted);
        } catch (Exception e) {
            log.warn("API Key 解密失败，直接使用原值");
            return encrypted;
        }
    }

}
