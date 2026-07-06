package com.dataphub.auth.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.TenantEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色-权限关联表
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_role_permission")
public class SysRolePermission extends TenantEntity {

    /** 角色ID */
    private Long roleId;

    /** 权限ID */
    private Long permissionId;
}
