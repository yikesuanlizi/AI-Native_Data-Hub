package com.dataphub.common.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

/**
 * 限流拦截器
 * <p>
 * Phase 7.4 安全加固：基于 Redis 滑动窗口的限流实现
 * <p>
 * 策略：
 * <ul>
 *   <li>方法级：@RateLimit 注解控制 QPS</li>
 *   <li>全局级：datahub.security.global-qps 控制全局 QPS</li>
 *   <li>路径级：datahub.security.path-limits 控制特定路径 QPS</li>
 * </ul>
 * <p>
 * Redis Key 格式：rate_limit:{userId}:{path}:{second}
 *
 * @author DataHub
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private final StringRedisTemplate redisTemplate;
    private final ApiSecurityProperties securityProperties;

    private static final String RATE_LIMIT_PREFIX = "rate_limit:";
    private static final String RATE_LIMIT_REMAIN_HEADER = "X-RateLimit-Remaining";
    private static final String RATE_LIMIT_RESET_HEADER = "X-RateLimit-Reset";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        if (!securityProperties.isRateLimitEnabled()) {
            return true;
        }
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 免限流路径
        String path = request.getRequestURI();
        if (isExemptPath(path)) {
            return true;
        }

        // 获取用户标识
        String userId = resolveUserId(request);

        // 方法级限流（@RateLimit）
        RateLimit rateLimit = handlerMethod.getMethodAnnotation(RateLimit.class);
        if (rateLimit == null) {
            rateLimit = handlerMethod.getBeanType().getAnnotation(RateLimit.class);
        }

        int qps;
        String limitKey;
        String message;
        if (rateLimit != null) {
            qps = rateLimit.qps();
            limitKey = StringUtils.hasText(rateLimit.key())
                    ? rateLimit.key()
                    : handlerMethod.getMethod().getName();
            message = rateLimit.message();
        } else {
            // 路径级限流
            Integer pathQps = getPathQps(path);
            if (pathQps != null) {
                qps = pathQps;
                limitKey = "path:" + path;
                message = "接口访问过于频繁";
            } else {
                // 全局限流
                qps = securityProperties.getGlobalQps();
                limitKey = "global";
                message = "全局请求过于频繁";
            }
        }

        if (!tryAcquire(userId, limitKey, qps)) {
            response.setStatus(429);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":429,\"message\":\"" + message + "\"}");
            response.setHeader(RATE_LIMIT_RESET_HEADER, "1");
            log.warn("限流触发: userId={}, key={}, qps={}, path={}", userId, limitKey, qps, path);
            return false;
        }

        return true;
    }

    /**
     * Redis 滑动窗口限流：固定窗口实现（每秒重置）
     */
    private boolean tryAcquire(String userId, String key, int qps) {
        String redisKey = RATE_LIMIT_PREFIX + userId + ":" + key + ":" + Instant.now().getEpochSecond();
        Long count = redisTemplate.opsForValue().increment(redisKey);
        if (count != null && count == 1) {
            // 第一次访问，设置 1 秒过期
            redisTemplate.expire(redisKey, 1, TimeUnit.SECONDS);
        }
        return count != null && count <= qps;
    }

    private String resolveUserId(HttpServletRequest request) {
        // 优先从 Sa-Token 获取
        Object userId = request.getAttribute("userId");
        if (userId != null) {
            return "u:" + userId;
        }
        // 退化到 IP
        String ip = getClientIp(request);
        return "ip:" + ip;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多级代理时取第一个
        if (StringUtils.hasText(ip) && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private boolean isExemptPath(String path) {
        if (securityProperties.getRateLimitExemptPaths() == null) {
            return false;
        }
        return securityProperties.getRateLimitExemptPaths().stream()
                .anyMatch(p -> path.startsWith(p));
    }

    private Integer getPathQps(String path) {
        if (securityProperties.getPathLimits() == null) {
            return null;
        }
        return securityProperties.getPathLimits().stream()
                .filter(p -> path.startsWith(p.getPath()))
                .findFirst()
                .map(ApiSecurityProperties.PathLimit::getQps)
                .orElse(null);
    }

}
