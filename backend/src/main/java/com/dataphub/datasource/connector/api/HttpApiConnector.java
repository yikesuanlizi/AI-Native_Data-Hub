package com.dataphub.datasource.connector.api;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.dataphub.datasource.connector.*;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * HTTP API Connector
 * <p>
 * 字段映射：
 * <ul>
 *   <li>url / host+port = API 基础 URL</li>
 *   <li>username / password = Basic Auth 凭据</li>
 *   <li>remark = 端点列表（逗号分隔，如 "/api/users,/api/orders"）</li>
 * </ul>
 *
 * @author DataHub
 */
@Slf4j
@Component
public class HttpApiConnector implements DataSourceConnector {

    @Override
    public String getSourceType() {
        return "api";
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.HTTP_API;
    }

    @Override
    public ConnectorTestResult testConnection(DataSource ds) {
        long start = System.currentTimeMillis();
        ConnectorTestResult result = new ConnectorTestResult();
        String url = resolveBaseUrl(ds);
        boolean ok = HttpExecutor.reachable(url, ds.getUsername(), ds.getPlainPassword());
        result.setSuccess(ok);
        result.setMessage(ok ? "API 可达" : "API 不可达: " + url);
        result.setResponseTime(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public List<SchemaInfo> scanSchemas(DataSource ds) {
        List<SchemaInfo> schemas = new ArrayList<>();
        SchemaInfo info = new SchemaInfo();
        info.setName("default");
        info.setComment("HTTP API default schema");
        schemas.add(info);
        return schemas;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        List<TableMeta> tables = new ArrayList<>();
        // 从 remark 字段解析端点列表（逗号或换行分隔）
        String remark = ds.getRemark();
        if (StringUtils.hasText(remark)) {
            String[] parts = remark.split("[,\\n]");
            for (String part : parts) {
                String endpoint = part.trim();
                if (endpoint.isEmpty()) continue;
                TableMeta meta = new TableMeta();
                meta.setName(endpoint);
                meta.setType("ENDPOINT");
                tables.add(meta);
            }
        }
        return tables;
    }

    @Override
    public PreviewData preview(DataSource ds, String schema, String table, int limit) {
        PreviewData data = new PreviewData();
        List<String> columns = new ArrayList<>();
        List<java.util.Map<String, Object>> rows = new ArrayList<>();
        String base = resolveBaseUrl(ds);
        String endpoint = StringUtils.hasText(table) ? table : "";
        String url = joinUrl(base, endpoint);
        try {
            String body = HttpExecutor.getString(url, ds.getUsername(), ds.getPlainPassword());
            parseJsonToPreview(body, columns, rows, limit);
        } catch (Exception e) {
            log.warn("[api] 预览失败: {}", e.getMessage());
        }
        if (columns.isEmpty()) {
            columns.add("raw");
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
        boolean ok = HttpExecutor.reachable(resolveBaseUrl(ds), ds.getUsername(), ds.getPlainPassword());
        status.setHealthy(ok);
        status.setStatus(ok ? "UP" : "DOWN");
        status.setMessage(ok ? "API 可达" : "API 不可达");
        status.setResponseTime(System.currentTimeMillis() - start);
        return status;
    }

    // ===================== 工具方法 =====================

    private String resolveBaseUrl(DataSource ds) {
        if (StringUtils.hasText(ds.getUrl())) {
            return ds.getUrl();
        }
        String host = ds.getHost() == null ? "localhost" : ds.getHost();
        int port = (ds.getPort() != null && ds.getPort() > 0) ? ds.getPort() : 80;
        return "http://" + host + ":" + port;
    }

    private String joinUrl(String base, String endpoint) {
        if (endpoint == null || endpoint.isEmpty()) {
            return base;
        }
        if (endpoint.startsWith("http://") || endpoint.startsWith("https://")) {
            return endpoint;
        }
        if (base.endsWith("/") && endpoint.startsWith("/")) {
            return base + endpoint.substring(1);
        }
        if (!base.endsWith("/") && !endpoint.startsWith("/")) {
            return base + "/" + endpoint;
        }
        return base + endpoint;
    }

    /**
     * 将 JSON 响应解析为预览结构：
     * - 若是数组：每项作为一个 row
     * - 若是对象：将字段作为 columns，单条记录
     */
    @SuppressWarnings("unchecked")
    private void parseJsonToPreview(String body, List<String> columns,
                                    List<java.util.Map<String, Object>> rows, int limit) {
        if (body == null || body.isBlank()) return;
        Object parsed;
        try {
            parsed = JSONUtil.parse(body);
        } catch (Exception e) {
            // 非 JSON，作为单字段返回
            columns.add("response");
            java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
            row.put("response", body.length() > 4096 ? body.substring(0, 4096) : body);
            rows.add(row);
            return;
        }
        if (parsed instanceof JSONArray arr) {
            for (int i = 0; i < Math.min(arr.size(), Math.max(1, limit)); i++) {
                Object item = arr.get(i);
                if (item instanceof JSONObject obj) {
                    if (columns.isEmpty()) {
                        columns.addAll(obj.keySet());
                    }
                    rows.add(new java.util.LinkedHashMap<>(obj));
                } else {
                    if (columns.isEmpty()) columns.add("value");
                    java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
                    row.put("value", item);
                    rows.add(row);
                }
            }
        } else if (parsed instanceof JSONObject obj) {
            columns.addAll(obj.keySet());
            rows.add(new java.util.LinkedHashMap<>(obj));
        }
    }
}
