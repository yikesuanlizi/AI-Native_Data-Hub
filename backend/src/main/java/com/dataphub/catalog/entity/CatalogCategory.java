package com.dataphub.catalog.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 资产分类实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("catalog_category")
public class CatalogCategory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 分类名称 */
    private String categoryName;
    /** 父分类ID（0表示根节点） */
    private Long parentId;
    /** 分类编码 */
    private String categoryCode;
    /** 描述 */
    private String description;
    /** 图标 */
    private String icon;
    /** 排序号 */
    private Integer sortOrder;

    /** 子分类列表（非数据库字段） */
    @TableField(exist = false)
    private List<CatalogCategory> children;

    /** 资产数量（非数据库字段） */
    @TableField(exist = false)
    private Integer assetCount;

}
