package com.dataphub.warehouse.engine;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.dataphub.common.BusinessException;
import com.dataphub.common.ResultCode;
import com.dataphub.datasource.entity.DataSource;
import com.dataphub.datasource.service.DatasourceService;
import com.dataphub.warehouse.entity.WhDdlHistory;
import com.dataphub.warehouse.entity.WhModel;
import com.dataphub.warehouse.entity.WhTable;
import com.dataphub.warehouse.mapper.WhModelMapper;
import com.dataphub.warehouse.mapper.WhTableMapper;
import com.dataphub.warehouse.service.WhDdlHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 数仓执行引擎：负责实际执行模型 DDL 与刷新表元数据。
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WhExecutionEngine {

    /** DDL 执行超时时间（秒），建表/重算可能较慢 */
    private static final int DDL_QUERY_TIMEOUT = 600;
    /** 元数据扫描查询超时时间（秒） */
    private static final int META_QUERY_TIMEOUT = 300;
    /** PostgreSQL 数据源类型标识 */
    private static final String SOURCE_TYPE_POSTGRESQL = "postgresql";
    /** PostgreSQL 默认 schema */
    private static final String DEFAULT_SCHEMA = "public";
    /** DDL 历史状态：运行中 */
    private static final String STATUS_RUNNING = "RUNNING";
    /** DDL 历史状态：成功 */
    private static final String STATUS_SUCCESS = "SUCCESS";
    /** DDL 历史状态：失败 */
    private static final String STATUS_FAILED = "FAILED";

    private final DatasourceService datasourceService;
    private final WhDdlHistoryService whDdlHistoryService;
    private final WhModelMapper whModelMapper;
    private final WhTableMapper whTableMapper;

    /**
     * 同步创建一条 RUNNING 状态的 DDL 历史记录并持久化。
     * <p>
     * 供异步触发场景使用：调用方先同步调用本方法拿到历史记录（让 HTTP 立即响应），
     * 再把 {@link #executeDdlAndUpdateHistory} 提交到异步线程池执行。
     *
     * @param modelId 数仓模型 ID
     * @return 已持久化的 RUNNING 状态 DDL 历史记录（含 historyId）
     */
    public WhDdlHistory createRunningHistory(Long modelId) {
        // 1. 查模型 → 校验存在
        WhModel model = whModelMapper.selectById(modelId);
        if (model == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓模型不存在");
        }
        // 2. 校验 build_sql 非空
        String buildSql = model.getBuildSql();
        if (!StringUtils.hasText(buildSql)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "模型未配置 build_sql，无法执行");
        }
        Long datasourceId = model.getDatasourceId();
        if (datasourceId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "模型未关联数据源，无法执行");
        }
        // 3. 创建 DDL 历史记录（初始 status=RUNNING，execute_time=now）
        WhDdlHistory history = new WhDdlHistory();
        history.setModelId(modelId);
        history.setTableName(model.getTargetTable());
        history.setDdlSql(buildSql);
        history.setExecuteStatus(STATUS_RUNNING);
        history.setExecuteTime(LocalDateTime.now());
        whDdlHistoryService.saveHistory(history);
        return history;
    }

    /**
     * 异步执行 DDL 并回写历史记录最终状态。
     * <p>
     * 供异步触发场景使用：调用方需先通过 {@link #createRunningHistory} 创建并持久化 RUNNING 历史记录，
     * 再把本方法提交到异步线程池。执行成功更新为 SUCCESS，抛异常则更新为 FAILED 并记录错误信息。
     * 本方法内部捕获所有异常（异步线程抛出的异常无法回传 HTTP，统一落库为 FAILED）。
     *
     * @param history 已存在的 RUNNING 状态历史记录（将被更新为最终状态）
     */
    public void executeDdlAndUpdateHistory(WhDdlHistory history) {
        Long modelId = history.getModelId();
        String buildSql = history.getDdlSql();
        try {
            // 1. 通过 modelId 反查模型获取 datasourceId，再解析数据源连接
            WhModel model = whModelMapper.selectById(modelId);
            if (model == null) {
                throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓模型不存在");
            }
            DataSource ds = datasourceService.getDetailById(model.getDatasourceId());
            // 2. 用 JDBC Statement 逐条执行 build_sql（支持分号分隔多条）
            String[] statements = splitSqlStatements(buildSql);
            try (Connection conn = openConnection(ds);
                 Statement stmt = conn.createStatement()) {
                stmt.setQueryTimeout(DDL_QUERY_TIMEOUT);
                for (String sql : statements) {
                    log.info("数仓模型 DDL 执行，modelId={}, table={}, sql={}",
                            modelId, history.getTableName(), sql);
                    stmt.execute(sql);
                }
            }
            // 3. 全部成功 → 更新 DDL 历史 status=SUCCESS
            history.setExecuteStatus(STATUS_SUCCESS);
            whDdlHistoryService.updateById(history);
            log.info("数仓模型 DDL 执行成功，modelId={}, table={}", modelId, history.getTableName());
        } catch (Exception e) {
            // 4. 失败 → 更新 DDL 历史 status=FAILED + error_message（异步线程异常不回传 HTTP，统一落库）
            log.error("数仓模型 DDL 执行失败，modelId={}, sql={}", modelId, buildSql, e);
            history.setExecuteStatus(STATUS_FAILED);
            history.setErrorMessage(e.getMessage());
            whDdlHistoryService.updateById(history);
        }
    }

    /**
     * 刷新数仓表元数据（仅支持 PostgreSQL）。
     * <p>
     * 通过 information_schema.columns 获取字段信息，通过 pg_class/pg_namespace 获取行数（reltuples 估计值）与表大小，
     * 更新 wh_table 的 column_json / row_count / table_size / last_refresh_time。
     * 刷新失败只记日志并仅落库 last_refresh_time，不抛异常。
     *
     * @param tableId 数仓表 ID
     */
    public void executeRefreshMetadata(Long tableId) {
        // 1. 查 WhTable → 获取 tableName
        WhTable table = whTableMapper.selectById(tableId);
        if (table == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数仓表不存在");
        }
        String tableName = table.getTableName();
        if (!StringUtils.hasText(tableName)) {
            log.warn("数仓表未配置表名，跳过元数据刷新，tableId={}", tableId);
            return;
        }
        // 通过 modelId 解析 datasourceId（WhTable 无 datasource_id 字段）
        Long datasourceId = resolveDatasourceId(table);
        if (datasourceId == null) {
            log.warn("数仓表未关联数据源，跳过元数据刷新，tableId={}", tableId);
            return;
        }
        // 2. 获取连接
        DataSource ds = datasourceService.getDetailById(datasourceId);

        // 仅支持 PostgreSQL（查 information_schema / pg_class）
        if (!SOURCE_TYPE_POSTGRESQL.equalsIgnoreCase(ds.getSourceType())) {
            log.warn("元数据刷新仅支持 PostgreSQL，当前数据源类型={}，跳过，tableId={}",
                    ds.getSourceType(), tableId);
            return;
        }

        WhTable update = new WhTable();
        update.setId(tableId);
        update.setLastRefreshTime(LocalDateTime.now());

        try (Connection conn = openConnection(ds)) {
            String schema = StringUtils.hasText(ds.getSchemaName()) ? ds.getSchemaName() : DEFAULT_SCHEMA;
            // 3. 查 information_schema.columns 获取字段信息，组装 column_json
            String columnJson = buildColumnJson(conn, schema, tableName);
            update.setColumnJson(columnJson);
            // 4. 查 pg_class/pg_namespace 获取行数和大致大小（PostgreSQL）
            fetchTableStats(conn, schema, tableName, update);
        } catch (SQLException e) {
            // 失败只更新刷新时间，不影响主流程
            log.error("刷新数仓表元数据失败，tableId={}, table={}", tableId, tableName, e);
            whTableMapper.updateById(update);
            return;
        }

        // 5. 更新 WhTable 的 column_json/row_count/table_size/last_refresh_time
        whTableMapper.updateById(update);
        log.info("数仓表元数据刷新完成，tableId={}, table={}, rowCount={}",
                tableId, tableName, update.getRowCount());
    }

    /**
     * 通过 modelId 查 WhModel 获取 datasource_id。
     */
    private Long resolveDatasourceId(WhTable table) {
        Long modelId = table.getModelId();
        if (modelId == null) {
            return null;
        }
        WhModel model = whModelMapper.selectById(modelId);
        return model != null ? model.getDatasourceId() : null;
    }

    /**
     * 查询 information_schema.columns 组装字段 JSON。
     * 结构：[{columnName, dataType, columnSize, nullable, remarks}, ...]
     */
    private String buildColumnJson(Connection conn, String schema, String tableName) throws SQLException {
        String sql = "SELECT column_name, data_type, character_maximum_length, numeric_precision, is_nullable " +
                "FROM information_schema.columns " +
                "WHERE table_schema = ? AND table_name = ? " +
                "ORDER BY ordinal_position";
        JSONArray columns = new JSONArray();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setQueryTimeout(META_QUERY_TIMEOUT);
            ps.setString(1, schema);
            ps.setString(2, tableName);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JSONObject col = new JSONObject();
                    col.set("columnName", rs.getString("column_name"));
                    col.set("dataType", rs.getString("data_type"));
                    // 优先取字符长度，其次取数值精度
                    Long size = toLong(rs.getObject("character_maximum_length"));
                    if (size == null) {
                        size = toLong(rs.getObject("numeric_precision"));
                    }
                    col.set("columnSize", size);
                    col.set("nullable", "YES".equalsIgnoreCase(rs.getString("is_nullable")));
                    col.set("remarks", null);
                    columns.add(col);
                }
            }
        }
        return columns.toString();
    }

    /**
     * 查询 pg_class/pg_namespace 获取行数（reltuples 估计值）与表大小。
     * reltuples 为 -1 表示从未 ANALYZE，此时置空。
     */
    private void fetchTableStats(Connection conn, String schema, String tableName, WhTable update) throws SQLException {
        String sql = "SELECT c.reltuples::bigint AS row_count, pg_total_relation_size(c.oid) AS table_size " +
                "FROM pg_class c " +
                "JOIN pg_namespace n ON c.relnamespace = n.oid " +
                "WHERE c.relname = ? AND n.nspname = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setQueryTimeout(META_QUERY_TIMEOUT);
            ps.setString(1, tableName);
            ps.setString(2, schema);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    long rowCount = rs.getLong("row_count");
                    update.setRowCount(rowCount >= 0 ? rowCount : null);
                    update.setTableSize(rs.getLong("table_size"));
                }
            }
        }
    }

    /**
     * 打开 JDBC 连接：加载驱动 + DriverManager.getConnection。
     * url 取自 DataSource.getUrl()，password 取自 DataSource.getPlainPassword()。
     */
    private Connection openConnection(DataSource ds) throws SQLException {
        String driverClassName = resolveDriverClassName(ds);
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException e) {
            throw new SQLException("无法加载 JDBC 驱动: " + driverClassName, e);
        }
        String url = ds.getUrl();
        if (!StringUtils.hasText(url)) {
            throw new SQLException("数据源未配置 JDBC URL，datasourceId=" + ds.getId());
        }
        return DriverManager.getConnection(url, ds.getUsername(), ds.getPlainPassword());
    }

    /**
     * 解析 JDBC 驱动类名：优先用数据源配置，其次按 sourceType 推导。
     */
    private String resolveDriverClassName(DataSource ds) {
        if (StringUtils.hasText(ds.getDriverClassName())) {
            return ds.getDriverClassName();
        }
        return switch (ds.getSourceType()) {
            case "postgresql" -> "org.postgresql.Driver";
            case "mysql" -> "com.mysql.cj.jdbc.Driver";
            case "oracle" -> "oracle.jdbc.OracleDriver";
            case "clickhouse" -> "com.clickhouse.jdbc.ClickHouseDriver";
            default -> "org.postgresql.Driver";
        };
    }

    /**
     * 按分号拆分多条 SQL（简单拆分，忽略空语句）。
     * 注意：不处理字符串字面量/PL-pgSQL 块内的分号，适用于常规 DDL。
     */
    private String[] splitSqlStatements(String buildSql) {
        String[] parts = buildSql.split(";");
        List<String> result = new ArrayList<>();
        for (String part : parts) {
            if (StringUtils.hasText(part)) {
                result.add(part.trim());
            }
        }
        return result.toArray(new String[0]);
    }

    /** 将 JDBC 数值对象安全转为 Long。 */
    private Long toLong(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return null;
    }

}
