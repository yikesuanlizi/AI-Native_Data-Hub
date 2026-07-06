package com.dataphub.bi.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.bi.entity.BiDataset;
import com.dataphub.bi.mapper.BiDatasetMapper;
import com.dataphub.bi.service.BiDatasetService;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.datasource.service.DatasourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * BI 数据集服务实现
 * <p>
 * Phase 4.6：{@link #preview(Long)} 实际执行 query_sql 返回前 N 行数据，
 * 不再仅返回 schema_json。预览行数默认 100，最大 500。
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BiDatasetServiceImpl extends ServiceImpl<BiDatasetMapper, BiDataset> implements BiDatasetService {

    /** 预览默认行数 */
    private static final int PREVIEW_DEFAULT_LIMIT = 100;
    /** 预览最大行数 */
    private static final int PREVIEW_MAX_LIMIT = 500;
    /** 查询超时时间（秒） */
    private static final int QUERY_TIMEOUT_SECONDS = 30;

    private final DatasourceService datasourceService;

    @Override
    public PageResult<BiDataset> list(int pageNum, int pageSize, String keyword, String datasetType, Long datasourceId) {
        LambdaQueryWrapper<BiDataset> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BiDataset::getDatasetName, keyword)
                    .or().like(BiDataset::getDatasetCode, keyword));
        }
        if (StringUtils.hasText(datasetType)) {
            wrapper.eq(BiDataset::getDatasetType, datasetType);
        }
        if (datasourceId != null) {
            wrapper.eq(BiDataset::getDatasourceId, datasourceId);
        }
        wrapper.orderByDesc(BiDataset::getCreateTime);

        Page<BiDataset> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public BiDataset getById(Long id) {
        BiDataset dataset = baseMapper.selectById(id);
        if (dataset == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数据集不存在");
        }
        return dataset;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(BiDataset dataset) {
        if (!StringUtils.hasText(dataset.getDatasetType())) {
            dataset.setDatasetType("SQL");
        }
        if (dataset.getCacheEnabled() == null) {
            dataset.setCacheEnabled(0);
        }
        baseMapper.insert(dataset);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(BiDataset dataset) {
        BiDataset existing = baseMapper.selectById(dataset.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数据集不存在");
        }
        baseMapper.updateById(dataset);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        BiDataset existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数据集不存在");
        }
        baseMapper.deleteById(id);
    }

    /**
     * 预览数据集数据
     * <p>
     * Phase 4.6 实现：实际通过 JDBC 执行 query_sql，返回前 N 行数据。
     * <ul>
     *   <li>预览行数默认 {@value #PREVIEW_DEFAULT_LIMIT}，最大 {@value #PREVIEW_MAX_LIMIT}</li>
     *   <li>查询超时 {@value #QUERY_TIMEOUT_SECONDS} 秒</li>
     *   <li>返回 JSON 字符串，结构：{"columns": [...], "rows": [...], "total": N}</li>
     * </ul>
     * 如果 query_sql 为空或数据源未配置，回退返回 schema_json。
     */
    @Override
    public String preview(Long id) {
        BiDataset dataset = getById(id);

        // 无 query_sql 或数据源时，回退返回 schema_json
        if (!StringUtils.hasText(dataset.getQuerySql())) {
            log.warn("数据集 query_sql 为空，回退返回 schema_json: datasetId={}", id);
            return dataset.getSchemaJson();
        }
        if (dataset.getDatasourceId() == null) {
            log.warn("数据集未关联数据源，回退返回 schema_json: datasetId={}", id);
            return dataset.getSchemaJson();
        }

        return executePreviewSql(id, dataset.getDatasourceId(), dataset.getQuerySql());
    }

    @Override
    public String getSchema(Long id) {
        BiDataset dataset = getById(id);
        return dataset.getSchemaJson();
    }

    /**
     * 通过 JDBC 执行预览 SQL
     * <p>
     * 包装 SELECT 为带 LIMIT 的子查询（避免污染原 SQL），
     * 仅对包含 SELECT 关键字的查询生效；非 SELECT 直接执行。
     */
    private String executePreviewSql(Long datasetId, Long datasourceId, String querySql) {
        String wrappedSql = wrapSelectWithLimit(querySql.trim().replaceAll(";+$", ""), PREVIEW_DEFAULT_LIMIT);

        Map<String, Object> result = new LinkedHashMap<>();
        long startMs = System.currentTimeMillis();

        try (Connection conn = datasourceService.getConnection(datasourceId);
             Statement stmt = conn.createStatement()) {
            stmt.setQueryTimeout(QUERY_TIMEOUT_SECONDS);

            try (ResultSet rs = stmt.executeQuery(wrappedSql)) {
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();

                // 收集列信息
                List<Map<String, Object>> columns = new ArrayList<>(colCount);
                for (int i = 1; i <= colCount; i++) {
                    Map<String, Object> col = new LinkedHashMap<>();
                    col.put("name", meta.getColumnLabel(i));
                    col.put("type", meta.getColumnTypeName(i));
                    col.put("className", meta.getColumnClassName(i));
                    columns.add(col);
                }

                // 收集行数据
                List<Map<String, Object>> rows = new ArrayList<>();
                while (rows.size() < PREVIEW_MAX_LIMIT && rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= colCount; i++) {
                        row.put(columns.get(i - 1).get("name").toString(), rs.getObject(i));
                    }
                    rows.add(row);
                }

                result.put("columns", columns);
                result.put("rows", rows);
                result.put("total", rows.size());
                result.put("truncated", rows.size() >= PREVIEW_DEFAULT_LIMIT);
            }
        } catch (SQLException e) {
            log.error("BI 数据集预览 SQL 执行失败: datasetId={}, datasourceId={}, sql={}",
                    datasetId, datasourceId, querySql, e);
            throw new BusinessException("数据集预览执行失败: " + e.getMessage());
        } catch (BusinessException e) {
            // 数据源连接失败等业务异常直接抛出
            throw new BusinessException("数据集预览失败（数据源连接异常）: " + e.getMessage());
        }

        result.put("costMs", System.currentTimeMillis() - startMs);
        return JSONUtil.toJsonStr(result);
    }

    /**
     * 包装 SELECT 为带 LIMIT 的子查询
     * <p>
     * 如果原 SQL 已包含 LIMIT，则不再包装。
     * 对 PostgreSQL / MySQL / ClickHouse 等支持 LIMIT 子句的方言有效。
     */
    private String wrapSelectWithLimit(String sql, int limit) {
        if (sql.toUpperCase().contains("LIMIT ")) {
            return sql;
        }
        return "SELECT * FROM (" + sql + ") AS _bi_preview LIMIT " + limit;
    }

}
