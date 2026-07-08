package com.dataphub.datasource.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dataphub.common.BusinessException;
import com.dataphub.datasource.entity.DatasourceConfig;
import com.dataphub.datasource.service.DataSourceSyncService;
import com.dataphub.datasource.service.DbConnectionTester;
import com.dataphub.metadata.entity.MetaDatabase;
import com.dataphub.metadata.entity.MetaField;
import com.dataphub.metadata.entity.MetaTable;
import com.dataphub.metadata.service.MetaDatabaseService;
import com.dataphub.metadata.service.MetaFieldService;
import com.dataphub.metadata.service.MetaTableService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 数据源元数据同步实现
 * <p>
 * 扫描策略：
 * 1. 先删除该 datasource_id 下的旧元数据
 * 2. 使用 DatabaseMetaData 抓取 catalog/schema → 写 meta_database
 * 3. 抓取表 → 写 meta_table
 * 4. 抓取字段 → 写 meta_field
 * <p>
 * 事务策略（Task 9）：
 * 原实现整段 sync 标注 @Transactional，扫描期间长期持有 DB 连接与事务，大库下易阻塞。
 * 现去掉 @Transactional，整个方法改为 @Async("ragExecutor") 异步执行；
 * 删除旧元数据与扫描写入均在异步线程内分批自动提交，扫描期间不再持有长事务。
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataSourceSyncServiceImpl implements DataSourceSyncService {

    private final DbConnectionTester dbConnectionTester;
    private final MetaDatabaseService metaDatabaseService;
    private final MetaTableService metaTableService;
    private final MetaFieldService metaFieldService;

    @Override
    @Async("ragExecutor")
    public CompletableFuture<Void> sync(DatasourceConfig config, String decryptedPassword) {
        if (config == null || config.getId() == null) {
            throw new BusinessException("数据源配置为空");
        }
        log.info("开始同步数据源元数据: datasourceId={}, name={}", config.getId(), config.getDatasourceName());

        // 清理旧元数据（无长事务，删除即提交）
        cleanOldMeta(config.getId());

        try (Connection conn = dbConnectionTester.getConnection(config, decryptedPassword)) {
            DatabaseMetaData metaData = conn.getMetaData();

            // 1. 抓取当前数据库（用 catalog/schema 即可，避免一次扫全部库）
            String catalog = config.getDatabaseName();
            String schema = config.getSchemaName();
            if (schema == null) {
                try {
                    schema = conn.getSchema();
                } catch (SQLException ignored) {
                }
            }

            MetaDatabase metaDb = new MetaDatabase();
            metaDb.setDatasourceId(config.getId());
            metaDb.setDbName(catalog != null ? catalog : schema);
            metaDb.setSchemaName(schema);
            metaDb.setCatalog(catalog);
            metaDatabaseService.save(metaDb);

            // 2. 抓取表
            List<MetaTable> tables = new ArrayList<>();
            try (ResultSet rs = metaData.getTables(catalog, schema, "%", new String[]{"TABLE", "VIEW", "MATERIALIZED VIEW"})) {
                while (rs.next()) {
                    MetaTable t = new MetaTable();
                    t.setDatasourceId(config.getId());
                    t.setDatabaseName(metaDb.getDbName());
                    t.setTableName(rs.getString("TABLE_NAME"));
                    t.setTableType(rs.getString("TABLE_TYPE"));
                    t.setTableComment(rs.getString("REMARKS"));
                    tables.add(t);
                }
            }
            if (!tables.isEmpty()) {
                metaTableService.saveBatch(tables);
            }

            // 3. 抓取字段
            List<MetaField> fields = new ArrayList<>();
            for (MetaTable t : tables) {
                try (ResultSet rs = metaData.getColumns(catalog, schema, t.getTableName(), "%")) {
                    while (rs.next()) {
                        MetaField f = new MetaField();
                        f.setTableId(t.getId());
                        f.setFieldName(rs.getString("COLUMN_NAME"));
                        f.setFieldType(rs.getString("TYPE_NAME"));
                        f.setFieldLength(rs.getInt("COLUMN_SIZE"));
                        f.setFieldPrecision(rs.getInt("DECIMAL_DIGITS"));
                        f.setIsNullable(rs.getInt("NULLABLE") == DatabaseMetaData.columnNullable ? 1 : 0);
                        f.setDefaultValue(rs.getString("COLUMN_DEF"));
                        f.setComment(rs.getString("REMARKS"));
                        // 主键判断（简化：单独查一次主键列表）
                        f.setIsPrimaryKey(0);
                        fields.add(f);
                    }
                }
            }
            // 批量补充主键标记
            markPrimaryKeys(metaData, catalog, schema, tables, fields);
            if (!fields.isEmpty()) {
                metaFieldService.saveBatch(fields);
            }
            log.info("数据源元数据同步完成: datasourceId={}, tables={}, fields={}",
                    config.getId(), tables.size(), fields.size());
            return CompletableFuture.completedFuture(null);
        } catch (SQLException e) {
            log.error("同步数据源元数据失败: datasourceId={}", config.getId(), e);
            throw new BusinessException("同步数据源元数据失败: " + e.getMessage(), e);
        }
    }

    /**
     * 标记主键字段
     */
    private void markPrimaryKeys(DatabaseMetaData metaData, String catalog, String schema,
                                 List<MetaTable> tables, List<MetaField> fields) throws SQLException {
        for (MetaTable t : tables) {
            try (ResultSet pkRs = metaData.getPrimaryKeys(catalog, schema, t.getTableName())) {
                List<String> pkCols = new ArrayList<>();
                while (pkRs.next()) {
                    pkCols.add(pkRs.getString("COLUMN_NAME"));
                }
                if (pkCols.isEmpty()) continue;
                for (MetaField f : fields) {
                    if (f.getTableId() != null && f.getTableId().equals(t.getId())
                            && pkCols.contains(f.getFieldName())) {
                        f.setIsPrimaryKey(1);
                    }
                }
            } catch (SQLException ignored) {
                // 某些库不支持主键查询，忽略
            }
        }
    }

    /**
     * 清理指定数据源的所有旧元数据（按依赖顺序倒着删）
     */
    private void cleanOldMeta(Long datasourceId) {
        // 先删字段：通过 table_id 关联
        List<MetaTable> tables = metaTableService.list(new LambdaQueryWrapper<MetaTable>()
                .eq(MetaTable::getDatasourceId, datasourceId));
        if (!tables.isEmpty()) {
            List<Long> tableIds = tables.stream().map(MetaTable::getId).toList();
            metaFieldService.remove(new LambdaQueryWrapper<MetaField>()
                    .in(MetaField::getTableId, tableIds));
        }
        metaTableService.remove(new LambdaQueryWrapper<MetaTable>()
                .eq(MetaTable::getDatasourceId, datasourceId));
        metaDatabaseService.remove(new LambdaQueryWrapper<MetaDatabase>()
                .eq(MetaDatabase::getDatasourceId, datasourceId));
    }
}
