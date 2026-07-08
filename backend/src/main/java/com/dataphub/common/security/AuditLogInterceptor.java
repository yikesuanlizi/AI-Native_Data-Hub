package com.dataphub.common.security;

import cn.dev33.satoken.stp.StpUtil;
import com.dataphub.common.TenantContext;
import com.dataphub.log.entity.LogRecord;
import com.dataphub.log.service.LogRecordService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDateTime;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * 审计日志拦截器
 * <p>
 * Phase 7.4 安全加固：记录所有写操作（POST/PUT/DELETE）的访问日志
 * <p>
 * 记录内容：
 * <ul>
 *   <li>用户ID、租户ID、用户名</li>
 *   <li>请求方法、路径、参数</li>
 *   <li>响应状态、耗时</li>
 *   <li>客户端 IP、User-Agent</li>
 * </ul>
 *
 * @author DataHub
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditLogInterceptor implements HandlerInterceptor {

    @Autowired(required = false)
    private LogRecordService logRecordService;

    private final ApiSecurityProperties securityProperties;

    private static final String START_TIME_ATTR = "auditLogStartTime";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        if (!securityProperties.isAuditLogEnabled()) {
            return true;
        }
        request.setAttribute(START_TIME_ATTR, System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) throws Exception {
        if (!securityProperties.isAuditLogEnabled()) {
            return;
        }

        String method = request.getMethod();
        // 只审计写操作（POST/PUT/DELETE）和异常情况
        boolean isWriteOperation = "POST".equalsIgnoreCase(method)
                || "PUT".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method);
        boolean hasError = ex != null || response.getStatus() >= 400;

        if (!isWriteOperation && !hasError) {
            return;
        }

        Long startTime = (Long) request.getAttribute(START_TIME_ATTR);
        long costMs = startTime != null ? System.currentTimeMillis() - startTime : 0;

        // 审计日志写入：主线程仅构建 LogRecord 对象（含从 ThreadLocal/Sa-Token 读取的字段），
        // 实际 PG 落库 + ES 索引由 LogRecordService.saveLog 在 logExecutor 线程池异步执行，
        // 不再阻塞写请求响应。
        saveAuditLog(request, response, costMs, ex);
    }

    private void saveAuditLog(HttpServletRequest request, HttpServletResponse response,
                             long costMs, Exception ex) {
        try {
            if (logRecordService == null) {
                return;
            }

            LogRecord logRecord = new LogRecord();
            logRecord.setLogType(ex != null || response.getStatus() >= 500 ? "ERROR"
                    : response.getStatus() >= 400 ? "WARN" : "AUDIT");
            logRecord.setModuleName(extractModule(request.getRequestURI()));
            logRecord.setActionName(request.getMethod() + " " + request.getRequestURI());
            logRecord.setUserId(TenantContext.getUserId());
            // 从 Sa-Token 获取登录用户名
            try {
                if (StpUtil.isLogin()) {
                    Object loginId = StpUtil.getLoginId();
                    logRecord.setUsername(loginId != null ? loginId.toString() : null);
                }
            } catch (Exception ignored) {
                // 未登录时 username 留空
            }
            logRecord.setTenantId(TenantContext.getTenantId());
            logRecord.setIp(getClientIp(request));
            logRecord.setUserAgent(request.getHeader("User-Agent"));
            logRecord.setRequestMethod(request.getMethod());
            logRecord.setRequestUrl(request.getRequestURI());
            logRecord.setRequestParams(extractParams(request));
            logRecord.setResponseStatus(response.getStatus());
            logRecord.setCostMs(costMs);
            logRecord.setLogTime(LocalDateTime.now());
            if (ex != null) {
                String errorMsg = ex.getMessage();
                if (errorMsg != null && errorMsg.length() > 500) {
                    errorMsg = errorMsg.substring(0, 500);
                }
                logRecord.setErrorMessage(errorMsg);
            }

            logRecordService.saveLog(logRecord);
        } catch (Exception e) {
            // 审计日志失败不影响主流程
            log.warn("审计日志写入失败: {}", e.getMessage());
        }
    }

    private String extractModule(String uri) {
        if (!StringUtils.hasText(uri)) return "unknown";
        // /api/{module}/...
        String[] parts = uri.split("/");
        if (parts.length >= 3) {
            return parts[2];
        }
        return "root";
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (StringUtils.hasText(ip) && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private String extractParams(HttpServletRequest request) {
        // 优先从 query string 取
        String queryString = request.getQueryString();
        if (StringUtils.hasText(queryString)) {
            return "query:" + truncate(queryString, 500);
        }
        return null;
    }

    private String truncate(String s, int maxLen) {
        if (s == null) return null;
        return s.length() > maxLen ? s.substring(0, maxLen) + "..." : s;
    }

}
