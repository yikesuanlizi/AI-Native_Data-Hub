package com.dataphub.datasource.connector.rdbms;

import com.dataphub.datasource.connector.*;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 关系型数据库 Connector 抽象基类
 * <p>
 * 通过 JDBC 实现通用的 schema/table/preview/health 逻辑，
 * 子类只需提供驱动类名、JDBC URL 构造方式以及差异化的 SQL 语句即可。
 *
 * @author DataHub
 */
@Slf4j
public abstract class AbstractRdbmsConnector implements DataSourceConnector {

    protected static final int CONNECT_TIMEOUT_SECONDS = 10;

    // ===================== 子类必须实现的元信息 =====================

    /** JDBC 驱动类名 */
    protected abstract String getDriverClassName();

    /** 默认端口 */
    protected abstract int getDefaultPort();

    /** 构建 JDBC URL */
    protected abstract String buildJdbcUrl(DataSource ds);

    // ===================== 子类可覆盖的 SQL 语句 =====================

    /** 列出 schema 的 SQL */
    protected String sqlListSchemas() {
        return "SELECT schema_name FROM information_schema.schemata ORDER BY schema_name";
    }

    /** 列出表的 SQL，参数为 schema 名 */
    protected String sqlListTables(String schema) {
        return "SELECT table_name, table_type, table_comment FROM information_schema.tables "
                + "WHERE table_schema = ? ORDER BY table_name";
    }

    /** 预览数据的 SQL */
    protected String sqlPreview(String schema, String table, int limit) {
        return "SELECT * FROM " + quoteSchemaTable(schema, table) + " LIMIT " + Math.max(1, limit);
    }

    /** 健康检查 SQL */
    protected String sqlHealth() {
        return "SELECT 1";
    }

    /** 引用 schema.table，子类可覆盖（Oracle 用双引号，SQL Server 用方括号） */
    protected String quoteSchemaTable(String schema, String table) {
        if (StringUtils.hasText(schema)) {
            return quoteIdentifier(schema) + "." + quoteIdentifier(table);
        }
        return quoteIdentifier(table);
    }

    protected String quoteIdentifier(String name) {
        return "\"" + name.replace("\"", "\"\"") + "\"";
    }

    // ===================== 通用 JDBC 逻辑 =====================

    @Override
    public ConnectorTestResult testConnection(DataSource ds) {
        long start = System.currentTimeMillis();
        ConnectorTestResult result = new ConnectorTestResult();
        try {
            Class.forName(getDriverClassName());
        } catch (ClassNotFoundException e) {
            result.setSuccess(false);
            result.setMessage("驱动未找到: " + getDriverClassName());
            result.setResponseTime(System.currentTimeMillis() - start);
            return result;
        }
        String url = resolveUrl(ds);
        String user = ds.getUsername();
        String password = ds.getPlainPassword();
        DriverManager.setLoginTimeout(CONNECT_TIMEOUT_SECONDS);
        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            boolean valid = conn.isValid(CONNECT_TIMEOUT_SECONDS);
            result.setSuccess(valid);
            result.setMessage(valid ? "连接成功" : "连接验证失败");
            result.setVersion(conn.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            log.warn("[{}] 连接测试失败: {}", getSourceType(), e.getMessage());
            result.setSuccess(false);
            result.setMessage("连接失败: " + e.getMessage());
        }
        result.setResponseTime(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public List<SchemaInfo> scanSchemas(DataSource ds) {
        List<SchemaInfo> schemas = new ArrayList<>();
        try (Connection conn = openConnection(ds);
             PreparedStatement ps = conn.prepareStatement(sqlListSchemas());
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                SchemaInfo info = new SchemaInfo();
                info.setName(rs.getString(1));
                schemas.add(info);
            }
        } catch (SQLException e) {
            log.warn("[{}] 扫描 schema 失败: {}", getSourceType(), e.getMessage());
            throw new RuntimeException("扫描 schema 失败: " + e.getMessage(), e);
        }
        return schemas;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        List<TableMeta> tables = new ArrayList<>();
        try (Connection conn = openConnection(ds);
             PreparedStatement ps = conn.prepareStatement(sqlListTables(schema))) {
            ps.setString(1, schema);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TableMeta meta = new TableMeta();
                    meta.setName(rs.getString("table_name"));
                    meta.setType(rs.getString("table_type"));
                    try {
                        meta.setComment(rs.getString("table_comment"));
                    } catch (SQLException ignored) {
                        // 某些数据库无 table_comment 列
                    }
                    tables.add(meta);
                }
            }
        } catch (SQLException e) {
            log.warn("[{}] 扫描表失败: {}", getSourceType(), e.getMessage());
            throw new RuntimeException("扫描表失败: " + e.getMessage(), e);
        }
        return tables;
    }

    @Override
    public PreviewData preview(DataSource ds, String schema, String table, int limit) {
        PreviewData data = new PreviewData();
        List<String> columns = new ArrayList<>();
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection conn = openConnection(ds);
             PreparedStatement ps = conn.prepareStatement(sqlPreview(schema, table, limit));
             ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
            for (int i = 1; i <= columnCount; i++) {
                columns.add(meta.getColumnLabel(i));
            }
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    row.put(columns.get(i - 1), rs.getObject(i));
                }
                rows.add(row);
            }
        } catch (SQLException e) {
            log.warn("[{}] 预览数据失败: {}", getSourceType(), e.getMessage());
            throw new RuntimeException("预览数据失败: " + e.getMessage(), e);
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
        try (Connection conn = openConnection(ds);
             PreparedStatement ps = conn.prepareStatement(sqlHealth());
             ResultSet rs = ps.executeQuery()) {
            boolean ok = rs.next();
            status.setHealthy(ok);
            status.setStatus(ok ? "UP" : "DOWN");
            status.setMessage(ok ? "健康" : "无响应");
        } catch (SQLException e) {
            status.setHealthy(false);
            status.setStatus("DOWN");
            status.setMessage(e.getMessage());
        }
        status.setResponseTime(System.currentTimeMillis() - start);
        return status;
    }

    // ===================== 工具方法 =====================

    protected Connection openConnection(DataSource ds) throws SQLException {
        try {
            Class.forName(getDriverClassName());
        } catch (ClassNotFoundException e) {
            throw new SQLException("驱动未找到: " + getDriverClassName(), e);
        }
        DriverManager.setLoginTimeout(CONNECT_TIMEOUT_SECONDS);
        return DriverManager.getConnection(resolveUrl(ds), ds.getUsername(), ds.getPlainPassword());
    }

    /**
     * 打开并返回 JDBC 连接（供 ETL / SQL 执行等场景使用）。
     * 调用方需自行使用 try-with-resources 关闭连接。
     */
    public Connection getConnection(DataSource ds) throws SQLException {
        return openConnection(ds);
    }

    protected String resolveUrl(DataSource ds) {
        if (StringUtils.hasText(ds.getUrl())) {
            return ds.getUrl();
        }
        return buildJdbcUrl(ds);
    }

    protected int resolvePort(DataSource ds) {
        if (ds.getPort() != null && ds.getPort() > 0) {
            return ds.getPort();
        }
        return getDefaultPort();
    }
}
