package com.dataphub.etl.engine;

import com.dataphub.common.BusinessException;
import com.dataphub.datasource.entity.DataSource;
import com.dataphub.datasource.entity.DatasourceConfig;
import com.dataphub.datasource.service.DatasourceService;
import com.dataphub.datasource.service.DbConnectionTester;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * ETL 节点执行器
 * <p>
 * 封装与底层数据源的 JDBC 交互，提供 SOURCE 查询、SINK 批量写入、通用 SQL 执行三类能力。
 * 通过 {@link DatasourceService#getDetailById(Long)} 获取含明文密码的 {@link DataSource}，
 * 再适配为 {@link DatasourceConfig} 交给 {@link DbConnectionTester#getConnection} 建立连接。
 * <p>
 * 说明：项目中存在 {@code DataSource}(data_source 表) 与 {@code DatasourceConfig}(datasource_config 表)
 * 两套数据源模型，{@link DbConnectionTester} 基于 DatasourceConfig 工作，故此处做一次字段适配。
 *
 * @author DataHub
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EtlNodeExecutor {

    /** 查询超时时间（秒），5 分钟 */
    private static final int QUERY_TIMEOUT_SECONDS = 300;
    /** SINK 批量写入每批条数 */
    private static final int SINK_BATCH_SIZE = 500;

    private final DatasourceService datasourceService;
    private final DbConnectionTester dbConnectionTester;

    /**
     * 执行 SOURCE 节点查询，返回结果集（List<Map> 形式）
     *
     * @param datasourceId 数据源 ID
     * @param sql          查询 SQL
     * @return 查询结果行
     */
    public List<Map<String, Object>> executeSource(Long datasourceId, String sql) {
        DataSource ds = datasourceService.getDetailById(datasourceId);
        DatasourceConfig config = toDatasourceConfig(ds);
        try (Connection conn = dbConnectionTester.getConnection(config, ds.getPlainPassword())) {
            try (Statement stmt = conn.createStatement()) {
                stmt.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                try (ResultSet rs = stmt.executeQuery(sql)) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();
                    List<String> columns = new ArrayList<>(colCount);
                    for (int i = 1; i <= colCount; i++) {
                        columns.add(meta.getColumnLabel(i));
                    }
                    List<Map<String, Object>> rows = new ArrayList<>();
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= colCount; i++) {
                            row.put(columns.get(i - 1), rs.getObject(i));
                        }
                        rows.add(row);
                    }
                    log.info("SOURCE 节点执行完成: datasourceId={}, 返回行数={}", datasourceId, rows.size());
                    return rows;
                }
            }
        } catch (SQLException e) {
            throw new BusinessException("SOURCE 节点查询失败: " + e.getMessage(), e);
        }
    }

    /**
     * 执行 SINK 节点批量写入，将数据插入目标表
     *
     * @param datasourceId 目标数据源 ID
     * @param tableName    目标表名
     * @param data         待写入数据（每行一个 Map，key 为列名）
     * @return 实际写入行数
     */
    public int executeSink(Long datasourceId, String tableName, List<Map<String, Object>> data) {
        if (data == null || data.isEmpty()) {
            log.warn("SINK 节点无数据可写入: datasourceId={}, table={}", datasourceId, tableName);
            return 0;
        }
        DataSource ds = datasourceService.getDetailById(datasourceId);
        DatasourceConfig config = toDatasourceConfig(ds);
        // 以首行 key 的顺序作为列顺序
        List<String> columns = new ArrayList<>(data.get(0).keySet());
        for (String col : columns) {
            assertSafeIdentifier(col);
        }
        assertSafeIdentifier(tableName);

        String insertSql = buildInsertSql(tableName, columns);
        int total = 0;
        try (Connection conn = dbConnectionTester.getConnection(config, ds.getPlainPassword())) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                int batchCount = 0;
                for (Map<String, Object> row : data) {
                    for (int i = 0; i < columns.size(); i++) {
                        ps.setObject(i + 1, row.get(columns.get(i)));
                    }
                    ps.addBatch();
                    batchCount++;
                    if (batchCount % SINK_BATCH_SIZE == 0) {
                        total += sumBatch(ps.executeBatch());
                    }
                }
                if (batchCount % SINK_BATCH_SIZE != 0) {
                    total += sumBatch(ps.executeBatch());
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new BusinessException("SINK 节点写入失败: " + e.getMessage(), e);
        }
        log.info("SINK 节点执行完成: datasourceId={}, table={}, 写入行数={}", datasourceId, tableName, total);
        return total;
    }

    /**
     * 执行任意 SQL（用于 TRANSFORM/JOIN/FILTER 节点以 SQL 表达转换逻辑），返回影响行数
     *
     * @param datasourceId 数据源 ID
     * @param sql          待执行 SQL
     * @return 影响行数
     */
    public int executeSql(Long datasourceId, String sql) {
        DataSource ds = datasourceService.getDetailById(datasourceId);
        DatasourceConfig config = toDatasourceConfig(ds);
        try (Connection conn = dbConnectionTester.getConnection(config, ds.getPlainPassword())) {
            try (Statement stmt = conn.createStatement()) {
                stmt.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
                int affected = stmt.executeUpdate(sql);
                log.info("SQL 执行完成: datasourceId={}, 影响行数={}", datasourceId, affected);
                return affected;
            }
        } catch (SQLException e) {
            throw new BusinessException("SQL 执行失败: " + e.getMessage(), e);
        }
    }

    /**
     * 将 {@link DataSource} 适配为 {@link DatasourceConfig}，
     * 以复用 {@link DbConnectionTester#getConnection} 的连接建立逻辑
     */
    private DatasourceConfig toDatasourceConfig(DataSource ds) {
        DatasourceConfig config = new DatasourceConfig();
        config.setId(ds.getId());
        config.setDatasourceName(ds.getSourceName());
        // sourceType 取值与 dbType 一致（mysql/postgresql/clickhouse/oracle）
        config.setDbType(ds.getSourceType());
        config.setHost(ds.getHost());
        config.setPort(ds.getPort());
        config.setUsername(ds.getUsername());
        config.setDatabaseName(ds.getDatabaseName());
        config.setSchemaName(ds.getSchemaName());
        config.setStatus(ds.getStatus());
        return config;
    }

    /**
     * 构建 INSERT 语句
     */
    private String buildInsertSql(String tableName, List<String> columns) {
        StringBuilder sb = new StringBuilder();
        sb.append("INSERT INTO ").append(tableName).append(" (");
        sb.append(String.join(", ", columns));
        sb.append(") VALUES (");
        for (int i = 0; i < columns.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append("?");
        }
        sb.append(")");
        return sb.toString();
    }

    /**
     * 校验标识符（表名/列名）仅包含字母、数字、下划线，避免 SQL 注入
     */
    private void assertSafeIdentifier(String name) {
        if (name == null || !name.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            throw new BusinessException("非法的表名/列名: " + name);
        }
    }

    /**
     * 累加 executeBatch 返回的各条影响行数
     */
    private int sumBatch(int[] batchResult) {
        int sum = 0;
        for (int n : batchResult) {
            if (n > 0) {
                sum += n;
            }
        }
        return sum;
    }

}
