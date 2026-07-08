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
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 知识库向量化 Pipeline
 * <p>
 * Phase 6.1 核心服务：将三层知识库（业务/Schema/运维）的内容向量化并写入向量存储。
 * <p>
 * 工作流程：
 * <ol>
 *   <li>查询 embeddingStatus=0 的知识条目</li>
 *   <li>拼接向量化文本（标题 + 内容 + 元信息）</li>
 *   <li>调用 EmbeddingService 生成向量</li>
 *   <li>写入 VectorStoreService</li>
 *   <li>回写 embeddingStatus=1</li>
 * </ol>
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "datahub.ai.enabled", havingValue = "true")
public class KnowledgeIngestService {

    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStoreService;

    @Autowired(required = false)
    private KnowledgeBusinessService knowledgeBusinessService;

    @Autowired(required = false)
    private KnowledgeSchemaService knowledgeSchemaService;

    @Autowired(required = false)
    private KnowledgeOperationService knowledgeOperationService;

    /** 知识层常量（与 RagService 保持一致） */
    public static final String LAYER_BUSINESS = "BUSINESS";
    public static final String LAYER_SCHEMA = "SCHEMA";
    public static final String LAYER_OPERATION = "OPERATION";

    /** 单批向量化最大条数（避免内存溢出） */
    private static final int BATCH_SIZE = 100;

    /**
     * 全量向量化三层知识库（异步执行，走 ragExecutor 线程池）
     * <p>
     * 注意：内部 ingestBusiness/ingestSchema/ingestOperation 通过 this 调用，
     * 不会触发 @Async 代理，因此它们作为当前异步任务的一部分同步执行，
     * 整个 ingestAll 作为一个整体在 ragExecutor 线程上运行。
     *
     * @return 各层处理条数统计，通过 CompletableFuture 异步返回
     */
    @Async("ragExecutor")
    public CompletableFuture<Map<String, Integer>> ingestAll() {
        log.info("开始全量向量化知识库");
        Map<String, Integer> stats = new HashMap<>();
        stats.put(LAYER_BUSINESS, ingestBusiness());
        stats.put(LAYER_SCHEMA, ingestSchema());
        stats.put(LAYER_OPERATION, ingestOperation());
        log.info("全量向量化完成: {}", stats);
        return CompletableFuture.completedFuture(stats);
    }

    /**
     * 向量化业务知识层
     *
     * @return 处理条数
     */
    public int ingestBusiness() {
        if (knowledgeBusinessService == null) {
            log.debug("业务知识服务未注入，跳过");
            return 0;
        }
        int total = 0;
        int skipCount = 0;
        while (true) {
            LambdaQueryWrapper<KnowledgeBusiness> wrapper = new LambdaQueryWrapper<KnowledgeBusiness>()
                    .eq(KnowledgeBusiness::getEmbeddingStatus, 0)
                    .last("LIMIT " + BATCH_SIZE);
            List<KnowledgeBusiness> batch = knowledgeBusinessService.list(wrapper);
            if (batch == null || batch.isEmpty()) {
                break;
            }
            List<VectorStoreService.VectorEntry> entries = new ArrayList<>(batch.size());
            for (KnowledgeBusiness entity : batch) {
                String docId = buildDocId(LAYER_BUSINESS, entity.getId());
                String text = buildBusinessText(entity);
                if (!StringUtils.hasText(text)) {
                    markEmbeddingStatus(entity, LAYER_BUSINESS);
                    skipCount++;
                    continue;
                }
                float[] vector = embeddingService.embed(text);
                Map<String, Object> metadata = buildBusinessMetadata(entity);
                entries.add(new VectorStoreService.VectorEntry(docId, LAYER_BUSINESS, vector, metadata));
            }
            vectorStoreService.storeBatch(entries);

            // 回写 embeddingStatus
            for (KnowledgeBusiness entity : batch) {
                markEmbeddingStatus(entity, LAYER_BUSINESS);
            }
            total += batch.size();
            if (batch.size() < BATCH_SIZE) {
                break;
            }
        }
        log.info("业务知识层向量化完成: {} 条（跳过空文本 {} 条）", total, skipCount);
        return total;
    }

