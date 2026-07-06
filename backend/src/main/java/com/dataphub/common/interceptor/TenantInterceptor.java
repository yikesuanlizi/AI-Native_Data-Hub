package com.dataphub.common.interceptor;

import cn.dev33.satoken.stp.StpUtil;
import com.dataphub.common.TenantContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 租户拦截器
 * <p>
 * 从 Sa-Token 会话中读取 tenantId 写入 TenantContext
 *
 * @author DataHub
 */
@Component
public class TenantInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (StpUtil.isLogin()) {
            Object tid = StpUtil.getSession().get("tenantId");
            if (tid != null) {
                TenantContext.setTenantId(tid.toString());
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TenantContext.clear();
    }
}
