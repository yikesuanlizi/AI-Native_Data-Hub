package com.dataphub.ai.controller;

import com.dataphub.ai.agent.KnowledgeAgentService;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 知识库问答 Agent 控制器
 * <p>
 * Phase 6.4 实现：暴露 KnowledgeAgent 的 RAG 增强问答能力
 *
 * @author DataHub
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/knowledge")
@RequiredArgsConstructor
public class KnowledgeAgentController {

    @Autowired(required = false)
    private KnowledgeAgentService knowledgeAgentService;

    /**
     * 知识库问答
     * <p>
     * 请求体：{ "question": "...", "tenantId": 1 }
     * 返回：{ answer, sources, mode, retrievedCount, vectorStats }
     */
    @PostMapping("/ask")
    public R<Map<String, Object>> ask(@RequestBody Map<String, Object> body) {
        if (knowledgeAgentService == null) {
            return R.fail("KnowledgeAgent 未启用，请配置 datahub.ai.enabled=true");
        }
        String question = (String) body.get("question");
        Long tenantId = parseLong(body.get("tenantId"));
        if (question == null || question.isBlank()) {
            return R.fail("参数 question 不能为空");
        }
        return R.ok(knowledgeAgentService.ask(question, tenantId));
    }

    /**
     * 仅检索知识（不调用 LLM）
     */
    @GetMapping("/retrieve")
    public R<Map<String, Object>> retrieve(
            @RequestParam String query,
            @RequestParam(required = false) Long tenantId,
            @RequestParam(defaultValue = "5") int topK) {
        if (knowledgeAgentService == null) {
            return R.fail("KnowledgeAgent 未启用");
        }
        return R.ok(knowledgeAgentService.retrieve(query, tenantId, topK));
    }

    /**
     * KnowledgeAgent 状态
     */
    @GetMapping("/status")
    public R<Map<String, Object>> status() {
        if (knowledgeAgentService == null) {
            return R.ok(Map.of("agentEnabled", false, "ragEnabled", false));
        }
        return R.ok(knowledgeAgentService.status());
    }

    private Long parseLong(Object val) {
        if (val == null) return null;
        if (val instanceof Number n) return n.longValue();
        try {
            return Long.parseLong(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

}
