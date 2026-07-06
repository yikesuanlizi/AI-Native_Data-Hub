package com.dataphub.sqlstudio.dto;

import lombok.Data;

@Data
public class SqlExecuteDTO {
    private Long datasourceId;
    private String dbName;
    private String sql;
    /** 行数限制（仅对 SELECT 生效，最大 5000） */
    private Integer limit;
}
