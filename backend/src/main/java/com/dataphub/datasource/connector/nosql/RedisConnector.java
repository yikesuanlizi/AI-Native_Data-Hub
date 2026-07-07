package com.dataphub.datasource.connector.nosql;

import com.dataphub.datasource.connector.ConnectorTestResult;
import com.dataphub.datasource.connector.HealthStatus;
import com.dataphub.datasource.connector.SchemaInfo;
import com.dataphub.datasource.connector.TableMeta;
import com.dataphub.datasource.entity.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Redis Connector
 * <p>
 * host:port 存连接地址，password 存密码。用 Socket + RESP 协议验证可达性。
 *
 * @author DataHub
 */
@Slf4j
@Component
public class RedisConnector extends AbstractNoSqlConnector {

    @Override
    public String getSourceType() {
        return "redis";
    }

    @Override
    protected int getDefaultPort() {
        return 6379;
    }

    @Override
    public ConnectorTestResult testConnection(DataSource ds) {
        long start = System.currentTimeMillis();
        ConnectorTestResult result = new ConnectorTestResult();
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(ds.getHost(), resolvePort(ds)), 5000);
            OutputStream out = socket.getOutputStream();
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            // 若有密码先 AUTH
            String password = ds.getPlainPassword();
            if (StringUtils.hasText(password)) {
                sendCommand(out, "AUTH", password);
                String authResp = in.readLine();
                if (authResp == null || authResp.startsWith("-")) {
                    result.setSuccess(false);
                    result.setMessage("Redis AUTH 失败: " + authResp);
                    result.setResponseTime(System.currentTimeMillis() - start);
                    return result;
                }
            }
            sendCommand(out, "PING");
            String resp = in.readLine();
            boolean ok = "+PONG".equals(resp);
            result.setSuccess(ok);
            result.setMessage(ok ? "Redis PING 成功" : "Redis PING 失败: " + resp);
        } catch (Exception e) {
            log.warn("[redis] 连接测试失败: {}", e.getMessage());
            result.setSuccess(false);
            result.setMessage("连接失败: " + e.getMessage());
        }
        result.setResponseTime(System.currentTimeMillis() - start);
        return result;
    }

    @Override
    public HealthStatus health(DataSource ds) {
        ConnectorTestResult r = testConnection(ds);
        HealthStatus status = new HealthStatus();
        status.setHealthy(r.isSuccess());
        status.setStatus(r.isSuccess() ? "UP" : "DOWN");
        status.setMessage(r.getMessage());
        status.setResponseTime(r.getResponseTime());
        return status;
    }

    @Override
    public List<SchemaInfo> scanSchemas(DataSource ds) {
        List<SchemaInfo> schemas = new ArrayList<>();
        SchemaInfo info = new SchemaInfo();
        info.setName("default");
        info.setComment("Redis default schema");
        schemas.add(info);
        return schemas;
    }

    @Override
    public List<TableMeta> scanTables(DataSource ds, String schema) {
        // Redis 没有"表"概念，返回 databaseName 中配置的 key pattern 作为已知项
        List<TableMeta> tables = new ArrayList<>();
        if (StringUtils.hasText(ds.getDatabaseName())) {
            for (String p : ds.getDatabaseName().split(",")) {
                TableMeta meta = new TableMeta();
                meta.setName(p.trim());
                meta.setType("KEY_PATTERN");
                tables.add(meta);
            }
        }
        return tables;
    }

    /**
     * 发送 RESP 命令
     */
    private void sendCommand(OutputStream out, String... args) throws Exception {
        StringBuilder sb = new StringBuilder();
        sb.append("*").append(args.length).append("\r\n");
        for (String arg : args) {
            byte[] bytes = arg.getBytes(StandardCharsets.UTF_8);
            sb.append("$").append(bytes.length).append("\r\n").append(arg).append("\r\n");
        }
        out.write(sb.toString().getBytes(StandardCharsets.UTF_8));
        out.flush();
    }
}
