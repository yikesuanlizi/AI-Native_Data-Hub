package com.dataphub.catalog.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 资产标签关联实体（纯关联表，无 update_time/deleted）
 *
 * @author DataHub
 */
@Data
@TableName("catalog_asset_tag")
public class CatalogAssetTag implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 租户ID（由租户拦截器自动注入） */
    private String tenantId;
    /** 资产ID */
    private Long assetId;
    /** 标签ID */
    private Long tagId;
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

}
