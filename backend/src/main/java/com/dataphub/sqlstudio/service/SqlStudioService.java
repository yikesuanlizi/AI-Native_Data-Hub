package com.dataphub.sqlstudio.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dataphub.common.AesEncryptor;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.common.TenantContext;
import com.dataphub.datasource.entity.DataSource;
import com.dataphub.datasource.mapper.DataSourceMapper;
import com.dataphub.sqlstudio.dto.SqlExecuteResult;
import com.dataphub.sqlstudio.entity.SqlHistory;
import com.dataphub.sqlstudio.mapper.SqlHistoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Slf4j
@Service
@RequiredArgsConstructor
public class SqlStudioService {

    private final DataSourceMapper dataSourceMapper;
    private final SqlHistoryMapper sqlHistoryMapper;

    /** 日志写入线程池：异步落库 SQL 执行历史，已挂载 TenantContextTaskDecorator 传递租户上下文 */
    @Autowired
    @Qualifier("logExecutor")
    private Executor logExecutor;

    public SqlExecuteResult execute(Long datasourceId, String sql, Integer limit) {
        DataSource ds = dataSourceMapper.selectById(datasourceId);
        if (ds == null) {
            throw new BusinessException(ResultCode.DATA_SOURCE_NOT_FOUND);
        }

        String password = AesEncryptor.decrypt(ds.getPassword());
        String sqlTrimmed = sql.trim();
        String sqlType = detectSqlType(sqlTrimmed);

        // 安全限制：只允许 SELECT/SHOW/DESCRIBE/EXPLAIN 查询，阻止 DDL/DML
        if (!isQueryAllowed(sqlType)) {
            SqlExecuteResult blocked = new SqlExecuteResult();
            blocked.setSuccess(false);
            blocked.setSqlType(sqlType);
            blocked.setErrorMessage("安全限制：SQL Studio 仅允许查询操作（SELECT/SHOW/DESCRIBE/EXPLAIN），不允许执行 DDL/DML 语句");
            blocked.setMessage("操作被拒绝");
            return blocked;
        }
        long startTime = System.currentTimeMillis();

        SqlExecuteResult result = new SqlExecuteResult();
        result.setSqlType(sqlType);

        SqlHistory history = new SqlHistory();
        history.setDatasourceId(datasourceId);
        history.setSqlContent(sqlTrimmed);
        history.setSqlType(sqlType);
        history.setUserId(TenantContext.getUserId());

        try (Connection conn = DriverManager.getConnection(ds.getUrl(), ds.getUsername(), password);
             Statement stmt = conn.createStatement()) {

            if (limit != null && limit > 0) {
                stmt.setMaxRows(limit);
            }
            // 查询超时 60 秒，防止慢查询无限阻塞（与 SqlExecuteServiceImpl 保持一致）
            stmt.setQueryTimeout(60);

            boolean hasResultSet = stmt.execute(sqlTrimmed);

            if (hasResultSet) {
                try (ResultSet rs = stmt.getResultSet()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();

                    List<String> columns = new ArrayList<>();
                    for (int i = 1; i <= columnCount; i++) {
                        columns.add(metaData.getColumnLabel(i));
                    }

                    List<Map<String, Object>> rows = new ArrayList<>();
                    int rowCount = 0;
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= columnCount; i++) {
                            row.put(metaData.getColumnLabel(i), rs.getObject(i));
                        }
                        rows.add(row);
                        rowCount++;
                        if (limit != null && limit > 0 && rowCount >= limit) {
                            break;
                        }
                    }

                    result.setColumns(columns);
                    result.setRows(rows);
                    result.setSuccess(true);
                    result.setAffectedRows((long) rowCount);
                    result.setMessage("查询成功，返回 " + rowCount + " 条记录");
                    history.setExecuteStatus(1);
                    history.setAffectedRows((long) rowCount);
                    history.setResultSummary("查询成功，返回" + rowCount + "条记录");
                }
            } else {
                int updateCount = stmt.getUpdateCount();
                result.setSuccess(true);
                result.setAffectedRows((long) updateCount);
                result.setMessage("执行成功，影响 " + updateCount + " 行");
                history.setExecuteStatus(1);
                history.setAffectedRows((long) updateCount);
                history.setResultSummary("执行成功，影响" + updateCount + "行");
            }

        } catch (SQLException e) {
            log.error("SQL执行失败: {}", e.getMessage());
            result.setSuccess(false);
            result.setErrorMessage(e.getMessage());
            result.setMessage("SQL执行失败: " + e.getMessage());
            history.setExecuteStatus(0);
            history.setErrorMessage(e.getMessage());
            throw new BusinessException(ResultCode.SQL_EXECUTE_FAIL.getCode(),
                    "SQL执行失败: " + e.getMessage());
        } finally {
            long executeTime = System.currentTimeMillis() - startTime;
            result.setExecuteTime(executeTime);
            history.setExecuteTime(executeTime);
            // 异步落库 SQL 执行历史（history 在主线程已构建完成），走 logExecutor 避免阻塞查询返回
            CompletableFuture.runAsync(() -> {
                try {
                    sqlHistoryMapper.insert(history);
                } catch (Exception ex) {
                    log.warn("保存SQL历史失败: {}", ex.getMessage());
                }
            }, logExecutor);
        }

        return result;
    }

    public PageResult<SqlHistory> history(int pageNum, int pageSize, Long datasourceId, String sqlType) {
        LambdaQueryWrapper<SqlHistory> wrapper = new LambdaQueryWrapper<>();
        if (datasourceId != null) {
            wrapper.eq(SqlHistory::getDatasourceId, datasourceId);
        }
        if (StringUtils.hasText(sqlType)) {
            wrapper.eq(SqlHistory::getSqlType, sqlType);
        }
        wrapper.eq(SqlHistory::getUserId, StpUtil.getLoginIdAsLong());
        wrapper.orderByDesc(SqlHistory::getCreateTime);

        Page<SqlHistory> page = sqlHistoryMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    public SqlHistory getHistory(Long id) {
        return sqlHistoryMapper.selectById(id);
    }

    public void deleteHistory(Long id) {
        sqlHistoryMapper.deleteById(id);
    }

    public List<Map<String, Object>> getTables(Long datasourceId, String schemaName) {
        DataSource ds = dataSourceMapper.selectById(datasourceId);
        if (ds == null) {
            throw new BusinessException(ResultCode.DATA_SOURCE_NOT_FOUND);
        }

        String password = AesEncryptor.decrypt(ds.getPassword());
        List<Map<String, Object>> tables = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(ds.getUrl(), ds.getUsername(), password)) {
            DatabaseMetaData metaData = conn.getMetaData();
            String schema = schemaName != null ? schemaName : ds.getSchemaName();
            try (ResultSet rs = metaData.getTables(ds.getDatabaseName(), schema, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    Map<String, Object> table = new LinkedHashMap<>();
                    table.put("tableName", rs.getString("TABLE_NAME"));
                    table.put("tableType", rs.getString("TABLE_TYPE"));
                    table.put("remarks", rs.getString("REMARKS"));
                    tables.add(table);
                }
            }
        } catch (SQLException e) {
            log.error("获取表列表失败: {}", e.getMessage());
            throw new BusinessException("获取表列表失败: " + e.getMessage());
        }

        return tables;
    }

    public List<Map<String, Object>> getColumns(Long datasourceId, String tableName, String schemaName) {
        DataSource ds = dataSourceMapper.selectById(datasourceId);
        if (ds == null) {
            throw new BusinessException(ResultCode.DATA_SOURCE_NOT_FOUND);
        }

        String password = AesEncryptor.decrypt(ds.getPassword());
        List<Map<String, Object>> columns = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(ds.getUrl(), ds.getUsername(), password)) {
            DatabaseMetaData metaData = conn.getMetaData();
            String schema = schemaName != null ? schemaName : ds.getSchemaName();
            try (ResultSet rs = metaData.getColumns(ds.getDatabaseName(), schema, tableName, "%")) {
                while (rs.next()) {
                    Map<String, Object> col = new LinkedHashMap<>();
                    col.put("columnName", rs.getString("COLUMN_NAME"));
                    col.put("dataType", rs.getString("TYPE_NAME"));
                    col.put("columnSize", rs.getInt("COLUMN_SIZE"));
                    col.put("nullable", rs.getInt("NULLABLE") == 1);
                    col.put("remarks", rs.getString("REMARKS"));
                    col.put("columnDefault", rs.getString("COLUMN_DEF"));
                    col.put("ordinalPosition", rs.getInt("ORDINAL_POSITION"));
                    columns.add(col);
                }
            }
        } catch (SQLException e) {
            log.error("获取列列表失败: {}", e.getMessage());
            throw new BusinessException("获取列列表失败: " + e.getMessage());
        }

        return columns;
    }

    private String detectSqlType(String sql) {
        String upper = sql.toUpperCase().trim();
        if (upper.startsWith("SELECT")) return "SELECT";
        if (upper.startsWith("INSERT")) return "INSERT";
        if (upper.startsWith("UPDATE")) return "UPDATE";
        if (upper.startsWith("DELETE")) return "DELETE";
        if (upper.startsWith("CREATE")) return "CREATE";
        if (upper.startsWith("ALTER")) return "ALTER";
        if (upper.startsWith("DROP")) return "DROP";
        if (upper.startsWith("TRUNCATE")) return "TRUNCATE";
        if (upper.startsWith("SHOW")) return "SHOW";
        if (upper.startsWith("DESC") || upper.startsWith("DESCRIBE")) return "DESCRIBE";
        if (upper.startsWith("EXPLAIN")) return "EXPLAIN";
        return "OTHER";
    }

    private boolean isQueryAllowed(String sqlType) {
        return "SELECT".equals(sqlType) || "SHOW".equals(sqlType)
                || "DESCRIBE".equals(sqlType) || "EXPLAIN".equals(sqlType);
    }

}
