package com.dataphub.ai.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 向量存储服务 - 内存实现
 * <p>
 * Phase 6.2 默认实现：使用 ConcurrentHashMap 维护向量索引，余弦相似度检索。
 * <p>
 * 适用场景：
 * <ul>
 *   <li>开发测试环境</li>
 *   <li>小规模知识库（&lt;10 万条）</li>
 *   <li>不需要持久化的场景</li>
 * </ul>
 * <p>
 * 生产环境应替换为 Milvus / Qdrant / pgvector 实现，并通过 @Primary 或 ConditionalOnProperty 覆盖此 Bean。
 *
 * @author DataHub
 */
@Slf4j
@Service
@ConditionalOnMissingBean(VectorStoreService.class)
public class VectorStoreServiceImpl implements VectorStoreService {

    /** 向量索引：docId -> 向量条目 */
    private final Map<String, VectorEntry> store = new ConcurrentHashMap<>();

    /** 按层索引：layer -> docId 集合（加速按层检索） */
    private final Map<String, List<String>> layerIndex = new ConcurrentHashMap<>();

    @Override
    public void store(String docId, String layer, float[] vector, Map<String, Object> metadata) {
        if (docId == null || docId.isEmpty() || vector == null) {
            return;
        }
        VectorEntry entry = new VectorEntry(docId, layer, vector, metadata);
        store.put(docId, entry);
        if (layer != null) {
            layerIndex.computeIfAbsent(layer, k -> new ArrayList<>()).add(docId);
        }
    }

    @Override
    public void storeBatch(List<VectorEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return;
        }
        for (VectorEntry entry : entries) {
            if (entry == null || entry.getDocId() == null) continue;
            store(entry.getDocId(), entry.getLayer(), entry.getVector(), entry.getMetadata());
        }
        log.debug("批量存储向量完成，条数: {}", entries.size());
    }

    @Override
    public List<VectorSearchResult> search(float[] queryVector, String layer, int topK) {
        if (queryVector == null || queryVector.length == 0 || topK <= 0) {
            return new ArrayList<>();
        }

        // 确定候选集
        List<VectorEntry> candidates;
        if (layer == null || layer.isEmpty()) {
            candidates = new ArrayList<>(store.values());
        } else {
            List<String> docIds = layerIndex.getOrDefault(layer, new ArrayList<>());
            candidates = new ArrayList<>(docIds.size());
            for (String docId : docIds) {
                VectorEntry entry = store.get(docId);
                if (entry != null) {
                    candidates.add(entry);
                }
            }
        }

        // 计算余弦相似度并排序
        return candidates.stream()
                .map(entry -> new VectorSearchResult(
                        entry.getDocId(),
                        entry.getLayer(),
                        cosineSimilarity(queryVector, entry.getVector()),
                        entry.getMetadata()))
                .sorted(Comparator.comparingDouble(VectorSearchResult::getScore).reversed())
                .limit(topK)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(String docId) {
        if (docId == null) return;
        VectorEntry removed = store.remove(docId);
        if (removed != null && removed.getLayer() != null) {
            layerIndex.getOrDefault(removed.getLayer(), new ArrayList<>()).remove(docId);
        }
    }

    @Override
    public void deleteByLayer(String layer) {
        if (layer == null) return;
        List<String> docIds = layerIndex.remove(layer);
        if (docIds != null) {
            for (String docId : docIds) {
                store.remove(docId);
            }
            log.info("清空知识层 {} 的向量，条数: {}", layer, docIds.size());
        }
    }

    @Override
    public void clear() {
        store.clear();
        layerIndex.clear();
        log.info("已清空所有向量索引");
    }

    @Override
    public long size() {
        return store.size();
    }

    @Override
    public long sizeByLayer(String layer) {
        if (layer == null) return 0;
        List<String> docIds = layerIndex.get(layer);
        return docIds == null ? 0 : docIds.size();
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    /**
     * 计算余弦相似度
     * <p>
     * cos(a, b) = (a · b) / (|a| × |b|)
     * 假设向量已 L2 归一化，则简化为点积
     */
    private double cosineSimilarity(float[] a, float[] b) {
        if (a.length != b.length) {
            log.warn("向量维度不一致: {} vs {}", a.length, b.length);
            return 0.0;
        }
        double dot = 0.0;
        double normA = 0.0;
        double normB = 0.0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0 || normB == 0) {
            return 0.0;
        }
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

}
