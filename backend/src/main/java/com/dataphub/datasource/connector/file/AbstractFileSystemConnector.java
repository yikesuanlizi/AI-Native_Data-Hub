package com.dataphub.datasource.connector.file;

import com.dataphub.datasource.connector.*;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * 本地文件系统 Connector 抽象基类
 * <p>
 * 字段映射：
 * <ul>
 *   <li>url / databaseName = 文件或目录路径</li>
 * </ul>
 *
 * @author DataHub
 */
@Slf4j
public abstract class AbstractFileSystemConnector implements DataSourceConnector {

    /** 解析路径：优先 url，其次 databaseName */
    protected String resolvePath(DataSource ds) {
        if (StringUtils.hasText(ds.getUrl())) {
            return ds.getUrl();
        }
        return ds.getDatabaseName();
    }

    @Override
    public ConnectorTestResult testConnection(DataSource ds) {
        long start = System.currentTimeMillis();
        ConnectorTestResult result = new ConnectorTestResult();
        String path = resolvePath(ds);
        if (!StringUtils.hasText(path)) {
            result.setSuccess(false);
            result.setMessage("未配置文件路径");
        } else {
            Path p = Paths.get(path);
            boolean exists = Files.exists(p);
            result.setSuccess(exists);
            result.setMessage(exists ? "路径存在" : "路径不存在: " + path);
        }
        result.setResponseTime(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public List<SchemaInfo> scanSchemas(DataSource ds) {
        List<SchemaInfo> schemas = new ArrayList<>();
        SchemaInfo info = new SchemaInfo();
        info.setName("default");
        info.setComment("文件系统 default schema");
        schemas.add(info);
        return schemas;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        List<TableMeta> tables = new ArrayList<>();
        String path = resolvePath(ds);
        if (!StringUtils.hasText(path)) return tables;
        Path p = Paths.get(path);
        if (!Files.exists(p)) return tables;
        if (Files.isDirectory(p)) {
            try (Stream<Path> stream = Files.list(p)) {
                stream.forEach(child -> {
                    TableMeta meta = new TableMeta();
                    meta.setName(child.getFileName().toString());
                    meta.setType(Files.isDirectory(child) ? "DIRECTORY" : "FILE");
                    try {
                        meta.setDataSize(Files.size(child));
                        meta.setLastModified(Files.getLastModifiedTime(child).toString());
                    } catch (IOException ignored) {
                    }
                    tables.add(meta);
                });
            } catch (IOException e) {
                log.warn("[{}] 列举目录失败: {}", getSourceType(), e.getMessage());
            }
        } else {
            // 路径本身就是单个文件
            TableMeta meta = new TableMeta();
            meta.setName(p.getFileName().toString());
            meta.setType("FILE");
            try {
                meta.setDataSize(Files.size(p));
                meta.setLastModified(Files.getLastModifiedTime(p).toString());
            } catch (IOException ignored) {
            }
            tables.add(meta);
        }
        return tables;
    }

    @Override
    public PreviewData preview(DataSource ds, String schema, String table, int limit) {
        PreviewData data = new PreviewData();
        List<String> columns = List.of("line_no", "content");
        List<Map<String, Object>> rows = new ArrayList<>();
        Path target = resolveTargetPath(ds, table);
        if (target != null && Files.isRegularFile(target)) {
            try (Stream<String> lines = Files.lines(target)) {
                int[] idx = {1};
                lines.limit(Math.max(1, limit)).forEach(line -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("line_no", idx[0]++);
                    row.put("content", line);
                    rows.add(row);
                });
            } catch (IOException e) {
                log.warn("[{}] 读取文件失败: {}", getSourceType(), e.getMessage());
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
        String path = resolvePath(ds);
        boolean ok = StringUtils.hasText(path) && Files.isReadable(Paths.get(path));
        status.setHealthy(ok);
        status.setStatus(ok ? "UP" : "DOWN");
        status.setMessage(ok ? "路径可读" : "路径不可读");
        status.setResponseTime(System.currentTimeMillis() - start);
        return status;
    }

    /** 根据 table 参数定位具体文件路径 */
    protected Path resolveTargetPath(DataSource ds, String table) {
        String base = resolvePath(ds);
        if (!StringUtils.hasText(base)) return null;
        Path basePath = Paths.get(base);
        if (StringUtils.hasText(table)) {
            // 若 base 是目录，则拼上 table；否则 table 就是文件名本身
            if (Files.isDirectory(basePath)) {
                return basePath.resolve(table);
            }
        }
        return basePath;
    }
}
