package com.dataphub.datasource.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dataphub.common.AesEncryptor;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.datasource.connector.*;
import com.dataphub.datasource.connector.rdbms.AbstractRdbmsConnector;
import com.dataphub.datasource.entity.DataSource;
import com.dataphub.datasource.mapper.DataSourceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class DatasourceService {

    private final DataSourceMapper dataSourceMapper;
    private final ConnectorRegistry connectorRegistry;

    public PageResult<DataSource> list(int pageNum, int pageSize, String keyword, String sourceType, String category, Integer status) {
        LambdaQueryWrapper<DataSource> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(DataSource::getSourceName, keyword)
                    .or().like(DataSource::getHost, keyword)
                    .or().like(DataSource::getDatabaseName, keyword));
        }
        if (StringUtils.hasText(sourceType)) {
            wrapper.eq(DataSource::getSourceType, sourceType);
        }
        if (StringUtils.hasText(category)) {
            try {
                DataSourceCategory cat = DataSourceCategory.valueOf(category);
                List<String> types = connectorRegistry.getTypesByCategory(cat);
                if (!types.isEmpty()) {
                    wrapper.in(DataSource::getSourceType, types);
                } else {
                    wrapper.eq(DataSource::getSourceType, "_____not_exist_____");
                }
            } catch (IllegalArgumentException e) {
                wrapper.eq(DataSource::getSourceType, "_____not_exist_____");
            }
        }
        if (status != null) {
            wrapper.eq(DataSource::getStatus, status);
        }
        wrapper.orderByDesc(DataSource::getCreateTime);

        Page<DataSource> page = dataSourceMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        List<DataSource> records = page.getRecords();
        records.forEach(ds -> ds.setPassword(null));

        return PageResult.of(records, page.getTotal(), pageNum, pageSize);
    }

    public DataSource getById(Long id) {
        DataSource ds = dataSourceMapper.selectById(id);
        if (ds == null) {
            throw new BusinessException(ResultCode.DATA_SOURCE_NOT_FOUND);
        }
        ds.setPassword(null);
        return ds;
    }

    public DataSource getDetailById(Long id) {
        DataSource ds = dataSourceMapper.selectById(id);
        if (ds == null) {
            throw new BusinessException(ResultCode.DATA_SOURCE_NOT_FOUND);
        }
        if (ds.getPassword() != null && !ds.getPassword().isEmpty()) {
            ds.setPlainPassword(AesEncryptor.decrypt(ds.getPassword()));
        }
        return ds;
    }

    public void create(DataSource dataSource) {
        if (dataSource.getPlainPassword() != null && !dataSource.getPlainPassword().isEmpty()) {
            dataSource.setPassword(AesEncryptor.encrypt(dataSource.getPlainPassword()));
        }
        if (!StringUtils.hasText(dataSource.getUrl())) {
            dataSource.setUrl(buildUrl(dataSource));
        }
        dataSourceMapper.insert(dataSource);
    }

    public void update(DataSource dataSource) {
        DataSource existing = dataSourceMapper.selectById(dataSource.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.DATA_SOURCE_NOT_FOUND);
        }
        if (dataSource.getPlainPassword() != null && !dataSource.getPlainPassword().isEmpty()) {
            dataSource.setPassword(AesEncryptor.encrypt(dataSource.getPlainPassword()));
        }
        if (!StringUtils.hasText(dataSource.getUrl())) {
            dataSource.setUrl(buildUrl(dataSource));
        }
        dataSourceMapper.updateById(dataSource);
    }

    public void delete(Long id) {
        DataSource existing = dataSourceMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.DATA_SOURCE_NOT_FOUND);
        }
        dataSourceMapper.deleteById(id);
    }

    /**
     * 测试连接 — 通过 ConnectorRegistry 路由到具体 Connector。
     */
    public boolean testConnection(DataSource dataSource) {
        // 补全密码（前端可能只传 id）
        resolvePasswordFromExisting(dataSource);
        DataSourceConnector connector = getConnectorOrThrow(dataSource.getSourceType());
        ConnectorTestResult result = connector.testConnection(dataSource);
        if (!result.isSuccess()) {
            throw new BusinessException(ResultCode.DATA_SOURCE_CONNECT_FAIL.getCode(), result.getMessage());
        }
        return result.isSuccess();
    }

    /**
     * 根据数据源 ID 获取 JDBC 连接（密码已解密）。
     * 仅关系型数据库 Connector 支持此能力。调用方需自行使用 try-with-resources 关闭连接。
     *
     * @param id 数据源 ID
     * @return 已建立的 JDBC 连接
     */
    public Connection getConnection(Long id) {
        DataSource ds = getDetailById(id);
        DataSourceConnector connector = getConnectorOrThrow(ds.getSourceType());
        if (!(connector instanceof AbstractRdbmsConnector rdbmsConnector)) {
            throw new BusinessException("非关系型数据源，无法获取 JDBC 连接: " + ds.getSourceType());
        }
        try {
            return rdbmsConnector.getConnection(ds);
        } catch (SQLException e) {
            log.warn("获取数据源连接失败，datasourceId={}, msg={}", id, e.getMessage());
            throw new BusinessException(ResultCode.DATA_SOURCE_CONNECT_FAIL.getCode(),
                    "连接失败: " + e.getMessage());
        }
    }

    public List<DataSource> listAll() {
        LambdaQueryWrapper<DataSource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DataSource::getStatus, 1);
        wrapper.orderByAsc(DataSource::getSourceName);
        List<DataSource> list = dataSourceMapper.selectList(wrapper);
        list.forEach(ds -> ds.setPassword(null));
        return list;
    }

    // ===================== Connector 路由方法 =====================

    /** 获取 10 大分类及其支持的 sourceType 列表 */
    public Map<DataSourceCategory, List<String>> getCategoryMapping() {
        return connectorRegistry.getCategoryMapping();
    }

    /** 获取所有支持的 sourceType 集合 */
    public Set<String> getSupportedTypes() {
        return connectorRegistry.getSupportedTypes();
    }

    /** 扫描 Schema / 数据库列表 */
    public List<SchemaInfo> scanSchemas(Long id) {
        DataSource ds = getDetailById(id);
        DataSourceConnector connector = getConnectorOrThrow(ds.getSourceType());
        return connector.scanSchemas(ds);
    }

    /** 扫描表 / 集合 / 索引列表 */
    public List<TableMeta> scanTables(Long id, String schema) {
        DataSource ds = getDetailById(id);
        DataSourceConnector connector = getConnectorOrThrow(ds.getSourceType());
        return connector.scanTables(ds, schema);
    }

    /** 预览数据 */
    public PreviewData preview(Long id, String schema, String table, int limit) {
        DataSource ds = getDetailById(id);
        DataSourceConnector connector = getConnectorOrThrow(ds.getSourceType());
        return connector.preview(ds, schema, table, limit);
    }

    /** 健康检查 */
    public HealthStatus health(Long id) {
        DataSource ds = getDetailById(id);
        DataSourceConnector connector = getConnectorOrThrow(ds.getSourceType());
        return connector.health(ds);
    }

    // ===================== 私有辅助方法 =====================

    private DataSourceConnector getConnectorOrThrow(String sourceType) {
        DataSourceConnector connector = connectorRegistry.getConnector(sourceType);
        if (connector == null) {
            throw new BusinessException("不支持的数据源类型: " + sourceType);
        }
        return connector;
    }

    /**
     * 若前端只传了 id（未传密码），从数据库补全明文密码。
     */
    private void resolvePasswordFromExisting(DataSource dataSource) {
        if (dataSource.getPlainPassword() == null && dataSource.getId() != null) {
            DataSource existing = dataSourceMapper.selectById(dataSource.getId());
            if (existing != null && existing.getPassword() != null) {
                dataSource.setPlainPassword(AesEncryptor.decrypt(existing.getPassword()));
            }
        }
    }

    /**
     * 创建/更新时若未指定 url，则按 sourceType 构建默认 JDBC URL。
     * 仅对关系型数据库有意义，其他类型保留为空。
     */
    private String buildUrl(DataSource ds) {
        return switch (ds.getSourceType() == null ? "" : ds.getSourceType()) {
            case "postgresql" -> String.format("jdbc:postgresql://%s:%d/%s?useUnicode=true&characterEncoding=utf8",
                    ds.getHost(), ds.getPort(), ds.getDatabaseName());
            case "mysql" -> String.format("jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai",
                    ds.getHost(), ds.getPort(), ds.getDatabaseName());
            case "oracle" -> String.format("jdbc:oracle:thin:@%s:%d:%s",
                    ds.getHost(), ds.getPort(), ds.getDatabaseName());
            case "clickhouse" -> String.format("jdbc:clickhouse://%s:%d/%s",
                    ds.getHost(), ds.getPort(), ds.getDatabaseName());
            case "sqlserver" -> String.format("jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=false",
                    ds.getHost(), ds.getPort(), ds.getDatabaseName());
            default -> null;
        };
    }
}
