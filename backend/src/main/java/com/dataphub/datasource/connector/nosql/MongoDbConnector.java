package com.dataphub.datasource.connector.nosql;

import com.dataphub.datasource.connector.SchemaInfo;
import com.dataphub.datasource.connector.TableMeta;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * MongoDB Connector
 * <p>
 * host:port 存连接地址，database 存在 databaseName。
 * 不引入 MongoDB 客户端依赖，用 TCP 验证端口可达。
 *
 * @author DataHub
 */
@Slf4j
@Component
public class MongoDbConnector extends AbstractNoSqlConnector {

    @Override
    public String getSourceType() {
        return "mongodb";
    }

    @Override
    protected int getDefaultPort() {
        return 27017;
    }

    @Override
    public List<SchemaInfo> scanSchemas(DataSource ds) {
        List<SchemaInfo> schemas = new ArrayList<>();
        // 无客户端 SDK，只能返回配置的 databaseName
        if (StringUtils.hasText(ds.getDatabaseName())) {
            SchemaInfo info = new SchemaInfo();
            info.setName(ds.getDatabaseName());
            info.setComment("configured database");
            schemas.add(info);
        }
        return schemas;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        // 无客户端 SDK，collection 列表返回空；若 databaseName 配置了集合名，作为已知项返回
        List<TableMeta> tables = new ArrayList<>();
        if (StringUtils.hasText(ds.getDatabaseName())) {
            String[] parts = ds.getDatabaseName().split(",");
            for (String p : parts) {
                TableMeta meta = new TableMeta();
                meta.setName(p.trim());
                meta.setType("COLLECTION");
                tables.add(meta);
            }
        }
        return tables;
    }
}
