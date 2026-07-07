package com.dataphub.datasource.connector.nosql;

import com.dataphub.datasource.connector.*;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * NoSQL Connector 抽象基类
 * <p>
 * 在不引入 MongoDB / Redis 客户端 SDK 的前提下，
 * 用 TCP 探测验证服务可达性，并提供 schema/preview 的默认实现。
 *
 * @author DataHub
 */
@Slf4j
public abstract class AbstractNoSqlConnector implements DataSourceConnector {

    protected abstract int getDefaultPort();

    @Override
    public ConnectorTestResult testConnection(DataSource ds) {
        long start = System.currentTimeMillis();
        ConnectorTestResult result = new ConnectorTestResult();
        boolean ok = SocketProbe.reachable(ds.getHost(), resolvePort(ds), 5000);
        result.setSuccess(ok);
        result.setMessage(ok ? "服务可达" : "服务不可达: " + ds.getHost() + ":" + resolvePort(ds));
        result.setResponseTime(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public List<SchemaInfo> scanSchemas(DataSource ds) {
        List<SchemaInfo> schemas = new ArrayList<>();
        SchemaInfo info = new SchemaInfo();
        info.setName("default");
        info.setComment("NoSQL default schema");
        schemas.add(info);
        return schemas;
    }

    @Override
    public PreviewData preview(DataSource ds, String schema, String table, int limit) {
        PreviewData data = new PreviewData();
        data.setColumns(List.of("key", "value"));
        data.setRows(new ArrayList<>());
        data.setTotal(0);
        return data;
    }

    @Override
    public HealthStatus health(DataSource ds) {
        long start = System.currentTimeMillis();
        HealthStatus status = new HealthStatus();
        boolean ok = SocketProbe.reachable(ds.getHost(), resolvePort(ds), 5000);
        status.setHealthy(ok);
        status.setStatus(ok ? "UP" : "DOWN");
        status.setMessage(ok ? "服务可达" : "服务不可达");
        status.setResponseTime(System.currentTimeMillis() - start);
        return status;
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.NOSQL;
    }

    protected int resolvePort(DataSource ds) {
        if (ds.getPort() != null && ds.getPort() > 0) {
            return ds.getPort();
        }
        return getDefaultPort();
    }
}
