package com.dataphub.ai.agent;

import com.dataphub.ai.rag.RagDocument;
import com.dataphub.ai.rag.RagService;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 知识库问答 Agent
 * <p>
 * Phase 6.4 完整实现：接入 RAG 检索的 KnowledgeAgent。
 * <p>
 * 工作流程：
 * <ol>
 *   <li>接收用户业务问题</li>
 *   <li>调用 RagService 检索三层知识库（向量优先，keyword 回退）</li>
 *   <li>将检索到的知识作为 context 注入到 LLM prompt</li>
 *   <li>调用 knowledgeAgent（ReActAgent）生成回答</li>
 *   <li>返回回答 + 引用来源</li>
 * </ol>
 * <p>
 * 当 LLM 不可用时，直接返回 RAG 检索结果（降级模式）。
 *
 * @author DataHub
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "datahub.ai.enabled", havingValue = "true")
public class KnowledgeAgentService {

    @Autowired(required = false)
    @Qualifier("knowledgeAgent")
    private ReActAgent knowledgeAgent;

    @Autowired(required = false)
    private RagService ragService;

    /** 默认检索条数 */
    private static final int DEFAULT_TOP_K = 5;

    /**
     * 知识库问答
     *
     * @param question 用户问题
     * @param tenantId 租户ID
     * @return 回答 + 引用来源
     */
    public Map<String, Object> ask(String question, Long tenantId) {
        Map<String, Object> result = new HashMap<>();

        if (!StringUtils.hasText(question)) {
            result.put("answer", "问题不能为空");
            result.put("sources", List.of());
            result.put("mode", "invalid");
            return result;
        }

        // 1. RAG 检索
        List<RagDocument> docs = new ArrayList<>();
        if (ragService != null) {
            try {
                docs = ragService.retrieve(question, tenantId, DEFAULT_TOP_K);
                log.info("KnowledgeAgent RAG 检索到 {} 条相关知识", docs.size());
            } catch (Exception e) {
                log.warn("RAG 检索失败: {}", e.getMessage());
            }
        } else {
            log.warn("RagService 未注入，KnowledgeAgent 将仅依赖 LLM 自身知识");
        }

        // 2. 构建增强 prompt
        String context = ragService != null ? ragService.buildContext(question, tenantId) : "无可用知识库上下文";
        String enhancedPrompt = buildEnhancedPrompt(question, context, docs);

        // 3. 调用 LLM
        String answer;
        String mode;
        if (knowledgeAgent != null) {
            try {
                Msg response = knowledgeAgent.call(Msg.builder()
                        .role(MsgRole.USER)
                        .textContent(enhancedPrompt)
                        .build()).block();
                answer = response != null && response.getTextContent() != null
                        ? response.getTextContent() : "KnowledgeAgent 无响应";
                mode = "rag+llm";
            } catch (Exception e) {
                log.error("KnowledgeAgent LLM 调用失败，降级为纯 RAG 模式: {}", e.getMessage(), e);
                answer = buildFallbackAnswer(question, docs);
                mode = "rag-only";
            }
        } else {
            log.warn("knowledgeAgent 未启用，返回纯 RAG 检索结果");
            answer = buildFallbackAnswer(question, docs);
            mode = "rag-only";
        }

        // 4. 组装结果
        result.put("answer", answer);
        result.put("sources", buildSources(docs));
        result.put("mode", mode);
        result.put("retrievedCount", docs.size());
        result.put("vectorStats", ragService != null ? ragService.vectorStoreStats() : null);
        return result;
    }

    /**
     * 仅检索知识（不调用 LLM）
     */
    public Map<String, Object> retrieve(String query, Long tenantId, int topK) {
        Map<String, Object> result = new HashMap<>();
        if (ragService == null) {
            result.put("documents", List.of());
            result.put("error", "RAG 服务未启用");
            return result;
        }
        List<RagDocument> docs = ragService.retrieve(query, tenantId, topK);
        result.put("documents", docs);
        result.put("count", docs.size());
        return result;
    }

    /**
     * KnowledgeAgent 状态
     */
    public Map<String, Object> status() {
        Map<String, Object> status = new HashMap<>();
        status.put("agentEnabled", knowledgeAgent != null);
        status.put("ragEnabled", ragService != null);
        status.put("vectorStats", ragService != null ? ragService.vectorStoreStats() : null);
        return status;
    }

    // ============ 私有方法 ============

    private String buildEnhancedPrompt(String question, String context, List<RagDocument> docs) {
        StringBuilder sb = new StringBuilder();
        sb.append("请基于以下知识库内容回答用户问题。\n\n");
        sb.append("## 知识库上下文\n");
        sb.append(context).append("\n\n");
        sb.append("## 用户问题\n");
        sb.append(question).append("\n\n");
        sb.append("## 回答要求\n");
        sb.append("1. 优先基于知识库内容回答，不要编造\n");
        sb.append("2. 如果知识库内容不足，明确告知并建议补充哪些知识\n");
        sb.append("3. 引用知识来源时标注【层】和标题\n");
        sb.append("4. 使用清晰的 Markdown 格式\n");
        return sb.toString();
    }

    private String buildFallbackAnswer(String question, List<RagDocument> docs) {
        if (docs == null || docs.isEmpty()) {
            return "未检索到与问题相关的知识，且 LLM 不可用。请先向知识库录入相关内容，或启用 AI 服务。";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("（LLM 不可用，以下为 RAG 检索结果）\n\n");
        for (int i = 0; i < docs.size(); i++) {
            RagDocument doc = docs.get(i);
            sb.append("### ").append(i + 1).append(". 【")
                    .append(doc.getLayer()).append("】")
                    .append(doc.getTitle() != null ? doc.getTitle() : "").append("\n");
            sb.append(doc.getContent() != null ? doc.getContent() : "").append("\n\n");
        }
        return sb.toString();
    }

    private List<Map<String, Object>> buildSources(List<RagDocument> docs) {
        List<Map<String, Object>> sources = new ArrayList<>();
        if (docs == null) return sources;
        for (RagDocument doc : docs) {
            Map<String, Object> src = new HashMap<>();
            src.put("id", doc.getId());
            src.put("layer", doc.getLayer());
            src.put("title", doc.getTitle());
            src.put("score", doc.getScore());
            sources.add(src);
        }
        return sources;
    }

}
