package com.dataphub.ai.controller;

import com.dataphub.ai.agent.AgentOrchestrator;
import com.dataphub.ai.agent.AgentTask;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Multi-Agent 编排 REST 接口
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/multi-agent")
@RequiredArgsConstructor
public class MultiAgentController {

    private final AgentOrchestrator agentOrchestrator;

    /**
     * 编排执行用户请求
     * 请求体：{ "query": "...", "tenantId": 1 }
     */
    @PostMapping("/orchestrate")
    public R<String> orchestrate(@RequestBody Map<String, Object> body) {
        String query = (String) body.get("query");
        Long tenantId = parseLong(body.get("tenantId"));
        if (query == null || query.isBlank()) {
            return R.fail("参数 query 不能为空");
        }
        String result = agentOrchestrator.orchestrate(query, tenantId);
        return R.ok(result);
    }

    /**
     * 任务分解
     * 请求体：{ "description": "...", "tenantId": 1 }
     */
    @PostMapping("/decompose")
    public R<List<AgentTask>> decompose(@RequestBody Map<String, Object> body) {
        String description = (String) body.get("description");
        Long tenantId = parseLong(body.get("tenantId"));
        if (description == null || description.isBlank()) {
            return R.fail("参数 description 不能为空");
        }
        List<AgentTask> tasks = agentOrchestrator.decomposeTask(description, tenantId);
        return R.ok(tasks);
    }

    /**
     * 列出当前注册的 Agent
     */
    @GetMapping("/agents")
    public R<List<String>> listAgents() {
        return R.ok(agentOrchestrator.listAgents());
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
