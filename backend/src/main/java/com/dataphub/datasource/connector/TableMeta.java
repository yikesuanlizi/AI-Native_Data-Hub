package com.dataphub.datasource.connector;

import lombok.Data;

/**
 * 表 / 集合 / 索引元信息
 *
 * @author DataHub
 */
@Data
public class TableMeta {

    private String name;
    private String comment;
    /** 类型：TABLE / VIEW / COLLECTION / INDEX / FILE / TOPIC ... */
    private String type;
    private long rowCount;
    private long dataSize;
    private String lastModified;
}
