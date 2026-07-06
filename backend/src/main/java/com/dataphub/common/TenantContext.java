package com.dataphub.common;

public class TenantContext {

    private static final ThreadLocal<String> TENANT_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<Long> USER_HOLDER = new ThreadLocal<>();

    public static void setTenantId(String tenantId) {
        TENANT_HOLDER.set(tenantId);
    }

    public static String getTenantId() {
        return TENANT_HOLDER.get();
    }

    public static void clearTenant() {
        TENANT_HOLDER.remove();
    }

    public static void setUserId(Long userId) {
        USER_HOLDER.set(userId);
    }

    public static Long getUserId() {
        return USER_HOLDER.get();
    }

    public static void clearUser() {
        USER_HOLDER.remove();
    }

    public static void clear() {
        TENANT_HOLDER.remove();
        USER_HOLDER.remove();
    }

}
