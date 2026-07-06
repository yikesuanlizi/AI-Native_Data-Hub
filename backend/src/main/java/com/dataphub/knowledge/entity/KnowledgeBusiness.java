package com.dataphub.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 业务知识实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_business")
public class KnowledgeBusiness extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 标题 */
    private String title;
    /** 内容 */
    private String content;
    /** 业务领域分类 */
    private String category;
    /** 标签（逗号分隔） */
    private String tags;
    /** 来源 */
    private String source;
    /** 作者 */
    private String author;
    /** 状态：1启用 0禁用 */
    private Integer status;
    /** 版本号 */
    private Integer version;
    /** 向量化状态：0未向量化 1已向量化 */
    private Integer embeddingStatus;

}
