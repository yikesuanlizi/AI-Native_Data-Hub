package com.dataphub.catalog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 标签字典实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("catalog_tag")
public class CatalogTag extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 标签名称 */
    private String tagName;
    /** 标签编码 */
    private String tagCode;
    /** 颜色 */
    private String color;
    /** 描述 */
    private String description;

}
