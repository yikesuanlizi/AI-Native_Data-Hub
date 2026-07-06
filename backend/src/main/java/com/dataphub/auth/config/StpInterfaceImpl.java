package com.dataphub.auth.config;

import cn.dev33.satoken.stp.StpInterface;
import com.dataphub.auth.service.SysPermissionService;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * Sa-Token 权限/角色加载实现
 * <p>
 * 供 @SaCheckPermission / @SaCheckRole 注解使用
 *
 * @author DataHub
 */
@Component
public class StpInterfaceImpl implements StpInterface {

    private final SysPermissionService sysPermissionService;

    public StpInterfaceImpl(SysPermissionService sysPermissionService) {
        this.sysPermissionService = sysPermissionService;
    }

    /**
     * 返回当前登录用户的权限编码列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        try {
            Long userId = Long.parseLong(loginId.toString());
            return sysPermissionService.getUserPermissionCodes(userId);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /**
     * 返回当前登录用户的角色编码列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        try {
            Long userId = Long.parseLong(loginId.toString());
            return sysPermissionService.getUserRoleCodes(userId);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
