package com.dataphub.tenant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.TenantEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 租户配额使用情况表
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_tenant_quota")
public class SysTenantQuota extends TenantEntity {

    /** 已使用用户数 */
    private Integer usedUsers;

    /** 已使用数据源数 */
    private Integer usedDatasources;

    /** 当月已使用AI Token数 */
    private Long usedAiTokensCurrentMonth;

    /** 统计月份（yyyy-MM） */
    private String statMonth;
}
