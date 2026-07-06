package com.dataphub.tenant.mapper;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.github.yulichang.base.MPJBaseMapper;
import com.dataphub.tenant.entity.SysTenant;

/**
 * 租户 Mapper
 * <p>
 * sys_tenant 在 IGNORE_TABLES 中，但为安全起见查询时也忽略租户拦截
 *
 * @author DataHub
 */
@InterceptorIgnore(tenantLine = "1")
public interface SysTenantMapper extends MPJBaseMapper<SysTenant> {
}
