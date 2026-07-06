package com.dataphub.datasource.service;

import com.dataphub.common.BusinessException;
import com.dataphub.datasource.dto.TestResultVO;
import com.dataphub.datasource.entity.DatasourceConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库连接测试器
 * <p>
 * 通过 JDBC DriverManager 测试连接，支持 mysql/postgresql/clickhouse/oracle/sqlserver
 *
 * @author DataHub
 */
@Slf4j
@Service
public class DbConnectionTester {

    private static final int CONNECT_TIMEOUT_SECONDS = 10;

    /**
     * 测试连接
     */
    public TestResultVO test(DatasourceConfig config, String decryptedPassword) {
        long start = System.currentTimeMillis();
        String url = buildJdbcUrl(config);
        Properties props = new Properties();
        if (config.getUsername() != null) {
            props.setProperty("user", config.getUsername());
        }
        if (decryptedPassword != null) {
            props.setProperty("password", decryptedPassword);
        }
        // 登录超时
        DriverManager.setLoginTimeout(CONNECT_TIMEOUT_SECONDS);

        try (Connection conn = DriverManager.getConnection(url, props)) {
            boolean valid = conn.isValid(CONNECT_TIMEOUT_SECONDS);
            long cost = System.currentTimeMillis() - start;
            return TestResultVO.builder()
                    .success(valid)
                    .message(valid ? "连接成功" : "连接验证失败")
                    .costMs(cost)
                    .build();
        } catch (SQLException e) {
            log.warn("数据源连接测试失败: datasource={}, error={}", config.getDatasourceName(), e.getMessage());
            return TestResultVO.builder()
                    .success(false)
                    .message("连接失败: " + e.getMessage())
                    .costMs(System.currentTimeMillis() - start)
                    .build();
        }
    }

    /**
     * 构建并返回一个可用的 JDBC 连接（供 SQL 执行 / 元数据扫描使用）
     */
    public Connection getConnection(DatasourceConfig config, String decryptedPassword) {
        String url = buildJdbcUrl(config);
        Properties props = new Properties();
        if (config.getUsername() != null) {
            props.setProperty("user", config.getUsername());
        }
        if (decryptedPassword != null) {
            props.setProperty("password", decryptedPassword);
        }
        DriverManager.setLoginTimeout(CONNECT_TIMEOUT_SECONDS);
        try {
            return DriverManager.getConnection(url, props);
        } catch (SQLException e) {
            throw new BusinessException("获取数据库连接失败: " + e.getMessage(), e);
        }
    }

    /**
     * 根据 dbType 构建 JDBC URL
     */
    public String buildJdbcUrl(DatasourceConfig config) {
        String dbType = config.getDbType() == null ? "" : config.getDbType().toLowerCase();
        String host = config.getHost() == null ? "localhost" : config.getHost();
        int port = config.getPort() == null ? defaultPort(dbType) : config.getPort();
        String dbName = config.getDatabaseName() == null ? "" : config.getDatabaseName();

        return switch (dbType) {
            case "mysql" -> String.format("jdbc:mysql://%s:%d/%s?useSSL=false&serverTimezone=UTC&characterEncoding=utf8", host, port, dbName);
            case "postgresql" -> String.format("jdbc:postgresql://%s:%d/%s", host, port, dbName);
            case "clickhouse" -> String.format("jdbc:ch://%s:%d/%s", host, port, dbName);
            case "oracle" -> String.format("jdbc:oracle:thin:@%s:%d:%s", host, port, dbName);
            case "sqlserver" -> String.format("jdbc:sqlserver://%s:%d;databaseName=%s", host, port, dbName);
            default -> throw new BusinessException("不支持的数据库类型: " + dbType);
        };
    }

    private int defaultPort(String dbType) {
        return switch (dbType) {
            case "mysql" -> 3306;
            case "postgresql" -> 5432;
            case "clickhouse" -> 8123;
            case "oracle" -> 1521;
            case "sqlserver" -> 1433;
            default -> 0;
        };
    }
}
