package com.dataphub.datasource.connector.search;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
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
 * 搜索引擎 Connector 抽象基类（Elasticsearch / OpenSearch 协议兼容）
 * <p>
 * 字段映射：
 * <ul>
 *   <li>endpoint = host + port（默认 9200）</li>
 *   <li>username / password = Basic Auth</li>
 *   <li>index = databaseName</li>
 * </ul>
 *
 * @author DataHub
 */
@Slf4j
public abstract class AbstractSearchConnector implements DataSourceConnector {

    protected abstract int getDefaultPort();

    protected String buildEndpoint(DataSource ds) {
        String host = ds.getHost() == null ? "localhost" : ds.getHost();
        int port = (ds.getPort() != null && ds.getPort() > 0) ? ds.getPort() : getDefaultPort();
        return "http://" + host + ":" + port;
    }

    @Override
    public ConnectorTestResult testConnection(DataSource ds) {
        long start = System.currentTimeMillis();
        ConnectorTestResult result = new ConnectorTestResult();
        try {
            String body = HttpExecutor.getString(buildEndpoint(ds) + "/",
                    ds.getUsername(), ds.getPlainPassword());
            JSONObject json = JSONUtil.parseObj(body);
            result.setSuccess(true);
            result.setMessage("搜索引擎可达");
            result.setVersion(json.getStr("version.number"));
        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("连接失败: " + e.getMessage());
        }
        result.setResponseTime(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public List<SchemaInfo> scanSchemas(DataSource ds) {
        List<SchemaInfo> schemas = new ArrayList<>();
        try {
            String body = HttpExecutor.getString(buildEndpoint(ds) + "/_cat/indices?format=json",
                    ds.getUsername(), ds.getPlainPassword());
            JSONArray arr = JSONUtil.parseArray(body);
            for (int i = 0; i < arr.size(); i++) {
                JSONObject obj = arr.getJSONObject(i);
                SchemaInfo info = new SchemaInfo();
                info.setName(obj.getStr("index"));
                try {
                    info.setTableCount(obj.getInt("docs.count", 0));
                } catch (Exception ignored) {
                }
                schemas.add(info);
            }
        } catch (Exception e) {
            log.warn("[{}] 扫描 index 失败: {}", getSourceType(), e.getMessage());
        }
        return schemas;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        // 对于搜索引擎，schema 即 index，返回该 index 的 mapping 信息
        List<TableMeta> tables = new ArrayList<>();
        String index = StringUtils.hasText(schema) ? schema : ds.getDatabaseName();
        if (!StringUtils.hasText(index)) return tables;
        try {
            String body = HttpExecutor.getString(
                    buildEndpoint(ds) + "/" + encode(index) + "/_mapping",
                    ds.getUsername(), ds.getPlainPassword());
            JSONObject json = JSONUtil.parseObj(body);
            // mapping 结构: { "<index>": { "mappings": { "properties": {...} } } }
            JSONObject indexObj = json.getJSONObject(index);
            if (indexObj != null) {
                JSONObject mappings = indexObj.getJSONObject("mappings");
                if (mappings != null) {
                    JSONObject properties = mappings.getJSONObject("properties");
                    if (properties != null) {
                        for (String field : properties.keySet()) {
                            TableMeta meta = new TableMeta();
                            meta.setName(field);
                            meta.setType("FIELD");
                            tables.add(meta);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.warn("[{}] 扫描 mapping 失败: {}", getSourceType(), e.getMessage());
        }
        return tables;
    }

    @Override
    public PreviewData preview(DataSource ds, String schema, String table, int limit) {
        PreviewData data = new PreviewData();
        List<String> columns = new ArrayList<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        String index = StringUtils.hasText(schema) ? schema : ds.getDatabaseName();
        if (StringUtils.hasText(index)) {
            try {
                String body = HttpExecutor.getString(
                        buildEndpoint(ds) + "/" + encode(index) + "/_search?size=" + Math.max(1, limit),
                        ds.getUsername(), ds.getPlainPassword());
                JSONObject json = JSONUtil.parseObj(body);
                JSONObject hits = json.getJSONObject("hits");
                if (hits != null) {
                    JSONArray hitArr = hits.getJSONArray("hits");
                    if (hitArr != null) {
                        for (int i = 0; i < hitArr.size(); i++) {
                            JSONObject hit = hitArr.getJSONObject(i);
                            JSONObject source = hit.getJSONObject("_source");
                            if (source != null) {
                                if (columns.isEmpty()) {
                                    columns.addAll(source.keySet());
                                }
                                rows.add(new LinkedHashMap<>(source));
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("[{}] 预览数据失败: {}", getSourceType(), e.getMessage());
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
        try {
            String body = HttpExecutor.getString(buildEndpoint(ds) + "/_cluster/health",
                    ds.getUsername(), ds.getPlainPassword());
            JSONObject json = JSONUtil.parseObj(body);
            String state = json.getStr("status");
            boolean ok = "green".equalsIgnoreCase(state) || "yellow".equalsIgnoreCase(state);
            status.setHealthy(ok);
            status.setStatus(state == null ? "UNKNOWN" : state.toUpperCase());
            status.setMessage(json.getStr("cluster_name"));
        } catch (Exception e) {
            status.setHealthy(false);
            status.setStatus("DOWN");
            status.setMessage(e.getMessage());
        }
        status.setResponseTime(System.currentTimeMillis() - start);
        return status;
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.SEARCH_ENGINE;
    }

    protected static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
