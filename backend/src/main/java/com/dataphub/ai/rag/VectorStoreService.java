package com.dataphub.ai.rag;

import java.util.List;
import java.util.Map;

/**
 * 向量存储服务
 * <p>
 * Phase 6.2 实现：存储知识库文档的向量表示，并支持相似度检索。
 * <p>
 * 实现策略：
 * <ul>
 *   <li>默认实现：内存索引（ConcurrentHashMap + 余弦相似度），适用于开发测试和小规模数据</li>
 *   <li>生产实现：对接 Milvus / Qdrant / pgvector 等向量数据库</li>
 * </ul>
 *
 * @author DataHub
 */
public interface VectorStoreService {

    /**
     * 存储向量
     *
     * @param docId    文档唯一ID（建议格式：LAYER_ENTITYID，如 BUSINESS_123）
     * @param layer    知识层：BUSINESS / SCHEMA / OPERATION
     * @param vector   向量
     * @param metadata 附加元数据（标题、内容片段等）
     */
    void store(String docId, String layer, float[] vector, Map<String, Object> metadata);

    /**
     * 批量存储向量
     *
     * @param entries 向量条目列表
     */
    void storeBatch(List<VectorEntry> entries);

    /**
     * 向量相似度检索
     *
     * @param queryVector 查询向量
     * @param layer       限定知识层（null 表示跨层检索）
     * @param topK        返回条数
     * @return 按相似度降序的结果列表
     */
    List<VectorSearchResult> search(float[] queryVector, String layer, int topK);

    /**
     * 删除指定文档的向量
     */
    void delete(String docId);

    /**
     * 删除指定知识层的全部向量
     */
    void deleteByLayer(String layer);

    /**
     * 清空所有向量
     */
    void clear();

    /**
     * 当前存储的向量数量
     */
    long size();

    /**
     * 当前指定层的向量数量
     */
    long sizeByLayer(String layer);

    /**
     * 向量库是否可用（生产实现应返回与外部服务的连接状态）
     */
    boolean isAvailable();

    /**
     * 向量条目（用于批量存储）
     */
    class VectorEntry {
        private String docId;
        private String layer;
        private float[] vector;
        private Map<String, Object> metadata;

        public VectorEntry() {}

        public VectorEntry(String docId, String layer, float[] vector, Map<String, Object> metadata) {
            this.docId = docId;
            this.layer = layer;
            this.vector = vector;
            this.metadata = metadata;
        }

        public String getDocId() { return docId; }
        public void setDocId(String docId) { this.docId = docId; }
        public String getLayer() { return layer; }
        public void setLayer(String layer) { this.layer = layer; }
        public float[] getVector() { return vector; }
        public void setVector(float[] vector) { this.vector = vector; }
        public Map<String, Object> getMetadata() { return metadata; }
        public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    }

    /**
     * 检索结果
     */
    class VectorSearchResult {
        private String docId;
        private String layer;
        private double score;
        private Map<String, Object> metadata;

        public VectorSearchResult() {}

        public VectorSearchResult(String docId, String layer, double score, Map<String, Object> metadata) {
            this.docId = docId;
            this.layer = layer;
            this.score = score;
            this.metadata = metadata;
        }

        public String getDocId() { return docId; }
        public void setDocId(String docId) { this.docId = docId; }
        public String getLayer() { return layer; }
        public void setLayer(String layer) { this.layer = layer; }
        public double getScore() { return score; }
        public void setScore(double score) { this.score = score; }
        public Map<String, Object> getMetadata() { return metadata; }
        public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    }

}
