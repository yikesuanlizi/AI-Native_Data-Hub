package com.dataphub.datasource.connector.rdbms;

import com.dataphub.datasource.connector.DataSourceCategory;
import com.dataphub.datasource.entity.DataSource;
import org.springframework.stereotype.Component;

/**
 * PostgreSQL Connector
 *
 * @author DataHub
 */
@Component
public class PostgresqlConnector extends AbstractRdbmsConnector {

    @Override
    public String getSourceType() {
        return "postgresql";
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.RELATIONAL_DB;
    }

    @Override
    protected String getDriverClassName() {
        return "org.postgresql.Driver";
    }

    @Override
    protected int getDefaultPort() {
        return 5432;
    }

    @Override
    protected String buildJdbcUrl(DataSource ds) {
        return String.format("jdbc:postgresql://%s:%d/%s?useUnicode=true&characterEncoding=utf8",
                ds.getHost(), resolvePort(ds), ds.getDatabaseName());
    }
}
