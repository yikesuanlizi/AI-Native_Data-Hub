package com.dataphub.datasource.connector.knowledge;

import com.dataphub.datasource.connector.*;
import com.dataphub.datasource.connector.file.AbstractFileSystemConnector;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * 知识库 Connector
 * <p>
 * 支持本地路径或 HTTP/HTTPS URL，路径/URL 存在 url 或 databaseName 字段。
 *
 * @author DataHub
 */
@Slf4j
@Component
public class KnowledgeConnector extends AbstractFileSystemConnector {

    @Override
    public String getSourceType() {
        return "knowledge";
    }

    @Override
    public DataSourceCategory getCategory() {
        return DataSourceCategory.KNOWLEDGE_BASE;
    }

    private boolean isRemote(String path) {
        return path != null && (path.startsWith("http://") || path.startsWith("https://"));
    }

    @Override
    public ConnectorTestResult testConnection(DataSource ds) {
        long start = System.currentTimeMillis();
        ConnectorTestResult result = new ConnectorTestResult();
        String path = resolvePath(ds);
        if (!StringUtils.hasText(path)) {
            result.setSuccess(false);
            result.setMessage("未配置知识库路径");
            result.setResponseTime(System.currentTimeMillis() - start);
            return result;
        }
        if (isRemote(path)) {
            boolean ok = HttpExecutor.reachable(path, ds.getUsername(), ds.getPlainPassword());
            result.setSuccess(ok);
            result.setMessage(ok ? "知识库 URL 可达" : "知识库 URL 不可达");
        } else {
            ConnectorTestResult local = super.testConnection(ds);
            result.setSuccess(local.isSuccess());
            result.setMessage(local.getMessage());
        }
        result.setResponseTime(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        String path = resolvePath(ds);
        if (StringUtils.hasText(path) && isRemote(path)) {
            // 远程：返回单个占位条目
            List<TableMeta> tables = new ArrayList<>();
            TableMeta meta = new TableMeta();
            meta.setName(path);
            meta.setType("URL");
            tables.add(meta);
            return tables;
        }
        return super.scanTables(ds, schema);
    }

    @Override
    public PreviewData preview(DataSource ds, String schema, String table, int limit) {
        String path = resolvePath(ds);
        if (StringUtils.hasText(path) && isRemote(path)) {
            return previewRemote(ds, path, limit);
        }
        return super.preview(ds, schema, table, limit);
    }

    @Override
    public HealthStatus health(DataSource ds) {
        long start = System.currentTimeMillis();
        HealthStatus status = new HealthStatus();
        String path = resolvePath(ds);
        boolean ok;
        if (StringUtils.hasText(path) && isRemote(path)) {
            ok = HttpExecutor.reachable(path, ds.getUsername(), ds.getPlainPassword());
        } else {
            ok = StringUtils.hasText(path) && java.nio.file.Files.isReadable(java.nio.file.Paths.get(path));
        }
        status.setHealthy(ok);
        status.setStatus(ok ? "UP" : "DOWN");
        status.setMessage(ok ? "知识库可达" : "知识库不可达");
        status.setResponseTime(System.currentTimeMillis() - start);
        return status;
    }

    private PreviewData previewRemote(DataSource ds, String url, int limit) {
        PreviewData data = new PreviewData();
        List<String> columns = List.of("line_no", "content");
        List<java.util.Map<String, Object>> rows = new ArrayList<>();
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .GET();
            String user = ds.getUsername();
            String pwd = ds.getPlainPassword();
            if (StringUtils.hasText(user) && StringUtils.hasText(pwd)) {
                String token = java.util.Base64.getEncoder()
                        .encodeToString((user + ":" + pwd).getBytes(java.nio.charset.StandardCharsets.UTF_8));
                builder.header("Authorization", "Basic " + token);
            }
            HttpResponse<String> resp = HttpExecutor.client().send(builder.build(),
                    HttpResponse.BodyHandlers.ofString());
            String body = resp.body();
            if (body != null) {
                String[] lines = body.split("\\r?\\n");
                int idx = 1;
                for (int i = 0; i < Math.min(lines.length, Math.max(1, limit)); i++) {
                    java.util.Map<String, Object> row = new java.util.LinkedHashMap<>();
                    row.put("line_no", idx++);
                    row.put("content", lines[i]);
                    rows.add(row);
                }
            }
        } catch (Exception e) {
            log.warn("[knowledge] 远程预览失败: {}", e.getMessage());
        }
        data.setColumns(columns);
        data.setRows(rows);
        data.setTotal(rows.size());
        return data;
    }
}
