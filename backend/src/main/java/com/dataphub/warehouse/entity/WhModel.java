package com.dataphub.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 数仓模型实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wh_model")
public class WhModel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 模型名称 */
    private String modelName;
    /** 模型编码（唯一） */
    private String modelCode;
    /** 描述 */
    private String description;
    /** 分层类型：ODS/DWD/DWS/ADS */
    private String layerType;
    /** 关联数据源ID */
    private Long datasourceId;
    /** 目标表 */
    private String targetTable;
    /** 源表 JSON 数组 */
    private String sourceTables;
    /** 构建 SQL */
    private String buildSql;
    /** 刷新策略：FULL 全量 / INCREMENTAL 增量 */
    private String refreshStrategy;
    /** 调度 Cron 表达式 */
    private String scheduleCron;
    /** 状态：1 启用，0 禁用 */
    private Integer status;
    /** 最近一次执行时间（来自 DDL 历史） */
    @com.baomidou.mybatisplus.annotation.TableField(exist = false)
    private LocalDateTime lastExecuteTime;

}
