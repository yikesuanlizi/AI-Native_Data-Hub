package com.dataphub.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 运维知识实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_operation")
public class KnowledgeOperation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 标题 */
    private String title;
    /** 内容 */
    private String content;
    /** 问题类型 */
    private String issueType;
    /** 解决方案 */
    private String solution;
    /** 关联模块 */
    private String relatedModule;
    /** 严重程度：HIGH/MEDIUM/LOW */
    private String severity;
    /** 状态：1启用 0禁用 */
    private Integer status;
    /** 浏览次数 */
    private Long viewCount;
    /** 向量化状态：0未向量化 1已向量化 */
    private Integer embeddingStatus;

}
