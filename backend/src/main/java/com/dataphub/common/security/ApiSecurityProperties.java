package com.dataphub.common.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * API 安全配置
 * <p>
 * Phase 7.4 安全加固：定义接口白名单和限流规则
 *
 * @author DataHub
 */
@Slf4j
@Configuration
@ConfigurationProperties(prefix = "datahub.security")
public class ApiSecurityProperties {

    /** 是否启用限流 */
    private boolean rateLimitEnabled = true;

    /** 是否启用审计日志 */
    private boolean auditLogEnabled = true;

    /** 全局 QPS 限制（每个用户/每秒） */
    private int globalQps = 20;

    /** 接口级 QPS 限制 */
    private List<PathLimit> pathLimits = new ArrayList<>();

    /** 免认证白名单路径 */
    private List<String> permitPaths = new ArrayList<>();

    /** 限流豁免路径 */
    private List<String> rateLimitExemptPaths = new ArrayList<>();

    @lombok.Data
    public static class PathLimit {
        private String path;
        private int qps;
    }

    public boolean isRateLimitEnabled() { return rateLimitEnabled; }
    public void setRateLimitEnabled(boolean rateLimitEnabled) { this.rateLimitEnabled = rateLimitEnabled; }
    public boolean isAuditLogEnabled() { return auditLogEnabled; }
    public void setAuditLogEnabled(boolean auditLogEnabled) { this.auditLogEnabled = auditLogEnabled; }
    public int getGlobalQps() { return globalQps; }
    public void setGlobalQps(int globalQps) { this.globalQps = globalQps; }
    public List<PathLimit> getPathLimits() { return pathLimits; }
    public void setPathLimits(List<PathLimit> pathLimits) { this.pathLimits = pathLimits; }
    public List<String> getPermitPaths() { return permitPaths; }
    public void setPermitPaths(List<String> permitPaths) { this.permitPaths = permitPaths; }
    public List<String> getRateLimitExemptPaths() { return rateLimitExemptPaths; }
    public void setRateLimitExemptPaths(List<String> rateLimitExemptPaths) { this.rateLimitExemptPaths = rateLimitExemptPaths; }

}
