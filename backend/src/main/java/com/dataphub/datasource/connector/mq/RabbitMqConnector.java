package com.dataphub.datasource.connector.mq;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.dataphub.datasource.connector.HttpExecutor;
import com.dataphub.datasource.connector.TableMeta;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * RabbitMQ Connector
 * <p>
 * host:port 存连接地址（默认 5672 为 AMQP，15672 为管理端口），
 * exchange/queue 存在 databaseName。用 HTTP API（15672）列举队列。
 *
 * @author DataHub
 */
@Slf4j
@Component
public class RabbitMqConnector extends AbstractMqConnector {

    private static final int MANAGEMENT_PORT = 15672;

    @Override
    public String getSourceType() {
        return "rabbitmq";
    }

    @Override
    protected int getDefaultPort() {
        return 5672;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        List<TableMeta> tables = new ArrayList<>();
        // 尝试用管理 API（15672）列举队列
        int mgmtPort = MANAGEMENT_PORT;
        String host = ds.getHost();
        String url = "http://" + host + ":" + mgmtPort + "/api/queues";
        try {
            String body = HttpExecutor.getString(url, ds.getUsername(), ds.getPlainPassword());
            if (StringUtils.hasText(body)) {
                JSONArray arr = JSONUtil.parseArray(body);
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    TableMeta meta = new TableMeta();
                    meta.setName(obj.getStr("name"));
                    meta.setType("QUEUE");
                    tables.add(meta);
                }
            }
        } catch (Exception e) {
            log.warn("[rabbitmq] 列举队列失败（管理 API 不可用）: {}", e.getMessage());
            // 回退：返回 databaseName 配置的 queue/exchange
            if (StringUtils.hasText(ds.getDatabaseName())) {
                for (String q : ds.getDatabaseName().split(",")) {
                    TableMeta meta = new TableMeta();
                    meta.setName(q.trim());
                    meta.setType("QUEUE");
                    tables.add(meta);
                }
            }
        }
        return tables;
    }
}
