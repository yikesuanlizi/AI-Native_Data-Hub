package com.dataphub.datasource.dto;

import lombok.Data;

@Data
public class DatasourceTestDTO {
    private String dbType;
    private String host;
    private Integer port;
    private String username;
    private String password;
    private String databaseName;
    private String schemaName;
}
