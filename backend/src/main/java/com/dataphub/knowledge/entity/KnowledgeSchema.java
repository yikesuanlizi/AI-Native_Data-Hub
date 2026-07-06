package com.dataphub.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Schema知识实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_schema")
public class KnowledgeSchema extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 关联数据源ID */
    private Long datasourceId;
    /** 数据库名 */
    private String databaseName;
    /** Schema名 */
    private String schemaName;
    /** 表名 */
    private String tableName;
    /** 表注释 */
    private String tableComment;
    /** 字段信息JSON */
    private String columnInfo;
    /** 业务描述 */
    private String businessDesc;
    /** 使用说明 */
    private String usageNotes;
    /** 向量化状态：0未向量化 1已向量化 */
    private Integer embeddingStatus;

}
