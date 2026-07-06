package com.dataphub.datasource.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@TableName("datasource_config")
public class DatasourceConfig {

    private Long id;
    private Long tenantId;
    private String datasourceName;
    private String dbType;
    private String host;
    private Integer port;
    private String username;
    private String password;
    private String databaseName;
    private String schemaName;
    private String jdbcParams;
    private Integer status;
    private LocalDateTime lastSyncAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long createdBy;
    private Long updatedBy;
    private Integer deleted;
}
