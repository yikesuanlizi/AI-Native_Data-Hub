package com.dataphub.config;

import cn.dev33.satoken.stp.StpUtil;
import com.dataphub.common.TenantContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${datahub.cors.allowed-origins:*}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .exposedHeaders("Authorization", "Content-Disposition")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 租户上下文拦截器：在 SaTokenConfig 的 SaInterceptor(order=1) 之后执行
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                try {
                    if (StpUtil.isLogin()) {
                        Long userId = StpUtil.getLoginIdAsLong();
                        TenantContext.setUserId(userId);
                        String tenantId = (String) StpUtil.getSession().get("tenantId");
                        if (tenantId != null) {
                            TenantContext.setTenantId(tenantId);
                        } else {
                            log.warn("已登录用户 userId={} 的 session 中缺少 tenantId，租户过滤将不生效", userId);
                        }
                    }
                } catch (Exception e) {
                    log.error("设置租户上下文失败: {}", e.getMessage(), e);
                }
                return true;
            }

            @Override
            public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
                TenantContext.clear();
            }
        }).addPathPatterns("/**").order(2);

        // 注意：SaInterceptor 已在 SaTokenConfig 中注册（order=1），此处不再重复注册
    }

}
