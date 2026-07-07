package com.dataphub.datasource.connector.stream;

import com.dataphub.datasource.connector.*;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 实时流 Connector 抽象基类（MQTT / WebSocket）
 * <p>
 * 流数据无法预览，preview 返回空。topic 列表从 databaseName 配置解析。
 *
 * @author DataHub
 */
@Slf4j
public abstract class AbstractStreamConnector implements DataSourceConnector {

    protected abstract int getDefaultPort();

    @Override
    public ConnectorTestResult testConnection(DataSource ds) {
        long start = System.currentTimeMillis();
        ConnectorTestResult result = new ConnectorTestResult();
        boolean ok = SocketProbe.reachable(ds.getHost(), resolvePort(ds), 5000);
        result.setSuccess(ok);
        result.setMessage(ok ? "流服务可达" : "流服务不可达: " + ds.getHost() + ":" + resolvePort(ds));
        result.setResponseTime(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public List<SchemaInfo> scanSchemas(DataSource ds) {
        List<SchemaInfo> schemas = new ArrayList<>();
        SchemaInfo info = new SchemaInfo();
        info.setName("default");
        info.setComment("流数据 default schema");
        schemas.add(info);
        return schemas;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        // topic 列表从 databaseName 配置解析（逗号分隔）
        List<TableMeta> tables = new ArrayList<>();
        if (StringUtils.hasText(ds.getDatabaseName())) {
            for (String t : ds.getDatabaseName().split(",")) {
                TableMeta meta = new TableMeta();
                meta.setName(t.trim());
                meta.setType("TOPIC");
                tables.add(meta);
            }
        }
        return tables;
    }

    @Override
    public PreviewData preview(DataSource ds, String schema, String table, int limit) {
        // 流数据无法预览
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
        status.setMessage(ok ? "流服务可达" : "流服务不可达");
        status.setResponseTime(System.currentTimeMillis() - start);
        return status;
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.STREAM;
    }

    protected int resolvePort(DataSource ds) {
        if (ds.getPort() != null && ds.getPort() > 0) {
            return ds.getPort();
        }
        return getDefaultPort();
    }
}
