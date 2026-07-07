package com.dataphub.datasource.connector;

import lombok.Data;

/**
 * Connector 连接测试结果
 *
 * @author DataHub
 */
@Data
public class ConnectorTestResult {

    private boolean success;
    private String message;
    private String version;
    private long responseTime;
}
