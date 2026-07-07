package com.dataphub.datasource.connector.mq;

import com.dataphub.datasource.connector.*;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * 消息队列 Connector 抽象基类
 * <p>
 * 在不引入 Kafka / RabbitMQ 客户端 SDK 的前提下，
 * 用 TCP 探测验证 broker 可达性，并提供 schema/preview 的默认实现。
 *
 * @author DataHub
 */
@Slf4j
public abstract class AbstractMqConnector implements DataSourceConnector {

    protected abstract int getDefaultPort();

    @Override
    public ConnectorTestResult testConnection(DataSource ds) {
        long start = System.currentTimeMillis();
        ConnectorTestResult result = new ConnectorTestResult();
        boolean ok = SocketProbe.reachable(ds.getHost(), resolvePort(ds), 5000);
        result.setSuccess(ok);
        result.setMessage(ok ? "Broker 可达" : "Broker 不可达: " + ds.getHost() + ":" + resolvePort(ds));
        result.setResponseTime(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public List<SchemaInfo> scanSchemas(DataSource ds) {
        List<SchemaInfo> schemas = new ArrayList<>();
        SchemaInfo info = new SchemaInfo();
        info.setName("default");
        info.setComment("消息队列 default schema");
        schemas.add(info);
        return schemas;
    }

    @Override
    public PreviewData preview(DataSource ds, String schema, String table, int limit) {
        // 消息队列流式数据不便预览，子类可覆盖
        PreviewData data = new PreviewData();
        data.setColumns(List.of("topic", "message"));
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
        status.setMessage(ok ? "Broker 可达" : "Broker 不可达");
        status.setResponseTime(System.currentTimeMillis() - start);
        return status;
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.MESSAGE_QUEUE;
    }

    protected int resolvePort(DataSource ds) {
        if (ds.getPort() != null && ds.getPort() > 0) {
            return ds.getPort();
        }
        return getDefaultPort();
    }
}
