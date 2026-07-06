package com.dataphub.sqlstudio.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sql_history")
public class SqlHistory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    private Long datasourceId;
    private String sqlContent;
    private String sqlType;
    private Integer executeStatus;
    private Long executeTime;
    private Long affectedRows;
    private String resultSummary;
    private String errorMessage;
    private Long userId;
    private String databaseName;
    private String schemaName;

}
