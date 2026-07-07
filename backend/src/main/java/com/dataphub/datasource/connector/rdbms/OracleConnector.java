package com.dataphub.datasource.connector.rdbms;

import com.dataphub.datasource.connector.DataSourceCategory;
import com.dataphub.datasource.entity.DataSource;
import org.springframework.stereotype.Component;

/**
 * Oracle Connector
 *
 * @author DataHub
 */
@Component
public class OracleConnector extends AbstractRdbmsConnector {

    @Override
    public String getSourceType() {
        return "oracle";
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.RELATIONAL_DB;
    }

    @Override
    protected String getDriverClassName() {
        return "oracle.jdbc.OracleDriver";
    }

    @Override
    protected int getDefaultPort() {
        return 1521;
    }

    @Override
    protected String buildJdbcUrl(DataSource ds) {
        return String.format("jdbc:oracle:thin:@%s:%d:%s",
                ds.getHost(), resolvePort(ds), ds.getDatabaseName());
    }

    @Override
    protected String sqlListSchemas() {
        return "SELECT username FROM all_users ORDER BY username";
    }

    @Override
    protected String sqlListTables(String schema) {
        return "SELECT t.table_name, 'TABLE' AS table_type, c.comments AS table_comment "
                + "FROM all_tables t LEFT JOIN all_tab_comments c "
                + "ON t.owner = c.owner AND t.table_name = c.table_name "
                + "WHERE t.owner = ? ORDER BY t.table_name";
    }

    @Override
    protected String sqlPreview(String schema, String table, int limit) {
        return "SELECT * FROM " + quoteSchemaTable(schema, table) + " WHERE ROWNUM <= " + Math.max(1, limit);
    }

    @Override
    protected String sqlHealth() {
        return "SELECT 1 FROM DUAL";
    }
}
