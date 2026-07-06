package com.dataphub.datasource.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dataphub.common.AesEncryptor;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.datasource.entity.DataSource;
import com.dataphub.datasource.mapper.DataSourceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DatasourceService {

    private final DataSourceMapper dataSourceMapper;

    public PageResult<DataSource> list(int pageNum, int pageSize, String keyword, String sourceType) {
        LambdaQueryWrapper<DataSource> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(DataSource::getSourceName, keyword);
        }
        if (StringUtils.hasText(sourceType)) {
            wrapper.eq(DataSource::getSourceType, sourceType);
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

    public boolean testConnection(DataSource dataSource) {
        String password = dataSource.getPlainPassword();
        if (password == null && dataSource.getId() != null) {
            DataSource existing = dataSourceMapper.selectById(dataSource.getId());
            if (existing != null && existing.getPassword() != null) {
                password = AesEncryptor.decrypt(existing.getPassword());
            }
        }

        String url = dataSource.getUrl();
        if (!StringUtils.hasText(url)) {
            url = buildUrl(dataSource);
        }

        String username = dataSource.getUsername();
        try {
            Class.forName(getDriverClassName(dataSource.getSourceType()));
            try (Connection ignored = DriverManager.getConnection(url, username, password)) {
                return true;
            }
        } catch (ClassNotFoundException | SQLException e) {
            log.warn("数据源连接测试失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.DATA_SOURCE_CONNECT_FAIL.getCode(),
                    "连接失败: " + e.getMessage());
        }
    }

    /**
     * 根据数据源 ID 获取 JDBC 连接（密码已解密）。
     * 调用方需自行使用 try-with-resources 关闭连接。
     *
     * @param id 数据源 ID
     * @return 已建立的 JDBC 连接
     */
    public Connection getConnection(Long id) {
        DataSource ds = getDetailById(id);
        String url = StringUtils.hasText(ds.getUrl()) ? ds.getUrl() : buildUrl(ds);
        String username = ds.getUsername();
        String password = ds.getPlainPassword();
        try {
            Class.forName(getDriverClassName(ds.getSourceType()));
            return DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException | SQLException e) {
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

    private String buildUrl(DataSource ds) {
        return switch (ds.getSourceType()) {
            case "postgresql" -> String.format("jdbc:postgresql://%s:%d/%s?useUnicode=true&characterEncoding=utf8",
                    ds.getHost(), ds.getPort(), ds.getDatabaseName());
            case "mysql" -> String.format("jdbc:mysql://%s:%d/%s?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai",
                    ds.getHost(), ds.getPort(), ds.getDatabaseName());
            case "oracle" -> String.format("jdbc:oracle:thin:@%s:%d:%s",
                    ds.getHost(), ds.getPort(), ds.getDatabaseName());
            case "clickhouse" -> String.format("jdbc:clickhouse://%s:%d/%s",
                    ds.getHost(), ds.getPort(), ds.getDatabaseName());
            default -> String.format("jdbc:%s://%s:%d/%s",
                    ds.getSourceType(), ds.getHost(), ds.getPort(), ds.getDatabaseName());
        };
    }

    private String getDriverClassName(String sourceType) {
        return switch (sourceType) {
            case "postgresql" -> "org.postgresql.Driver";
            case "mysql" -> "com.mysql.cj.jdbc.Driver";
            case "oracle" -> "oracle.jdbc.OracleDriver";
            case "clickhouse" -> "com.clickhouse.jdbc.ClickHouseDriver";
            default -> "org.postgresql.Driver";
        };
    }

}
