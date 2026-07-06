package com.dataphub.sqlstudio.service.impl;

import com.dataphub.common.BusinessException;
import com.dataphub.common.AesEncryptor;
import com.dataphub.datasource.entity.DatasourceConfig;
import com.dataphub.datasource.service.DatasourceConfigService;
import com.dataphub.datasource.service.DbConnectionTester;
import com.dataphub.sqlstudio.dto.SqlExecuteDTO;
import com.dataphub.sqlstudio.dto.SqlExecuteResultVO;
import com.dataphub.sqlstudio.entity.SqlHistory;
import com.dataphub.sqlstudio.service.SqlExecuteService;
import com.dataphub.sqlstudio.service.SqlHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SQL 执行服务实现
 * <p>
 * 行为：
 * - SELECT 默认限制 1000 行（可通过 dto.limit 覆盖，最大不超过 5000）
 * - 非 SELECT 返回影响行数
 * - 任何异常都会写入 sql_history
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SqlExecuteServiceImpl implements SqlExecuteService {

    private static final int DEFAULT_LIMIT = 1000;
    private static final int MAX_LIMIT = 5000;

    private final DatasourceConfigService datasourceConfigService;
    private final DbConnectionTester dbConnectionTester;
    private final SqlHistoryService sqlHistoryService;

    @Override
    public SqlExecuteResultVO execute(Long userId, SqlExecuteDTO dto) {
        DatasourceConfig config = datasourceConfigService.getByIdWithPassword(dto.getDatasourceId());
        String plainPwd = decryptPassword(config);

        // 识别 SQL 类型
        String sqlType = detectSqlType(dto.getSql());
        int limit = resolveLimit(dto.getLimit());

        long start = System.currentTimeMillis();
        SqlExecuteResultVO.SqlExecuteResultVOBuilder resultBuilder = SqlExecuteResultVO.builder()
                .sqlType(sqlType);

        SqlHistory history = new SqlHistory();
        history.setUserId(userId);
        history.setDatasourceId(dto.getDatasourceId());
        history.setDatabaseName(dto.getDbName());
        history.setSqlContent(dto.getSql());
        history.setSqlType(sqlType);

        try (Connection conn = dbConnectionTester.getConnection(config, plainPwd)) {
            // 切换 catalog/schema（如果指定）
            if (StringUtils.hasText(dto.getDbName())) {
                try {
                    conn.setCatalog(dto.getDbName());
                } catch (SQLException ignored) {
                    // 某些驱动不支持 setCatalog
                }
            }
            try (Statement stmt = conn.createStatement()) {
                stmt.setQueryTimeout(60);

                if ("SELECT".equalsIgnoreCase(sqlType)) {
                    // 包装为 limit 子句避免大数据量
                    String wrapped = wrapSelectWithLimit(dto.getSql().trim().replaceAll(";+$", ""), limit);
                    try (ResultSet rs = stmt.executeQuery(wrapped)) {
                        ResultSetMetaData meta = rs.getMetaData();
                        int colCount = meta.getColumnCount();
                        List<String> columns = new ArrayList<>(colCount);
                        for (int i = 1; i <= colCount; i++) {
                            columns.add(meta.getColumnLabel(i));
                        }
                        List<Map<String, Object>> rows = new ArrayList<>();
                        while (rows.size() < limit && rs.next()) {
                            Map<String, Object> row = new LinkedHashMap<>();
                            for (int i = 1; i <= colCount; i++) {
                                row.put(columns.get(i - 1), rs.getObject(i));
                            }
                            rows.add(row);
                        }
                        resultBuilder.columns(columns).rows(rows).affectRows(rows.size());
                    }
                } else {
                    int affected = stmt.executeUpdate(dto.getSql());
                    resultBuilder.affectRows(affected);
                }
            }
            long cost = System.currentTimeMillis() - start;
            resultBuilder.success(true).costMs(cost);

            history.setExecuteStatus(1);
            history.setExecuteTime(cost);
            history.setAffectedRows(resultBuilder.build().getAffectRows() == null ? 0L
                    : resultBuilder.build().getAffectRows().longValue());
        } catch (Exception e) {
            long cost = System.currentTimeMillis() - start;
            log.warn("SQL 执行失败: datasourceId={}, sql={}, error={}", dto.getDatasourceId(), dto.getSql(), e.getMessage());
            resultBuilder.success(false).costMs(cost).errorMsg(e.getMessage());

            history.setExecuteStatus(0);
            history.setExecuteTime(cost);
            history.setErrorMessage(e.getMessage());
        }

        // 异步写入历史（这里同步写入，简单可靠）
        try {
            sqlHistoryService.save(history);
        } catch (Exception ex) {
            log.error("保存 SQL 执行历史失败", ex);
        }

        return resultBuilder.build();
    }

    /**
     * 解密数据源密码
     */
    private String decryptPassword(DatasourceConfig config) {
        if (!StringUtils.hasText(config.getPassword())) {
            return null;
        }
        try {
            return AesEncryptor.decrypt(config.getPassword());
        } catch (Exception e) {
            throw new BusinessException("数据源密码解密失败", e);
        }
    }

    /**
     * 识别 SQL 类型（取首个关键字）
     */
    private String detectSqlType(String sql) {
        if (!StringUtils.hasText(sql)) {
            throw new BusinessException("SQL 不能为空");
        }
        String trimmed = sql.trim().toUpperCase();
        if (trimmed.startsWith("SELECT") || trimmed.startsWith("WITH") || trimmed.startsWith("SHOW")) {
            return "SELECT";
        }
        if (trimmed.startsWith("INSERT")) return "INSERT";
        if (trimmed.startsWith("UPDATE")) return "UPDATE";
        if (trimmed.startsWith("DELETE")) return "DELETE";
        if (trimmed.startsWith("CREATE") || trimmed.startsWith("ALTER") || trimmed.startsWith("DROP") || trimmed.startsWith("TRUNCATE")) {
            return "DDL";
        }
        return "OTHER";
    }

    /**
     * 解析行数限制
     */
    private int resolveLimit(Integer limit) {
        if (limit == null || limit <= 0) return DEFAULT_LIMIT;
        return Math.min(limit, MAX_LIMIT);
    }

    /**
     * 包装 SELECT 为带 limit 的子查询（避免污染原 SQL）
     * 仅对 PostgreSQL / MySQL 等支持 LIMIT 的方言有效；ClickHouse 也支持
     */
    private String wrapSelectWithLimit(String sql, int limit) {
        // 如果已经有 LIMIT 关键字，则不再包装
        if (sql.toUpperCase().contains("LIMIT ")) {
            return sql;
        }
        return "SELECT * FROM (" + sql + ") AS _datahub_inner LIMIT " + limit;
    }
}
