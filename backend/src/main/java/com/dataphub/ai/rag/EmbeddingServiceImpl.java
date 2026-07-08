package com.dataphub.ai.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 文本向量化服务实现
 * <p>
 * Phase 6.1 实现：当前使用基于 SHA-256 哈希的伪向量化方案。
 * <p>
 * 伪向量化原理：
 * <ol>
 *   <li>对文本取 SHA-256 哈希（32 字节）</li>
 *   <li>将 32 字节扩展为 128 维浮点向量（每个字节映射到 4 维，值归一化到 [-1, 1]）</li>
 *   <li>对文本中的每个词分别哈希并累加，使相似文本产生相似向量</li>
 * </ol>
 * <p>
 * 注意：伪向量化不具备真正的语义理解能力，仅用于开发测试。
 * 生产环境应替换为 DashScope text-embedding-v2 或 OpenAI text-embedding-3-small 等模型。
 *
 * @author DataHub
 */
@Slf4j
@Service
public class EmbeddingServiceImpl implements EmbeddingService {

    /** 伪向量维度 */
    private static final int DIMENSION = 128;

    @Override
    public float[] embed(String text) {
        if (text == null || text.isBlank()) {
            return new float[DIMENSION];
        }

        float[] vector = new float[DIMENSION];

        // 对文本分词后逐词哈希累加，使相似文本产生相似向量
        String[] tokens = text.toLowerCase().split("[\\s,，。；;、！!？?\\.]+");
        for (String token : tokens) {
            if (token.isBlank()) continue;
            addHashToVector(token, vector);
        }

        // L2 归一化
        normalize(vector);

        return vector;
    }

    @Override
    @Async("ragExecutor")
    public CompletableFuture<List<float[]>> embedBatch(List<String> texts) {
        List<float[]> results = new ArrayList<>(texts.size());
        for (String text : texts) {
            results.add(embed(text));
        }
        return CompletableFuture.completedFuture(results);
    }

    @Override
    public int dimension() {
        return DIMENSION;
    }

    @Override
    public boolean isRealModel() {
        return false;
    }

    /**
     * 将 token 的哈希值映射到向量并累加
     */
    private void addHashToVector(String token, float[] vector) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(token.getBytes(StandardCharsets.UTF_8));
            for (int i = 0; i < hash.length; i++) {
                // 每个字节映射到 4 个维度（32 字节 × 4 = 128 维）
                int base = (i * 4) % DIMENSION;
                float val = (hash[i] & 0xFF) / 127.5f - 1.0f; // 归一化到 [-1, 1]
                vector[base] += val;
                vector[(base + 1) % DIMENSION] += val * 0.5f;
                vector[(base + 2) % DIMENSION] -= val * 0.3f;
                vector[(base + 3) % DIMENSION] += val * 0.2f;
            }
        } catch (Exception e) {
            log.warn("哈希计算失败: token={}", token, e);
        }
    }

    /**
     * L2 归一化
     */
    private void normalize(float[] vector) {
        double norm = 0;
        for (float v : vector) {
            norm += v * v;
        }
        norm = Math.sqrt(norm);
        if (norm > 0) {
            for (int i = 0; i < vector.length; i++) {
                vector[i] = (float) (vector[i] / norm);
            }
        }
    }

}
