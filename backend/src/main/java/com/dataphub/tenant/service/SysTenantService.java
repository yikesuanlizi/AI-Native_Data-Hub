package com.dataphub.tenant.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.tenant.entity.SysTenant;
import com.dataphub.tenant.entity.SysTenantQuota;

/**
 * 租户服务
 *
 * @author DataHub
 */
public interface SysTenantService extends IService<SysTenant> {

    /**
     * 根据租户编码查询租户
     */
    SysTenant getByCode(String tenantCode);

    /**
     * 查询租户配额使用情况
     */
    SysTenantQuota getQuota(Long tenantId);

    /**
     * 分页查询租户
     */
    IPage<SysTenant> page(long pageNum, long pageSize, String tenantName, Integer status);
}
