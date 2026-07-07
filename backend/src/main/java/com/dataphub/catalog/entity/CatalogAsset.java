package com.dataphub.catalog.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 数据资产实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("catalog_asset")
public class CatalogAsset extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 所属分类ID */
    private Long categoryId;
    /** 资产名称 */
    private String assetName;
    /** 资产编码 */
    private String assetCode;
    /** 资产类型：TABLE/VIEW/MODEL/DASHBOARD/PIPELINE */
    private String assetType;
    /** 关联数据源ID */
    private Long datasourceId;
    /** Schema 名称 */
    private String schemaName;
    /** 表名 */
    private String tableName;
    /** 描述 */
    private String description;
    /** 负责人 */
    private String owner;
    /** 标签（逗号分隔） */
    private String tags;
    /** 状态：1上架 0下架 */
    private Integer status;
    /** 访问次数 */
    private Long visitCount;

    /** 分类名称（非数据库字段） */
    @TableField(exist = false)
    private String categoryName;

    /** 关联标签列表（非数据库字段） */
    @TableField(exist = false)
    private List<CatalogTag> tagList;

}
