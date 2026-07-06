package com.dataphub.bi.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * BI 仪表盘图表关联实体（纯关联表，无 update_time/deleted）
 *
 * @author DataHub
 */
@Data
@TableName("bi_dashboard_chart")
public class BiDashboardChart implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 租户ID（由租户拦截器自动注入） */
    private String tenantId;
    /** 仪表盘ID */
    private Long dashboardId;
    /** 图表ID */
    private Long chartId;
    /** X 坐标 */
    private Integer positionX;
    /** Y 坐标 */
    private Integer positionY;
    /** 宽度 */
    private Integer width;
    /** 高度 */
    private Integer height;
    /** 单图表配置覆盖 JSON */
    private String configJson;
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

}
