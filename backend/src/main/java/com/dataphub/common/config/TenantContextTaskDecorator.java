package com.dataphub.common.config;

import com.dataphub.common.TenantContext;
import org.springframework.core.task.TaskDecorator;
import org.springframework.stereotype.Component;

/**
 * 线程池任务装饰器，将主线程的租户/用户上下文传递到异步线程
 */
@Component
public class TenantContextTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable runnable) {
        // 捕获主线程的上下文
        String tenantId = TenantContext.getTenantId();
        Long userId = TenantContext.getUserId();

        return () -> {
            try {
                // 在异步线程中设置上下文
                if (tenantId != null) {
                    TenantContext.setTenantId(tenantId);
                }
                if (userId != null) {
                    TenantContext.setUserId(userId);
                }
                runnable.run();
            } finally {
                // 执行完毕后清理，防止线程池线程复用导致上下文泄漏
                TenantContext.clear();
            }
        };
    }
}
