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
 * 日志诊断 Skill：分析错误日志，定位问题模块、根因、给出修复建议和影响范围
 */
@Slf4j
@Component
public class LogDiagnoseSkill implements Skill<SkillInput> {

    @Autowired(required = false)
    private ReActAgent dataHubAgent;

    @Override
    public String name() {
        return "log-diagnose";
    }

    @Override
    public String description() {
        return "根据错误日志诊断问题根因";
    }

    @Override
    public String recommendModelType() {
        return "large";
    }

    @Override
    public SkillOutput execute(SkillInput input, ModelConfig modelConfig) {
        String logContent = input.getContent();
        if (logContent == null || logContent.trim().isEmpty()) {
            return SkillOutput.builder().success(false).content("错误日志不能为空").build();
        }

        if (dataHubAgent == null) {
            return SkillOutput.builder()
                    .success(false)
                    .content("AI Agent 未初始化，请检查模型配置")
                    .build();
        }

        try {
            StringBuilder prompt = new StringBuilder();
            prompt.append("请分析以下错误日志，诊断问题根因：\n\n");
            prompt.append("```\n").append(logContent).append("\n```\n\n");
            prompt.append("诊断要求：\n");
            prompt.append("1. 问题模块定位（根据异常类、堆栈、日志前缀识别所属模块）\n");
            prompt.append("2. 异常类型分类（空指针/连接超时/权限不足/资源耗尽/数据异常/第三方依赖等）\n");
            prompt.append("3. 根因分析（从堆栈顶层到底层逐层分析，指出真正触发点）\n");
            prompt.append("4. 修复建议（给出具体代码或配置层面的修复方案）\n");
            prompt.append("5. 影响范围评估（受影响功能、用户、数据，是否阻塞主流程）\n");
            prompt.append("6. 预防措施（监控告警、容错机制、回归测试建议）\n");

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

            log.info("LogDiagnoseSkill 执行成功, tokens: {}+{}", inputTokens, outputTokens);

            return SkillOutput.builder()
                    .content(content)
                    .success(true)
                    .fallback(false)
                    .inputTokens(inputTokens)
                    .outputTokens(outputTokens)
                    .model(modelConfig != null ? modelConfig.getModelName() : "default")
                    .build();

        } catch (Exception e) {
            log.error("LogDiagnoseSkill 执行失败: {}", e.getMessage(), e);
            return SkillOutput.builder()
                    .success(false)
                    .content("日志诊断失败: " + e.getMessage())
                    .build();
        }
    }

    private int estimateTokens(String text) {
        if (text == null) return 0;
        return text.length() / 4;
    }

}
