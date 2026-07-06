package com.dataphub.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.auth.entity.SysPermission;

import java.util.List;

/**
 * 权限服务
 * <p>
 * 加载用户权限/角色缓存到 Redis，提供权限树构建
 *
 * @author DataHub
 */
public interface SysPermissionService extends IService<SysPermission> {

    /**
     * 获取用户权限编码列表（优先从 Redis 缓存读取）
     */
    List<String> getUserPermissionCodes(Long userId);

    /**
     * 获取用户角色编码列表（优先从 Redis 缓存读取）
     */
    List<String> getUserRoleCodes(Long userId);

    /**
     * 刷新用户权限/角色缓存
     */
    void refreshUserCache(Long userId);

    /**
     * 清除用户权限缓存
     */
    void clearUserCache(Long userId);

    /**
     * 获取全部权限列表（构建权限树用）
     */
    List<SysPermission> listAll();

    /**
     * 获取权限树（含父子层级）
     */
    List<SysPermission> buildPermissionTree();

    /**
     * 根据角色ID获取权限列表
     */
    List<SysPermission> getPermissionsByRoleId(Long roleId);

    /**
     * 新增权限
     */
    void createPermission(SysPermission permission);

    /**
     * 修改权限
     */
    void updatePermission(SysPermission permission);

    /**
     * 删除权限
     */
    void deletePermission(Long id);
}
