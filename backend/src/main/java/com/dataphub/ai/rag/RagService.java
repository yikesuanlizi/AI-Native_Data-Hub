package com.dataphub.ai.rag;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dataphub.knowledge.entity.KnowledgeBusiness;
import com.dataphub.knowledge.entity.KnowledgeOperation;
import com.dataphub.knowledge.entity.KnowledgeSchema;
import com.dataphub.knowledge.service.KnowledgeBusinessService;
import com.dataphub.knowledge.service.KnowledgeOperationService;
import com.dataphub.knowledge.service.KnowledgeSchemaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * RAG 检索服务
 * <p>
 * 跨三层知识库（业务/Schema/运维）进行检索，并拼装 LLM 上下文。
 * <p>
 * Phase 6.2 升级：优先使用向量语义检索（EmbeddingService + VectorStoreService），
 * 当向量库不可用或为空时自动回退到 keyword 匹配，保证向后兼容。
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "datahub.ai.enabled", havingValue = "true")
public class RagService {

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    @Autowired(required = false)
    private KnowledgeBusinessService knowledgeBusinessService;

    @Autowired(required = false)
    private KnowledgeSchemaService knowledgeSchemaService;

    @Autowired(required = false)
    private KnowledgeOperationService knowledgeOperationService;

    /** 知识层常量 */
    public static final String LAYER_BUSINESS = "BUSINESS";
    public static final String LAYER_SCHEMA = "SCHEMA";
    public static final String LAYER_OPERATION = "OPERATION";

    /** 向量检索分数阈值（低于此分数视为不相关） */
    private static final double VECTOR_SCORE_THRESHOLD = 0.1;

