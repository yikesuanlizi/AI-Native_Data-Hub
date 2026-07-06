package com.dataphub.metadata.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("meta_column")
public class MetaColumn extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    private Long datasourceId;
    private Long tableId;
    private String tableName;
    private String columnName;
    private String columnComment;
    private String dataType;
    private String columnType;
    private Integer columnSize;
    private Integer decimalDigits;
    private Integer nullable;
    private String defaultValue;
    private Integer ordinalPosition;
    private Integer isPrimaryKey;
    private String remark;

}
