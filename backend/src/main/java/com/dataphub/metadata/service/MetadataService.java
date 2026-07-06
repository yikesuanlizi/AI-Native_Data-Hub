package com.dataphub.metadata.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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

    public void syncMetadata(Long datasourceId) {
        DataSource ds = dataSourceMapper.selectById(datasourceId);
        if (ds == null) {
            throw new BusinessException(ResultCode.DATA_SOURCE_NOT_FOUND);
        }

        String password = AesEncryptor.decrypt(ds.getPassword());
        try (Connection conn = DriverManager.getConnection(ds.getUrl(), ds.getUsername(), password)) {
            DatabaseMetaData metaData = conn.getMetaData();
            String schema = ds.getSchemaName();
            String catalog = ds.getDatabaseName();

            List<MetaTable> tablesToSave = new ArrayList<>();
            List<MetaColumn> columnsToSave = new ArrayList<>();

            LambdaQueryWrapper<MetaTable> delWrapper = new LambdaQueryWrapper<>();
            delWrapper.eq(MetaTable::getDatasourceId, datasourceId);
            List<MetaTable> oldTables = metaTableMapper.selectList(delWrapper);
            for (MetaTable old : oldTables) {
                LambdaQueryWrapper<MetaColumn> colWrapper = new LambdaQueryWrapper<>();
                colWrapper.eq(MetaColumn::getTableId, old.getId());
                metaColumnMapper.delete(colWrapper);
            }
            metaTableMapper.delete(delWrapper);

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

            for (MetaTable table : tablesToSave) {
                metaTableMapper.insert(table);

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
                        columnsToSave.add(col);
                    }
                }

                try (ResultSet rs = metaData.getPrimaryKeys(catalog, schema, table.getTableName())) {
                    List<String> pkColumns = new ArrayList<>();
                    while (rs.next()) {
                        pkColumns.add(rs.getString("COLUMN_NAME"));
                    }
                    for (MetaColumn col : columnsToSave) {
                        if (pkColumns.contains(col.getColumnName())) {
                            col.setIsPrimaryKey(1);
                        }
                    }
                }

                for (MetaColumn col : columnsToSave) {
                    if (col.getTableId().equals(table.getId())) {
                        metaColumnMapper.insert(col);
                    }
                }
                columnsToSave.clear();
            }

            log.info("元数据同步完成，数据源: {}, 同步表数: {}", ds.getSourceName(), tablesToSave.size());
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
