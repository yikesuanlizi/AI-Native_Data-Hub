package com.dataphub.datasource.connector.storage;

import com.dataphub.datasource.connector.*;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 对象存储 Connector 抽象基类
 * <p>
 * 用 S3 兼容的 HTTP API 模拟访问（不引入 MinIO/S3 SDK）。
 * 字段映射：
 * <ul>
 *   <li>endpoint = host + port</li>
 *   <li>accessKey = username</li>
 *   <li>secretKey = password</li>
 *   <li>bucket = databaseName</li>
 * </ul>
 *
 * @author DataHub
 */
@Slf4j
public abstract class AbstractStorageConnector implements DataSourceConnector {

    protected abstract int getDefaultPort();

    /** 是否使用 HTTPS */
    protected boolean useHttps() {
        return false;
    }

    protected String buildEndpoint(DataSource ds) {
        String host = ds.getHost() == null ? "localhost" : ds.getHost();
        int port = (ds.getPort() != null && ds.getPort() > 0) ? ds.getPort() : getDefaultPort();
        return (useHttps() ? "https://" : "http://") + host + ":" + port;
    }

    @Override
    public ConnectorTestResult testConnection(DataSource ds) {
        long start = System.currentTimeMillis();
        ConnectorTestResult result = new ConnectorTestResult();
        String endpoint = buildEndpoint(ds);
        boolean ok = HttpExecutor.reachable(endpoint, ds.getUsername(), ds.getPlainPassword());
        result.setSuccess(ok);
        result.setMessage(ok ? "对象存储可达" : "对象存储不可达: " + endpoint);
        result.setResponseTime(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public List<SchemaInfo> scanSchemas(DataSource ds) {
        List<SchemaInfo> schemas = new ArrayList<>();
        // 不签名的情况下无法列举所有 bucket，这里以配置的 databaseName 作为一个 bucket 返回
        if (StringUtils.hasText(ds.getDatabaseName())) {
            SchemaInfo info = new SchemaInfo();
            info.setName(ds.getDatabaseName());
            info.setComment("configured bucket");
            schemas.add(info);
        }
        return schemas;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        List<TableMeta> tables = new ArrayList<>();
        String bucket = StringUtils.hasText(schema) ? schema : ds.getDatabaseName();
        if (!StringUtils.hasText(bucket)) {
            return tables;
        }
        // 调用 ListObjectsV1 接口（GET /bucket?max-keys=1000）
        String url = buildEndpoint(ds) + "/" + encode(bucket) + "?max-keys=1000";
        try {
            String body = HttpExecutor.getString(url, ds.getUsername(), ds.getPlainPassword());
            // 简单解析 <Key>...</Key>
            List<String> keys = extractTags(body, "Key");
            for (String key : keys) {
                TableMeta meta = new TableMeta();
                meta.setName(key);
                meta.setType("OBJECT");
                tables.add(meta);
            }
        } catch (Exception e) {
            log.warn("[{}] 列举对象失败: {}", getSourceType(), e.getMessage());
        }
        return tables;
    }

    @Override
    public PreviewData preview(DataSource ds, String schema, String table, int limit) {
        PreviewData data = new PreviewData();
        List<String> columns = List.of("name", "content");
        List<Map<String, Object>> rows = new ArrayList<>();
        String bucket = StringUtils.hasText(schema) ? schema : ds.getDatabaseName();
        if (StringUtils.hasText(bucket) && StringUtils.hasText(table)) {
            String url = buildEndpoint(ds) + "/" + encode(bucket) + "/" + encode(table);
            try {
                String content = HttpExecutor.getString(url, ds.getUsername(), ds.getPlainPassword());
                // 截断避免预览过大
                if (content.length() > 4096) {
                    content = content.substring(0, 4096) + "...(truncated)";
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("name", table);
                row.put("content", content);
                rows.add(row);
            } catch (Exception e) {
                log.warn("[{}] 预览对象失败: {}", getSourceType(), e.getMessage());
            }
        }
        data.setColumns(columns);
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }

    @Override
    public HealthStatus health(DataSource ds) {
        long start = System.currentTimeMillis();
        HealthStatus status = new HealthStatus();
        boolean ok = HttpExecutor.reachable(buildEndpoint(ds), ds.getUsername(), ds.getPlainPassword());
        status.setHealthy(ok);
        status.setStatus(ok ? "UP" : "DOWN");
        status.setMessage(ok ? "对象存储可达" : "对象存储不可达");
        status.setResponseTime(System.currentTimeMillis() - start);
        return status;
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.OBJECT_STORAGE;
    }

    // ===================== 工具方法 =====================

    protected static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /** 从 XML 文本中提取指定标签的内容（简单实现，不引入 XML 解析器） */
    protected static List<String> extractTags(String xml, String tag) {
        List<String> result = new ArrayList<>();
        if (xml == null || xml.isEmpty()) {
            return result;
        }
        String open = "<" + tag + ">";
        String close = "</" + tag + ">";
        int idx = 0;
        while (true) {
            int s = xml.indexOf(open, idx);
            if (s < 0) break;
            int e = xml.indexOf(close, s + open.length());
            if (e < 0) break;
            result.add(xml.substring(s + open.length(), e));
            idx = e + close.length();
        }
        return result;
    }
}
