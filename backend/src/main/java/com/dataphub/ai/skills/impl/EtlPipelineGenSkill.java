package com.dataphub.ai.skills.impl;

import com.dataphub.ai.models.ModelConfig;
import com.dataphub.ai.skills.Skill;
import com.dataphub.ai.skills.SkillInput;
import com.dataphub.ai.skills.SkillOutput;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * ETL 流水线生成 Skill：根据源表和目标表描述，生成 ETL 节点配置 JSON（SOURCE/TRANSFORM/SINK）
 */
@Slf4j
@Component
public class EtlPipelineGenSkill implements Skill<SkillInput> {

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    @Override
    public String name() {
        return "etl-pipeline-gen";
    }

    @Override
    public String description() {
        return "根据需求描述生成 ETL 流水线配置";
    }

    @Override
    public String recommendModelType() {
        return "large";
    }

    @Override
    public SkillOutput execute(SkillInput input, ModelConfig modelConfig) {
        String requirement = input.getContent();
        if (requirement == null || requirement.trim().isEmpty()) {
            return SkillOutput.builder().success(false).content("ETL 需求描述不能为空").build();
        }

        if (dataHubAgent == null) {
            return SkillOutput.builder()
                    .success(false)
                    .content("AI Agent 未初始化，请检查模型配置")
                    .build();
        }

        try {
            StringBuilder prompt = new StringBuilder();
            prompt.append("请根据以下需求生成 ETL 流水线配置：\n\n");
            prompt.append("**需求描述：**\n").append(requirement).append("\n\n");
            prompt.append("生成要求：\n");
            prompt.append("1. 节点类型必须为以下三类：SOURCE（数据抽取）、TRANSFORM（数据转换）、SINK（数据写入）\n");
            prompt.append("2. 每个节点需包含 id、name、type、inputs、outputs、params 字段\n");
            prompt.append("3. SOURCE 节点需指定数据源连接信息、抽取表、抽取策略（全量/增量）\n");
            prompt.append("4. TRANSFORM 节点需描述清洗规则、字段映射、聚合逻辑、过滤条件\n");
            prompt.append("5. SINK 节点需指定目标表、写入模式（append/overwrite/upsert）、分区策略\n");
            prompt.append("6. 输出为合法 JSON，使用 ```json ``` 包裹，包含 nodes 和 edges（依赖关系）\n");
            prompt.append("7. 在 JSON 之外补充节点设计说明和调度建议\n");

            if (input.getContextJson() != null && !input.getContextJson().isBlank()) {
                prompt.append("\n参考上下文：\n").append(input.getContextJson());
            }

            Msg result = dataHubAgent.call(Msg.builder()
                    .role(MsgRole.USER)
                    .textContent(prompt.toString())
                    .build()).block();

            String content = result != null ? result.getTextContent() : "无返回内容";
            int inputTokens = estimateTokens(prompt.toString());
            int outputTokens = estimateTokens(content);

            log.info("EtlPipelineGenSkill 执行成功, tokens: {}+{}", inputTokens, outputTokens);

            return SkillOutput.builder()
                    .content(content)
                    .success(true)
                    .fallback(false)
                    .inputTokens(inputTokens)
                    .outputTokens(outputTokens)
                    .model(modelConfig != null ? modelConfig.getModelName() : "default")
                    .build();

        } catch (Exception e) {
            log.error("EtlPipelineGenSkill 执行失败: {}", e.getMessage(), e);
            return SkillOutput.builder()
                    .success(false)
                    .content("ETL 流水线生成失败: " + e.getMessage())
                    .build();
        }
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }

}
