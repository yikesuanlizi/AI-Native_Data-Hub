package com.dataphub.datasource.connector.rdbms;

import com.dataphub.datasource.connector.DataSourceCategory;
import com.dataphub.datasource.entity.DataSource;
import org.springframework.stereotype.Component;

/**
 * ClickHouse Connector
 * <p>
 * 同时归属 WAREHOUSE_DB（数仓数据库）和 RELATIONAL_DB，但 Connector 只能返回一个分类，
 * 这里返回 WAREHOUSE_DB 以体现其数仓属性。
 *
 * @author DataHub
 */
@Component
public class ClickhouseConnector extends AbstractRdbmsConnector {

    @Override
    public String getSourceType() {
        return "clickhouse";
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.WAREHOUSE_DB;
    }

    @Override
    protected String getDriverClassName() {
        return "com.clickhouse.jdbc.ClickHouseDriver";
    }

    @Override
    protected int getDefaultPort() {
        return 8123;
    }

    @Override
    protected String buildJdbcUrl(DataSource ds) {
        return String.format("jdbc:clickhouse://%s:%d/%s",
                ds.getHost(), resolvePort(ds), ds.getDatabaseName());
    }

    @Override
    protected String sqlListSchemas() {
        return "SELECT name FROM system.databases ORDER BY name";
    }

    @Override
    protected String sqlListTables(String schema) {
        return "SELECT name AS table_name, engine AS table_type, '' AS table_comment "
                + "FROM system.tables WHERE database = ? ORDER BY name";
    }
}
