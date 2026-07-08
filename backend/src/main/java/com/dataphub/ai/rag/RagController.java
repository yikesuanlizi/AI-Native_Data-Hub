package com.dataphub.ai.rag;

import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RAG 检索控制器
 * <p>
 * Phase 6.2 扩展：增加向量化 Pipeline 触发端点和向量库状态查询端点
 *
 * @author DataHub
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/rag")
@RequiredArgsConstructor
public class RagController {

    /** RagService 由 datahub.ai.enabled=true 时才注入，否则为 null */
    @Autowired(required = false)
    private RagService ragService;

    /** KnowledgeIngestService 向量化 Pipeline */
    @Autowired(required = false)
    private KnowledgeIngestService knowledgeIngestService;

    /**
     * 三层知识库联合检索
     */
    @GetMapping("/retrieve")
    public R<List<RagDocument>> retrieve(
            @RequestParam String query,
            @RequestParam(required = false) Long tenantId,
            @RequestParam(defaultValue = "5") int topK) {
        if (ragService == null) {
            return R.ok(Collections.emptyList());
        }
        return R.ok(ragService.retrieve(query, tenantId, topK));
    }

    /**
     * 按层检索（layer: business/schema/operation）
     */
    @GetMapping("/retrieve/layer")
    public R<List<RagDocument>> retrieveByLayer(
            @RequestParam String query,
            @RequestParam(required = false) Long tenantId,
            @RequestParam String layer,
            @RequestParam(defaultValue = "5") int topK) {
        if (ragService == null) {
            return R.ok(Collections.emptyList());
        }
        return R.ok(ragService.retrieveByLayer(query, tenantId, layer, topK));
    }

    /**
     * 构建上下文（返回拼好的 context 字符串）
     */
    @GetMapping("/context")
    public R<String> context(
            @RequestParam String query,
            @RequestParam(required = false) Long tenantId) {
        if (ragService == null) {
            return R.ok("RAG 服务未启用，请配置 datahub.ai.enabled=true");
        }
        return R.ok(ragService.buildContext(query, tenantId));
    }

    /**
     * 触发全量向量化
     * <p>
     * Phase 6.1 端点：扫描 embeddingStatus=0 的知识条目，向量化后写入向量库。
     * KnowledgeIngestService.ingestAll 为 @Async 方法，实际向量化在 ragExecutor 线程池执行，
     * 这里通过 .join() 等待结果以保持 REST 响应语义。
     */
    @PostMapping("/ingest")
    public R<Map<String, Integer>> ingestAll() {
        if (knowledgeIngestService == null) {
            return R.ok(new HashMap<>());
        }
        return R.ok(knowledgeIngestService.ingestAll().join());
    }

    /**
     * 触发单层向量化
     *
     * @param layer business / schema / operation
     */
    @PostMapping("/ingest/{layer}")
    public R<Integer> ingestByLayer(@PathVariable String layer) {
        if (knowledgeIngestService == null) {
            return R.ok(0);
        }
        String normalized = layer == null ? "" : layer.toUpperCase();
        int count;
        switch (normalized) {
            case "BUSINESS":
                count = knowledgeIngestService.ingestBusiness();
                break;
            case "SCHEMA":
                count = knowledgeIngestService.ingestSchema();
                break;
            case "OPERATION":
                count = knowledgeIngestService.ingestOperation();
                break;
            default:
                return R.fail("不支持的知识层: " + layer);
        }
        return R.ok(count);
    }

    /**
     * 查询向量库状态（向量数量、各层分布、是否真实模型）
     */
    @GetMapping("/vector-stats")
    public R<Map<String, Object>> vectorStats() {
        if (ragService == null) {
            Map<String, Object> empty = new HashMap<>();
            empty.put("available", false);
            empty.put("reason", "RAG 服务未启用");
            return R.ok(empty);
        }
        return R.ok(ragService.vectorStoreStats());
    }

}
