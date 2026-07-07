package com.dataphub.datasource.connector;

import com.dataphub.datasource.entity.DataSource;

import java.util.List;

/**
 * 数据源 Connector 核心接口
 * <p>
 * 所有数据源类型（关系型数据库、对象存储、消息队列、NoSQL、文件、HTTP API、
 * 搜索引擎、知识库、实时流等）均通过本接口对外提供统一的能力。
 *
 * @author DataHub
 */
public interface DataSourceConnector {

    /**
     * 该 Connector 支持的 sourceType 标识（如 "mysql", "postgresql", "minio"）。
     */
    String getSourceType();

    /**
     * 测试连接
     */
    ConnectorTestResult testConnection(DataSource ds);

    /**
     * 扫描 Schema / 数据库列表
     */
    List<SchemaInfo> scanSchemas(DataSource ds);

    /**
     * 扫描表 / 集合 / 索引列表
     */
    List<TableMeta> scanTables(DataSource ds, String schema);

    /**
     * 预览数据
     */
    PreviewData preview(DataSource ds, String schema, String table, int limit);

    /**
     * 健康检查
     */
    HealthStatus health(DataSource ds);

    /**
     * 获取数据源分类
     */
    DataSourceCategory getCategory();
}
