package com.dataphub.datasource.connector.rdbms;

import com.dataphub.datasource.connector.DataSourceCategory;
import com.dataphub.datasource.entity.DataSource;
import org.springframework.stereotype.Component;

/**
 * SQL Server Connector
 *
 * @author DataHub
 */
@Component
public class SqlserverConnector extends AbstractRdbmsConnector {

    @Override
    public String getSourceType() {
        return "sqlserver";
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.RELATIONAL_DB;
    }

    @Override
    protected String getDriverClassName() {
        return "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    }

    @Override
    protected int getDefaultPort() {
        return 1433;
    }

    @Override
    protected String buildJdbcUrl(DataSource ds) {
        return String.format("jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=false",
                ds.getHost(), resolvePort(ds), ds.getDatabaseName());
    }

    @Override
    protected String sqlListSchemas() {
        return "SELECT name FROM sys.databases ORDER BY name";
    }

    @Override
    protected String sqlListTables(String schema) {
        return "SELECT t.name AS table_name, ty.name AS table_type, '' AS table_comment "
                + "FROM sys.tables t JOIN sys.table_types ty ON t.type = ty.type "
                + "ORDER BY t.name";
    }

    @Override
    protected String sqlPreview(String schema, String table, int limit) {
        return "SELECT TOP " + Math.max(1, limit) + " * FROM " + quoteSchemaTable(schema, table);
    }

    @Override
    protected String quoteIdentifier(String name) {
        return "[" + name.replace("]", "]]") + "]";
    }
}
