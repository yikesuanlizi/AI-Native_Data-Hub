package com.dataphub.datasource.connector.rdbms;

import com.dataphub.datasource.connector.DataSourceCategory;
import com.dataphub.datasource.entity.DataSource;
import org.springframework.stereotype.Component;

/**
 * MySQL Connector
 *
 * @author DataHub
 */
@Component
public class MysqlConnector extends AbstractRdbmsConnector {

    @Override
    public String getSourceType() {
        return "mysql";
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.RELATIONAL_DB;
    }

    @Override
    protected String getDriverClassName() {
        return "com.mysql.cj.jdbc.Driver";
    }

    @Override
    protected int getDefaultPort() {
        return 3306;
    }

    @Override
    protected String buildJdbcUrl(DataSource ds) {
        return String.format(
                "jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false",
                ds.getHost(), resolvePort(ds), ds.getDatabaseName());
    }
}
