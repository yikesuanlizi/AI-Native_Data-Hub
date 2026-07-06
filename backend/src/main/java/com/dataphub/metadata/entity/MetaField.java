package com.dataphub.metadata.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("meta_field")
public class MetaField {
    private Long id;
    private Long tenantId;
    private Long tableId;
    private String fieldName;
    private String fieldType;
    private Integer fieldLength;
    private Integer fieldPrecision;
    private Integer isNullable;
    private Integer isPrimaryKey;
    private String defaultValue;
    private String comment;
    private String aiDescription;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
