package com.dataphub.tenant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.tenant.entity.SysTenant;
import com.dataphub.tenant.entity.SysTenantQuota;
import com.dataphub.tenant.mapper.SysTenantMapper;
import com.dataphub.tenant.mapper.SysTenantQuotaMapper;
import com.dataphub.tenant.service.SysTenantService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 租户服务实现
 *
 * @author DataHub
 */
@Service
public class SysTenantServiceImpl extends ServiceImpl<SysTenantMapper, SysTenant> implements SysTenantService {

    private final SysTenantQuotaMapper sysTenantQuotaMapper;

    public SysTenantServiceImpl(SysTenantQuotaMapper sysTenantQuotaMapper) {
        this.sysTenantQuotaMapper = sysTenantQuotaMapper;
    }

    @Override
    public SysTenant getByCode(String tenantCode) {
        return this.getOne(new LambdaQueryWrapper<SysTenant>()
                .eq(SysTenant::getTenantCode, tenantCode));
    }

    @Override
    public SysTenantQuota getQuota(Long tenantId) {
        return sysTenantQuotaMapper.selectOne(new LambdaQueryWrapper<SysTenantQuota>()
                .eq(SysTenantQuota::getTenantId, tenantId)
                .orderByDesc(SysTenantQuota::getStatMonth)
                .last("LIMIT 1"));
    }

    @Override
    public IPage<SysTenant> page(long pageNum, long pageSize, String tenantName, Integer status) {
        Page<SysTenant> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysTenant> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(tenantName)) {
            wrapper.like(SysTenant::getTenantName, tenantName);
        }
        if (status != null) {
            wrapper.eq(SysTenant::getStatus, status);
        }
        wrapper.orderByDesc(SysTenant::getCreateTime);
        return this.page(page, wrapper);
    }
}