    /**
     * 向量化 Schema 知识层
     *
     * @return 处理条数
     */
    public int ingestSchema() {
        if (knowledgeSchemaService == null) {
            log.debug("Schema 知识服务未注入，跳过");
            return 0;
        }
        int total = 0;
        int skipCount = 0;
        while (true) {
            LambdaQueryWrapper<KnowledgeSchema> wrapper = new LambdaQueryWrapper<KnowledgeSchema>()
                    .eq(KnowledgeSchema::getEmbeddingStatus, 0)
                    .last("LIMIT " + BATCH_SIZE);
            List<KnowledgeSchema> batch = knowledgeSchemaService.list(wrapper);
            if (batch == null || batch.isEmpty()) {
                break;
            }
            List<VectorStoreService.VectorEntry> entries = new ArrayList<>(batch.size());
            for (KnowledgeSchema entity : batch) {
                String docId = buildDocId(LAYER_SCHEMA, entity.getId());
                String text = buildSchemaText(entity);
                if (!StringUtils.hasText(text)) {
                    markEmbeddingStatus(entity, LAYER_SCHEMA);
                    skipCount++;
                    continue;
                }
                float[] vector = embeddingService.embed(text);
                Map<String, Object> metadata = buildSchemaMetadata(entity);
                entries.add(new VectorStoreService.VectorEntry(docId, LAYER_SCHEMA, vector, metadata));
            }
            vectorStoreService.storeBatch(entries);

            for (KnowledgeSchema entity : batch) {
                markEmbeddingStatus(entity, LAYER_SCHEMA);
            }
            total += batch.size();
            if (batch.size() < BATCH_SIZE) {
                break;
            }
        }
        log.info("Schema 知识层向量化完成: {} 条（跳过空文本 {} 条）", total, skipCount);
        return total;
    }

    /**
     * 向量化运维知识层
     *
     * @return 处理条数
     */
    public int ingestOperation() {
        if (knowledgeOperationService == null) {
            log.debug("运维知识服务未注入，跳过");
            return 0;
        }
        int total = 0;
        int skipCount = 0;
        while (true) {
            LambdaQueryWrapper<KnowledgeOperation> wrapper = new LambdaQueryWrapper<KnowledgeOperation>()
                    .eq(KnowledgeOperation::getEmbeddingStatus, 0)
                    .eq(KnowledgeOperation::getStatus, 1)
                    .last("LIMIT " + BATCH_SIZE);
            List<KnowledgeOperation> batch = knowledgeOperationService.list(wrapper);
            if (batch == null || batch.isEmpty()) {
                break;
            }
            List<VectorStoreService.VectorEntry> entries = new ArrayList<>(batch.size());
            for (KnowledgeOperation entity : batch) {
                String docId = buildDocId(LAYER_OPERATION, entity.getId());
                String text = buildOperationText(entity);
                if (!StringUtils.hasText(text)) {
                    markEmbeddingStatus(entity, LAYER_OPERATION);
                    skipCount++;
                    continue;
                }
                float[] vector = embeddingService.embed(text);
                Map<String, Object> metadata = buildOperationMetadata(entity);
                entries.add(new VectorStoreService.VectorEntry(docId, LAYER_OPERATION, vector, metadata));
            }
            vectorStoreService.storeBatch(entries);

            for (KnowledgeOperation entity : batch) {
                markEmbeddingStatus(entity, LAYER_OPERATION);
            }
            total += batch.size();
            if (batch.size() < BATCH_SIZE) {
                break;
            }
        }
        log.info("运维知识层向量化完成: {} 条（跳过空文本 {} 条）", total, skipCount);
        return total;
    }

