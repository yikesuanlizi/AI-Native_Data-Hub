package com.dataphub.metadata.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("meta_database")
public class MetaDatabase {
    private Long id;
    private Long tenantId;
    private Long datasourceId;
    private String dbName;
    private String schemaName;
    private String catalog;
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
