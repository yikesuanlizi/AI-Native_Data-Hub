package com.dataphub.bi.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * BI 仪表盘实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bi_dashboard")
public class BiDashboard extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 仪表盘名称 */
    private String dashboardName;
    /** 仪表盘编码 */
    private String dashboardCode;
    /** 描述 */
    private String description;
    /** 布局 JSON */
    private String layoutJson;
    /** 缩略图 */
    private String thumbnail;
    /** 状态：1 发布，0 草稿 */
    private Integer status;

}
