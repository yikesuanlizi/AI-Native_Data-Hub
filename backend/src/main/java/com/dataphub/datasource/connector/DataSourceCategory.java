package com.dataphub.datasource.connector;

/**
 * 数据源 10 大分类枚举
 *
 * @author DataHub
 */
public enum DataSourceCategory {

    RELATIONAL_DB("关系型数据库"),
    WAREHOUSE_DB("数仓数据库"),
    OBJECT_STORAGE("对象存储"),
    FILE("文件数据源"),
    HTTP_API("HTTP API"),
    MESSAGE_QUEUE("消息队列"),
    NOSQL("NoSQL"),
    SEARCH_ENGINE("搜索引擎"),
    KNOWLEDGE_BASE("知识库"),
    STREAM("实时流");

    private final String label;

    DataSourceCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
