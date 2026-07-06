package com.dataphub.bi.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * BI 数据集实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bi_dataset")
public class BiDataset extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 数据集名称 */
    private String datasetName;
    /** 数据集编码 */
    private String datasetCode;
    /** 关联数据源ID */
    private Long datasourceId;
    /** 数据集类型：SQL/VIEW/TABLE */
    private String datasetType;
    /** 查询 SQL */
    private String querySql;
    /** 字段 schema JSON */
    private String schemaJson;
    /** 是否缓存：0 不缓存，1 缓存 */
    private Integer cacheEnabled;
    /** 缓存秒数 */
    private Integer cacheTtl;
    /** 描述 */
    private String description;

}
