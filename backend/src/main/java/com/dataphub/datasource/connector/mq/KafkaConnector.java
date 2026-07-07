package com.dataphub.datasource.connector.mq;

import com.dataphub.datasource.connector.TableMeta;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Kafka Connector
 * <p>
 * bootstrap servers 存在 host:port，topic 存在 databaseName。
 * 不引入 Kafka 客户端依赖，仅用 TCP 探测端口可达性。
 *
 * @author DataHub
 */
@Slf4j
@Component
public class KafkaConnector extends AbstractMqConnector {

    @Override
    public String getSourceType() {
        return "kafka";
    }

    @Override
    protected int getDefaultPort() {
        return 9092;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        // 不引入 Kafka AdminClient，topic 列表返回空；若 databaseName 配置了 topic，则作为已知项返回
        List<TableMeta> tables = new ArrayList<>();
        if (StringUtils.hasText(ds.getDatabaseName())) {
            String[] topics = ds.getDatabaseName().split(",");
            for (String topic : topics) {
                TableMeta meta = new TableMeta();
                meta.setName(topic.trim());
                meta.setType("TOPIC");
                tables.add(meta);
            }
        }
        return tables;
    }
}
