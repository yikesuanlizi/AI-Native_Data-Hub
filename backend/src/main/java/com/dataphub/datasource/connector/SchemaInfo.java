package com.dataphub.datasource.connector;

import lombok.Data;

/**
 * Schema / 数据库信息
 *
 * @author DataHub
 */
@Data
public class SchemaInfo {

    private String name;
    private String comment;
    private int tableCount;
}