    /**
     * 检索三层知识库，返回合并后的 TopK 文档
     *
     * @param query    查询关键字
     * @param tenantId 租户ID（当前阶段未使用，预留多租户隔离）
     * @param topK     返回条数
     */
    public List<RagDocument> retrieve(String query, Long tenantId, int topK) {
        if (!StringUtils.hasText(query)) {
            return Collections.emptyList();
        }

        // 优先使用向量检索
        if (isVectorSearchAvailable()) {
            List<RagDocument> vectorResults = retrieveByVector(query, null, topK);
            if (!vectorResults.isEmpty()) {
                return vectorResults;
            }
            log.debug("向量检索无结果，回退到 keyword 匹配");
        }

        // 回退到 keyword 匹配
        List<RagDocument> all = new ArrayList<>();
        all.addAll(retrieveBusinessByKeyword(query, topK));
        all.addAll(retrieveSchemaByKeyword(query, topK));
        all.addAll(retrieveOperationByKeyword(query, topK));
        return all.stream()
                .sorted(Comparator.comparing(RagDocument::getScore, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(topK)
                .collect(Collectors.toList());
    }

    /**
     * 按层检索
     *
     * @param layer BUSINESS / SCHEMA / OPERATION
     */
    public List<RagDocument> retrieveByLayer(String query, Long tenantId, String layer, int topK) {
        if (!StringUtils.hasText(query)) {
            return Collections.emptyList();
        }
        if (layer == null) {
            return Collections.emptyList();
        }
        String normalizedLayer = layer.toUpperCase();

        // 优先向量检索
        if (isVectorSearchAvailable()) {
            List<RagDocument> vectorResults = retrieveByVector(query, normalizedLayer, topK);
            if (!vectorResults.isEmpty()) {
                return vectorResults;
            }
            log.debug("向量检索[{}]无结果，回退到 keyword 匹配", normalizedLayer);
        }

        // 回退到 keyword
        switch (normalizedLayer) {
            case LAYER_BUSINESS:
                return retrieveBusinessByKeyword(query, topK);
            case LAYER_SCHEMA:
                return retrieveSchemaByKeyword(query, topK);
            case LAYER_OPERATION:
                return retrieveOperationByKeyword(query, topK);
            default:
                log.warn("不支持的知识层: {}", layer);
                return Collections.emptyList();
        }
    }

    /**
     * 检索 + 拼装 context 字符串，供 LLM prompt 使用
     */
    public String buildContext(String query, Long tenantId) {
        List<RagDocument> docs = retrieve(query, tenantId, 5);
        if (docs.isEmpty()) {
            return "未检索到相关知识";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("以下是从知识库检索到的相关内容，请参考：\n\n");
        for (int i = 0; i < docs.size(); i++) {
            RagDocument doc = docs.get(i);
            sb.append("[").append(i + 1).append("] ")
                    .append("【").append(doc.getLayer()).append("】")
                    .append(doc.getTitle()).append("\n");
            sb.append(doc.getContent()).append("\n\n");
        }
        return sb.toString();
    }

    /**
     * 向量库状态（供监控/调试）
     */
    public Map<String, Object> vectorStoreStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("embeddingRealModel", embeddingService != null && embeddingService.isRealModel());
        stats.put("vectorStoreAvailable", vectorStoreService != null && vectorStoreService.isAvailable());
        stats.put("totalVectors", vectorStoreService == null ? 0 : vectorStoreService.size());
        stats.put("businessVectors", vectorStoreService == null ? 0 : vectorStoreService.sizeByLayer(LAYER_BUSINESS));
        stats.put("schemaVectors", vectorStoreService == null ? 0 : vectorStoreService.sizeByLayer(LAYER_SCHEMA));
        stats.put("operationVectors", vectorStoreService == null ? 0 : vectorStoreService.sizeByLayer(LAYER_OPERATION));
        return stats;
    }

    // ============ 向量检索 ============

    /**
     * 向量语义检索
     *
     * @param query 查询文本
     * @param layer 限定层（null 表示跨层）
     * @param topK  返回条数
     */
    private List<RagDocument> retrieveByVector(String query, String layer, int topK) {
        try {
            float[] queryVector = embeddingService.embed(query);
            List<VectorStoreService.VectorSearchResult> results =
                    vectorStoreService.search(queryVector, layer, topK);
            return results.stream()
                    .filter(r -> r.getScore() >= VECTOR_SCORE_THRESHOLD)
                    .map(this::toRagDocument)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("向量检索失败，将回退到 keyword 匹配: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private boolean isVectorSearchAvailable() {
        if (embeddingService == null || vectorStoreService == null) {
            return false;
        }
        if (!vectorStoreService.isAvailable()) {
            return false;
        }
        return vectorStoreService.size() > 0;
    }

    /**
     * 将向量检索结果转换为 RagDocument
     * metadata 中包含 layer/title/content/entityId 等字段，由 KnowledgeIngestService 写入
     */
    private RagDocument toRagDocument(VectorStoreService.VectorSearchResult result) {
        Map<String, Object> meta = result.getMetadata() == null
                ? Collections.emptyMap() : result.getMetadata();
        String layer = result.getLayer() != null ? result.getLayer()
                : getAsString(meta, "layer");
        String title = getAsString(meta, "title");
        String content = getAsString(meta, "content");
        // Schema 层标题特殊处理
        if (LAYER_SCHEMA.equals(layer) && !StringUtils.hasText(title)) {
            title = getAsString(meta, "tableName");
            String comment = getAsString(meta, "tableComment");
            if (StringUtils.hasText(comment)) {
                title = title + "(" + comment + ")";
            }
        }
        // 如果 content 为空，尝试拼接其他字段
        if (!StringUtils.hasText(content)) {
            content = buildContentFromMetadata(layer, meta);
        }
        return RagDocument.builder()
                .id(getAsLong(meta, "entityId"))
                .layer(layer)
                .title(title)
                .content(content)
                .score(result.getScore())
                .metadata(meta)
                .build();
    }

    private String buildContentFromMetadata(String layer, Map<String, Object> meta) {
        if (meta == null || meta.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        if (LAYER_SCHEMA.equals(layer)) {
            appendIfPresent(sb, meta, "tableName", "表");
            appendIfPresent(sb, meta, "tableComment", "注释");
            appendIfPresent(sb, meta, "businessDesc", "业务描述");
            appendIfPresent(sb, meta, "usageNotes", "使用说明");
            appendIfPresent(sb, meta, "columnInfo", "字段");
        } else if (LAYER_OPERATION.equals(layer)) {
            appendIfPresent(sb, meta, "content", "问题描述");
            appendIfPresent(sb, meta, "solution", "解决方案");
        }
        return sb.toString().trim();
    }

    private void appendIfPresent(StringBuilder sb, Map<String, Object> meta, String key, String label) {
        Object val = meta.get(key);
        if (val != null && StringUtils.hasText(val.toString())) {
            sb.append(label).append(": ").append(val).append("\n");
        }
    }

    private String getAsString(Map<String, Object> meta, String key) {
        Object val = meta.get(key);
        return val == null ? null : val.toString();
    }

    private Long getAsLong(Map<String, Object> meta, String key) {
        Object val = meta.get(key);
        if (val == null) return null;
        if (val instanceof Long) return (Long) val;
        if (val instanceof Number) return ((Number) val).longValue();
        try {
            return Long.parseLong(val.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ============ Keyword 回退检索 ============

    /**
     * 业务知识层 keyword 检索（标题/内容 like）
     */
    private List<RagDocument> retrieveBusinessByKeyword(String query, int topK) {
        if (knowledgeBusinessService == null) {
            return Collections.emptyList();
        }
        List<KnowledgeBusiness> list = knowledgeBusinessService.search(query);
        return list.stream()
                .map(e -> RagDocument.builder()
                        .id(e.getId())
                        .layer(LAYER_BUSINESS)
                        .title(e.getTitle())
                        .content(e.getContent())
                        .score(scoreDocument(e.getTitle(), e.getContent(), query))
                        .metadata(buildBusinessMetadata(e))
                        .build())
                .sorted(Comparator.comparing(RagDocument::getScore, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(topK)
                .collect(Collectors.toList());
    }

    /**
     * Schema 知识层 keyword 检索
     */
    private List<RagDocument> retrieveSchemaByKeyword(String query, int topK) {
        if (knowledgeSchemaService == null) {
            return Collections.emptyList();
        }
        List<KnowledgeSchema> list = knowledgeSchemaService.list(
                new LambdaQueryWrapper<KnowledgeSchema>()
                        .and(w -> w.like(KnowledgeSchema::getTableName, query)
                                .or().like(KnowledgeSchema::getTableComment, query)
                                .or().like(KnowledgeSchema::getBusinessDesc, query))
                        .orderByDesc(KnowledgeSchema::getCreateTime));
        return list.stream()
                .map(e -> RagDocument.builder()
                        .id(e.getId())
                        .layer(LAYER_SCHEMA)
                        .title(e.getTableName() + (StringUtils.hasText(e.getTableComment()) ? "(" + e.getTableComment() + ")" : ""))
                        .content(buildSchemaContent(e))
                        .score(scoreDocument(e.getTableName(), e.getBusinessDesc(), query))
                        .metadata(buildSchemaMetadata(e))
                        .build())
                .sorted(Comparator.comparing(RagDocument::getScore, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(topK)
                .collect(Collectors.toList());
    }

    /**
     * 运维知识层 keyword 检索
     */
    private List<RagDocument> retrieveOperationByKeyword(String query, int topK) {
        if (knowledgeOperationService == null) {
            return Collections.emptyList();
        }
        List<KnowledgeOperation> list = knowledgeOperationService.list(
                new LambdaQueryWrapper<KnowledgeOperation>()
                        .eq(KnowledgeOperation::getStatus, 1)
                        .and(w -> w.like(KnowledgeOperation::getTitle, query)
                                .or().like(KnowledgeOperation::getContent, query)
                                .or().like(KnowledgeOperation::getSolution, query))
                        .orderByDesc(KnowledgeOperation::getCreateTime));
        return list.stream()
                .map(e -> RagDocument.builder()
                        .id(e.getId())
                        .layer(LAYER_OPERATION)
                        .title(e.getTitle())
                        .content(buildOperationContent(e))
                        .score(scoreDocument(e.getTitle(), e.getContent(), query))
                        .metadata(buildOperationMetadata(e))
                        .build())
                .sorted(Comparator.comparing(RagDocument::getScore, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(topK)
                .collect(Collectors.toList());
    }

    /**
     * 简单相关度打分：标题命中得 1.0，内容命中得 0.6
     */
    private Double scoreDocument(String title, String content, String query) {
        double score = 0.0;
        if (StringUtils.hasText(title) && title.contains(query)) {
            score += 1.0;
        }
        if (StringUtils.hasText(content) && content.contains(query)) {
            score += 0.6;
        }
        return score;
    }

    private Map<String, Object> buildBusinessMetadata(KnowledgeBusiness e) {
        Map<String, Object> meta = new HashMap<>();
        meta.put("entityId", e.getId());
        meta.put("category", e.getCategory());
        meta.put("tags", e.getTags());
        meta.put("source", e.getSource());
        meta.put("author", e.getAuthor());
        return meta;
    }

    private Map<String, Object> buildSchemaMetadata(KnowledgeSchema e) {
        Map<String, Object> meta = new HashMap<>();
        meta.put("entityId", e.getId());
        meta.put("datasourceId", e.getDatasourceId());
        meta.put("databaseName", e.getDatabaseName());
        meta.put("schemaName", e.getSchemaName());
        meta.put("tableName", e.getTableName());
        meta.put("tableComment", e.getTableComment());
        meta.put("businessDesc", e.getBusinessDesc());
        meta.put("usageNotes", e.getUsageNotes());
        meta.put("columnInfo", e.getColumnInfo());
        return meta;
    }

    private Map<String, Object> buildOperationMetadata(KnowledgeOperation e) {
        Map<String, Object> meta = new HashMap<>();
        meta.put("entityId", e.getId());
        meta.put("issueType", e.getIssueType());
        meta.put("relatedModule", e.getRelatedModule());
        meta.put("severity", e.getSeverity());
        return meta;
    }

    private String buildSchemaContent(KnowledgeSchema e) {
        StringBuilder sb = new StringBuilder();
        sb.append("表: ").append(e.getTableName());
        if (StringUtils.hasText(e.getTableComment())) {
            sb.append("（").append(e.getTableComment()).append("）");
        }
        sb.append("\n");
        if (StringUtils.hasText(e.getBusinessDesc())) {
            sb.append("业务描述: ").append(e.getBusinessDesc()).append("\n");
        }
        if (StringUtils.hasText(e.getUsageNotes())) {
            sb.append("使用说明: ").append(e.getUsageNotes()).append("\n");
        }
        if (StringUtils.hasText(e.getColumnInfo())) {
            sb.append("字段信息: ").append(e.getColumnInfo());
        }
        return sb.toString();
    }

    private String buildOperationContent(KnowledgeOperation e) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.hasText(e.getContent())) {
            sb.append("问题描述: ").append(e.getContent()).append("\n");
        }
        if (StringUtils.hasText(e.getSolution())) {
            sb.append("解决方案: ").append(e.getSolution());
        }
        return sb.toString();
    }

}
