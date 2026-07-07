package com.dataphub.datasource.connector;

import lombok.Data;

/**
 * 健康检查状态
 *
 * @author DataHub
 */
@Data
public class HealthStatus {

    private boolean healthy;
    /** UP / DOWN / UNKNOWN */
    private String status;
    private String message;
    private long responseTime;
}
