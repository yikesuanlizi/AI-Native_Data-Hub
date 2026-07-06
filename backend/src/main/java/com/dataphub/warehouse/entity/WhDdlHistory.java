package com.dataphub.warehouse.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * DDL 执行历史实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wh_ddl_history")
public class WhDdlHistory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 关联模型ID */
    private Long modelId;
    /** 表名 */
    private String tableName;
    /** DDL SQL */
    private String ddlSql;
    /** 执行状态：SUCCESS / FAILED */
    private String executeStatus;
    /** 错误信息 */
    private String errorMessage;
    /** 执行时间 */
    private LocalDateTime executeTime;

}
