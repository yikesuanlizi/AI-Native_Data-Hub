package com.dataphub.metadata.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("meta_table")
public class MetaTable extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    private Long datasourceId;
    private String tableName;
    private String tableComment;
    private String tableType;
    private String schemaName;
    private String databaseName;
    private Integer rowCount;
    private Long tableSize;
    private Integer syncStatus;
    private String remark;

}
