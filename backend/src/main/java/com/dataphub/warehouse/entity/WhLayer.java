package com.dataphub.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 数仓分层配置实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wh_layer")
public class WhLayer extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 分层编码：ODS/DWD/DWS/ADS */
    private String layerCode;
    /** 分层名称 */
    private String layerName;
    /** 层级顺序 */
    private Integer layerOrder;
    /** 描述 */
    private String description;
    /** UI 颜色 */
    private String color;

}