    /**
     * 重新向量化指定层的指定条目（用于知识更新后重建索引）
     */
    public void reingest(String layer, Long entityId, String text, Map<String, Object> metadata) {
        if (!StringUtils.hasText(layer) || entityId == null) {
            return;
        }
        String docId = buildDocId(layer, entityId);
        // 先删除旧向量
        vectorStoreService.delete(docId);
        // 写入新向量
        if (StringUtils.hasText(text)) {
            float[] vector = embeddingService.embed(text);
            vectorStoreService.store(docId, layer, vector, metadata);
        }
    }

    /**
     * 删除指定层的指定条目向量
     */
    public void remove(String layer, Long entityId) {
        if (layer == null || entityId == null) return;
        vectorStoreService.delete(buildDocId(layer, entityId));
    }

    // ============ 私有方法 ============

    private String buildDocId(String layer, Long id) {
        return layer + "_" + id;
    }

    private String buildBusinessText(KnowledgeBusiness e) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.hasText(e.getTitle())) {
            sb.append(e.getTitle()).append(" ");
        }
        if (StringUtils.hasText(e.getCategory())) {
            sb.append("分类:").append(e.getCategory()).append(" ");
        }
        if (StringUtils.hasText(e.getTags())) {
            sb.append("标签:").append(e.getTags()).append(" ");
        }
        if (StringUtils.hasText(e.getContent())) {
            sb.append(e.getContent());
        }
        return sb.toString().trim();
    }

    private String buildSchemaText(KnowledgeSchema e) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.hasText(e.getTableName())) {
            sb.append("表:").append(e.getTableName()).append(" ");
        }
        if (StringUtils.hasText(e.getTableComment())) {
            sb.append(e.getTableComment()).append(" ");
        }
        if (StringUtils.hasText(e.getBusinessDesc())) {
            sb.append("业务描述:").append(e.getBusinessDesc()).append(" ");
        }
        if (StringUtils.hasText(e.getUsageNotes())) {
            sb.append("使用说明:").append(e.getUsageNotes()).append(" ");
        }
        if (StringUtils.hasText(e.getColumnInfo())) {
            sb.append("字段:").append(e.getColumnInfo());
        }
        return sb.toString().trim();
    }

    private String buildOperationText(KnowledgeOperation e) {
        StringBuilder sb = new StringBuilder();
        if (StringUtils.hasText(e.getTitle())) {
            sb.append(e.getTitle()).append(" ");
        }
        if (StringUtils.hasText(e.getIssueType())) {
            sb.append("问题类型:").append(e.getIssueType()).append(" ");
        }
        if (StringUtils.hasText(e.getContent())) {
            sb.append("问题描述:").append(e.getContent()).append(" ");
        }
        if (StringUtils.hasText(e.getSolution())) {
            sb.append("解决方案:").append(e.getSolution());
        }
        return sb.toString().trim();
    }

    private Map<String, Object> buildBusinessMetadata(KnowledgeBusiness e) {
        Map<String, Object> meta = new HashMap<>();
        meta.put("entityId", e.getId());
        meta.put("title", e.getTitle());
        meta.put("content", e.getContent());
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
        meta.put("title", e.getTitle());
        meta.put("content", e.getContent());
        meta.put("solution", e.getSolution());
        meta.put("issueType", e.getIssueType());
        meta.put("relatedModule", e.getRelatedModule());
        meta.put("severity", e.getSeverity());
        return meta;
    }

    /**
     * 回写 embeddingStatus=1
     * 直接用 service.updateById，遵循"只在 service 层调用 basemapper 预封装方法"的规范
     */
    private void markEmbeddingStatus(KnowledgeBusiness entity, String layer) {
        entity.setEmbeddingStatus(1);
        knowledgeBusinessService.updateById(entity);
    }

    private void markEmbeddingStatus(KnowledgeSchema entity, String layer) {
        entity.setEmbeddingStatus(1);
        knowledgeSchemaService.updateById(entity);
    }

    private void markEmbeddingStatus(KnowledgeOperation entity, String layer) {
        entity.setEmbeddingStatus(1);
        knowledgeOperationService.updateById(entity);
    }

}
