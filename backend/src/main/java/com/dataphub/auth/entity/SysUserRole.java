package com.dataphub.auth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.TenantEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户-角色关联表
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user_role")
public class SysUserRole extends TenantEntity {

    /** 用户ID */
    private Long userId;

    /** 角色ID */
    private Long roleId;
}
