package com.dataphub.metadata.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.toolkit.Db;
import com.dataphub.common.AesEncryptor;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.datasource.entity.DataSource;
import com.dataphub.datasource.mapper.DataSourceMapper;
import com.dataphub.metadata.entity.MetaColumn;
import com.dataphub.metadata.entity.MetaTable;
import com.dataphub.metadata.mapper.MetaColumnMapper;
import com.dataphub.metadata.mapper.MetaTableMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetadataService {

    private final DataSourceMapper dataSourceMapper;
    private final MetaTableMapper metaTableMapper;
    private final MetaColumnMapper metaColumnMapper;

    public PageResult<MetaTable> listTables(int pageNum, int pageSize, Long datasourceId, String keyword) {
        LambdaQueryWrapper<MetaTable> wrapper = new LambdaQueryWrapper<>();
        if (datasourceId != null) {
            wrapper.eq(MetaTable::getDatasourceId, datasourceId);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(MetaTable::getTableName, keyword)
                    .or().like(MetaTable::getTableComment, keyword));
        }
        wrapper.orderByAsc(MetaTable::getTableName);

        Page<MetaTable> page = metaTableMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    public MetaTable getTable(Long id) {
        MetaTable table = metaTableMapper.selectById(id);
        if (table == null) {
            throw new BusinessException("表元数据不存在");
        }
        return table;
    }

    public List<MetaColumn> listColumns(Long tableId) {
        LambdaQueryWrapper<MetaColumn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MetaColumn::getTableId, tableId);
        wrapper.orderByAsc(MetaColumn::getOrdinalPosition);
        return metaColumnMapper.selectList(wrapper);
    }

    public List<MetaColumn> listColumnsByTable(Long datasourceId, String tableName) {
        LambdaQueryWrapper<MetaColumn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MetaColumn::getDatasourceId, datasourceId);
        wrapper.eq(MetaColumn::getTableName, tableName);
        wrapper.orderByAsc(MetaColumn::getOrdinalPosition);
        return metaColumnMapper.selectList(wrapper);
    }

    /**
     * 全量同步数据源元数据（异步执行，走 engineExecutor 线程池）。
     * <p>
     * 注意：
     * 1. 该方法被 MetadataController 直接调用（外部 Bean），@Async 可正常生效；
     *    不要在本类内部直接调用，否则自调用会导致 @Async 失效。
     * 2. 表/字段写入改为批量提交（Db.saveBatch），避免逐行 insert 阻塞。
     * 3. DatabaseMetaData.getTables/getColumns/getPrimaryKeys 属于 JDBC 元数据查询，
     *    DatabaseMetaData 接口未提供 setQueryTimeout，无法为其设置查询超时；
     *    Connection 也没有 setQueryTimeout（仅 Statement 有），故此处不强制设置。
     */
    @Async("engineExecutor")
    public CompletableFuture<Void> syncMetadata(Long datasourceId) {
        DataSource ds = dataSourceMapper.selectById(datasourceId);
        if (ds == null) {
            throw new BusinessException(ResultCode.DATA_SOURCE_NOT_FOUND);
        }

        String password = AesEncryptor.decrypt(ds.getPassword());
        try (Connection conn = DriverManager.getConnection(ds.getUrl(), ds.getUsername(), password)) {
            DatabaseMetaData metaData = conn.getMetaData();
            String schema = ds.getSchemaName();
            String catalog = ds.getDatabaseName();

            // 1. 删除旧元数据（先删字段，再删表）
            LambdaQueryWrapper<MetaTable> delWrapper = new LambdaQueryWrapper<>();
            delWrapper.eq(MetaTable::getDatasourceId, datasourceId);
            List<MetaTable> oldTables = metaTableMapper.selectList(delWrapper);
            for (MetaTable old : oldTables) {
                LambdaQueryWrapper<MetaColumn> colWrapper = new LambdaQueryWrapper<>();
                colWrapper.eq(MetaColumn::getTableId, old.getId());
                metaColumnMapper.delete(colWrapper);
            }
            metaTableMapper.delete(delWrapper);

            // 2. 扫描表
            List<MetaTable> tablesToSave = new ArrayList<>();
            try (ResultSet rs = metaData.getTables(catalog, schema, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    MetaTable table = new MetaTable();
                    table.setDatasourceId(datasourceId);
                    table.setTableName(rs.getString("TABLE_NAME"));
                    table.setTableComment(rs.getString("REMARKS"));
                    table.setTableType(rs.getString("TABLE_TYPE"));
                    table.setSchemaName(schema);
                    table.setDatabaseName(catalog);
                    table.setSyncStatus(1);
                    table.setRowCount(0);
                    table.setTableSize(0L);
                    tablesToSave.add(table);
                }
            }

            // 3. 批量保存表（主键 ASSIGN_ID，saveBatch 后 id 已生成回填到实体）
            if (!tablesToSave.isEmpty()) {
                Db.saveBatch(tablesToSave);
            }

            // 4. 扫描字段并标记主键，统一收集后批量写入
            List<MetaColumn> columnsToSave = new ArrayList<>();
            for (MetaTable table : tablesToSave) {
                List<MetaColumn> tableColumns = new ArrayList<>();
                try (ResultSet rs = metaData.getColumns(catalog, schema, table.getTableName(), "%")) {
                    while (rs.next()) {
                        MetaColumn col = new MetaColumn();
                        col.setDatasourceId(datasourceId);
                        col.setTableId(table.getId());
                        col.setTableName(table.getTableName());
                        col.setColumnName(rs.getString("COLUMN_NAME"));
                        col.setColumnComment(rs.getString("REMARKS"));
                        col.setDataType(rs.getString("DATA_TYPE"));
                        col.setColumnType(rs.getString("TYPE_NAME"));
                        col.setColumnSize(rs.getInt("COLUMN_SIZE"));
                        col.setDecimalDigits(rs.getInt("DECIMAL_DIGITS"));
                        col.setNullable(rs.getInt("NULLABLE"));
                        col.setDefaultValue(rs.getString("COLUMN_DEF"));
                        col.setOrdinalPosition(rs.getInt("ORDINAL_POSITION"));
                        col.setIsPrimaryKey(0);
                        tableColumns.add(col);
                    }
                }

                // 标记主键
                try (ResultSet rs = metaData.getPrimaryKeys(catalog, schema, table.getTableName())) {
                    List<String> pkColumns = new ArrayList<>();
                    while (rs.next()) {
                        pkColumns.add(rs.getString("COLUMN_NAME"));
                    }
                    for (MetaColumn col : tableColumns) {
                        if (pkColumns.contains(col.getColumnName())) {
                            col.setIsPrimaryKey(1);
                        }
                    }
                }

                columnsToSave.addAll(tableColumns);
            }

            // 5. 批量保存字段
            if (!columnsToSave.isEmpty()) {
                Db.saveBatch(columnsToSave);
            }

            log.info("元数据同步完成，数据源: {}, 同步表数: {}, 字段数: {}",
                    ds.getSourceName(), tablesToSave.size(), columnsToSave.size());
            return CompletableFuture.completedFuture(null);
        } catch (SQLException e) {
            log.error("元数据同步失败: {}", e.getMessage());
            throw new BusinessException("元数据同步失败: " + e.getMessage());
        }
    }

    public void updateTable(MetaTable table) {
        metaTableMapper.updateById(table);
    }

    public void updateColumn(MetaColumn column) {
        metaColumnMapper.updateById(column);
    }

}
