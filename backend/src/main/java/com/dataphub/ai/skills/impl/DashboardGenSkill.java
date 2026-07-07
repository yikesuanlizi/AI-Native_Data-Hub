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
 * BI 仪表盘生成 Skill：根据数据集字段信息，推荐合适的图表类型和配置（LINE/BAR/PIE），输出配置 JSON
 */
@Slf4j
@Component
public class DashboardGenSkill implements Skill<SkillInput> {

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    @Override
    public String name() {
        return "dashboard-gen";
    }

    @Override
    public String description() {
        return "根据数据特征生成 BI 仪表盘配置";
    }

    @Override
    public String recommendModelType() {
        return "large";
    }

    @Override
    public SkillOutput execute(SkillInput input, ModelConfig modelConfig) {
        String datasetInfo = input.getContent();
        if (datasetInfo == null || datasetInfo.trim().isEmpty()) {
            return SkillOutput.builder().success(false).content("数据集信息不能为空").build();
        }

        if (dataHubAgent == null) {
            return SkillOutput.builder()
                    .success(false)
                    .content("AI Agent 未初始化，请检查模型配置")
                    .build();
        }

        try {
            StringBuilder prompt = new StringBuilder();
            prompt.append("请根据以下数据集字段信息生成 BI 仪表盘配置：\n\n");
            prompt.append("**数据集信息：**\n").append(datasetInfo).append("\n\n");
            prompt.append("生成要求：\n");
            prompt.append("1. 根据字段数据类型（时间/维度/度量）推荐合适的图表类型：LINE（趋势）、BAR（对比）、PIE（占比）\n");
            prompt.append("2. 每个图表配置包含 id、title、type、dataSource、xAxis、yAxis、series、filters 字段\n");
            prompt.append("3. 时间字段优先作为 X 轴，类别字段作为维度，数值字段作为度量\n");
            prompt.append("4. 给出 3-5 个图表组成完整仪表盘，覆盖趋势、对比、分布、TopN 等视角\n");
            prompt.append("5. 输出为合法 JSON，使用 ```json ``` 包裹，外层为 dashboard 对象包含 charts 数组\n");
            prompt.append("6. 在 JSON 之外补充图表设计思路和分析视角说明\n");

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

            log.info("DashboardGenSkill 执行成功, tokens: {}+{}", inputTokens, outputTokens);

            return SkillOutput.builder()
                    .content(content)
                    .success(true)
                    .fallback(false)
                    .inputTokens(inputTokens)
                    .outputTokens(outputTokens)
                    .model(modelConfig != null ? modelConfig.getModelName() : "default")
                    .build();

        } catch (Exception e) {
            log.error("DashboardGenSkill 执行失败: {}", e.getMessage(), e);
            return SkillOutput.builder()
                    .success(false)
                    .content("仪表盘配置生成失败: " + e.getMessage())
                    .build();
        }
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }

}
