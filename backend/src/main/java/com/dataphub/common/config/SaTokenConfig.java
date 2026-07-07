package com.dataphub.common.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import com.dataphub.common.security.AuditLogInterceptor;
import com.dataphub.common.security.RateLimitInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置 + 拦截器注册
 * <p>
 * Phase 7.4 安全加固：注册三个拦截器链
 * <ol>
 *   <li>SaInterceptor：认证拦截（最先执行）</li>
 *   <li>RateLimitInterceptor：限流拦截（认证后）</li>
 *   <li>AuditLogInterceptor：审计日志（最后执行，记录所有请求）</li>
 * </ol>
 *
 * @author DataHub
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Autowired(required = false)
    private RateLimitInterceptor rateLimitInterceptor;

    @Autowired(required = false)
    private AuditLogInterceptor auditLogInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 1. 认证拦截（最先执行）
        registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/captcha",
                        "/api/auth/register",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/actuator/**",
                        "/health",
                        // Phase 7.4 MCP 端点暂免认证（生产应通过 API Key 鉴权）
                        "/api/mcp/v1/**"
                )
                .order(1);

        // 2. 限流拦截（认证后）
        if (rateLimitInterceptor != null) {
            registry.addInterceptor(rateLimitInterceptor)
                    .addPathPatterns("/api/**", "/ai/**")
                    .excludePathPatterns(
                            "/actuator/**",
                            "/swagger-ui/**",
                            "/v3/api-docs/**"
                    )
                    .order(2);
        }

        // 3. 审计日志（最后执行，记录所有请求）
        if (auditLogInterceptor != null) {
            registry.addInterceptor(auditLogInterceptor)
                    .addPathPatterns("/api/**", "/ai/**")
                    .order(3);
        }
    }
}
