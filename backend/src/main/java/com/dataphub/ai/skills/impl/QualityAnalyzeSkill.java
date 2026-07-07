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
 * 数据质量分析 Skill：根据数据样本和质量规则执行结果，分析质量问题类型（缺失/重复/异常）、影响范围、治理建议
 */
@Slf4j
@Component
public class QualityAnalyzeSkill implements Skill<SkillInput> {

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    @Override
    public String name() {
        return "quality-analyze";
    }

    @Override
    public String description() {
        return "数据质量分析，识别质量问题并给出治理建议";
    }

    @Override
    public String recommendModelType() {
        return "large";
    }

    @Override
    public SkillOutput execute(SkillInput input, ModelConfig modelConfig) {
        String content = input.getContent();
        if (content == null || content.trim().isEmpty()) {
            return SkillOutput.builder().success(false).content("质量分析输入不能为空").build();
        }

        if (dataHubAgent == null) {
            return SkillOutput.builder()
                    .success(false)
                    .content("AI Agent 未初始化，请检查模型配置")
                    .build();
        }

        try {
            StringBuilder prompt = new StringBuilder();
            prompt.append("请根据以下数据样本和质量规则执行结果进行数据质量分析：\n\n");
            prompt.append(content).append("\n\n");
            prompt.append("分析要求：\n");
            prompt.append("1. 质量问题类型识别（缺失值、重复数据、异常值、格式错误、范围越界、引用完整性）\n");
            prompt.append("2. 每类问题统计：受影响字段、问题记录数、占比、严重程度（高/中/低）\n");
            prompt.append("3. 影响范围评估（下游报表、模型训练、业务决策受影响程度）\n");
            prompt.append("4. 根因推测（采集源头、ETL 逻辑、业务流程、系统迁移等）\n");
            prompt.append("5. 治理建议（短期修复、长期机制、质量规则补全、监控告警阈值）\n");
            prompt.append("6. 优先级排序（按影响范围和修复成本给出处理顺序）\n");

            if (input.getContextJson() != null && !input.getContextJson().isBlank()) {
                prompt.append("\n参考上下文：\n").append(input.getContextJson());
            }

            Msg result = dataHubAgent.call(Msg.builder()
                    .role(MsgRole.USER)
                    .textContent(prompt.toString())
                    .build()).block();

            String resultContent = result != null ? result.getTextContent() : "无返回内容";
            int inputTokens = estimateTokens(prompt.toString());
            int outputTokens = estimateTokens(resultContent);

            log.info("QualityAnalyzeSkill 执行成功, tokens: {}+{}", inputTokens, outputTokens);

            return SkillOutput.builder()
                    .content(resultContent)
                    .success(true)
                    .fallback(false)
                    .inputTokens(inputTokens)
                    .outputTokens(outputTokens)
                    .model(modelConfig != null ? modelConfig.getModelName() : "default")
                    .build();

        } catch (Exception e) {
            log.error("QualityAnalyzeSkill 执行失败: {}", e.getMessage(), e);
            return SkillOutput.builder()
                    .success(false)
                    .content("数据质量分析失败: " + e.getMessage())
                    .build();
        }
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }

}
