package com.dataphub.ai.rag;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 文本向量化服务
 * <p>
 * Phase 6.1 实现：将文本转换为向量表示，用于 RAG 语义检索。
 * <p>
 * 实现策略：
 * <ul>
 *   <li>若配置了 embedding 类型模型，调用实际模型 API（DashScope/OpenAI embedding）</li>
 *   <li>否则使用基于文本哈希的伪向量化（确定性，可用于测试但不具备语义能力）</li>
 * </ul>
 *
 * @author DataHub
 */
public interface EmbeddingService {

    /**
     * 生成单条文本的向量
     *
     * @param text 文本
     * @return 向量（维度由实现决定）
     */
    float[] embed(String text);

    /**
     * 批量生成向量（异步执行，走 ragExecutor 线程池）
     *
     * @param texts 文本列表
     * @return 向量列表（与输入一一对应），通过 CompletableFuture 异步返回
     */
    CompletableFuture<List<float[]>> embedBatch(List<String> texts);

    /**
     * 向量维度
     */
    int dimension();

    /**
     * 是否使用真实模型（false 表示伪向量化）
     */
    boolean isRealModel();

}
