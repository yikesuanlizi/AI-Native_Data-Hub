package com.dataphub.ai.rag;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * RAG 检索文档
 * 用于封装从三层知识库检索到的文档信息
 *
 * @author DataHub
 */
@Data
@Builder
public class RagDocument {

    /** 文档ID */
    private Long id;
    /** 知识层：BUSINESS/SCHEMA/OPERATION */
    private String layer;
    /** 标题 */
    private String title;
    /** 内容 */
    private String content;
    /** 相关度分数 */
    private Double score;
    /** 元数据（分类、来源等附加信息） */
    private Map<String, Object> metadata;

}
