package com.dataphub.auth.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.auth.entity.SysRole;

import java.util.List;

/**
 * 角色服务
 *
 * @author DataHub
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 分页查询角色
     */
    IPage<SysRole> pageRoles(long pageNum, long pageSize, String roleName, Integer status);

    /**
     * 新增角色
     */
    void createRole(SysRole role);

    /**
     * 修改角色
     */
    void updateRole(SysRole role);

    /**
     * 给角色分配权限（先删后插）
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 根据用户ID查询角色列表
     */
    List<SysRole> getRolesByUserId(Long userId);
}
