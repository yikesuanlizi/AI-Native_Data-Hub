package com.dataphub.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 数仓表实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wh_table")
public class WhTable extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 所属模型ID */
    private Long modelId;
    /** 表名 */
    private String tableName;
    /** 表注释 */
    private String tableComment;
    /** 分层类型：ODS/DWD/DWS/ADS */
    private String layerType;
    /** 字段定义 JSON */
    private String columnJson;
    /** 分区定义 JSON */
    private String partitionJson;
    /** 建表 DDL SQL */
    private String ddlSql;
    /** 行数 */
    private Long rowCount;
    /** 表大小（字节） */
    private Long tableSize;
    /** 最近刷新时间 */
    private LocalDateTime lastRefreshTime;

}
