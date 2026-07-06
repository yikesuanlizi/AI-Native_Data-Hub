package com.dataphub.auth.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dataphub.auth.entity.SysPermission;
import com.dataphub.auth.entity.SysRole;
import com.dataphub.auth.service.SysPermissionService;
import com.dataphub.auth.service.SysRoleService;
import com.dataphub.common.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 角色管理控制器
 *
 * @author DataHub
 */
@Tag(name = "角色管理", description = "角色 CRUD / 分配权限")
@RestController
@RequestMapping("/sys/role")
@RequiredArgsConstructor
@SaCheckLogin
public class SysRoleController {

    private final SysRoleService sysRoleService;
    private final SysPermissionService sysPermissionService;

    @Operation(summary = "角色分页查询")
    @GetMapping("/page")
    @SaCheckPermission("sys:role:list")
    public R<IPage<SysRole>> page(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status) {
        return R.ok(sysRoleService.pageRoles(pageNum, pageSize, roleName, status));
    }

    @Operation(summary = "角色列表（不分页，下拉选择用）")
    @GetMapping("/list")
    @SaCheckPermission("sys:role:list")
    public R<List<SysRole>> list() {
        return R.ok(sysRoleService.list());
    }

    @Operation(summary = "角色详情")
    @GetMapping("/{id}")
    @SaCheckPermission("sys:role:query")
    public R<SysRole> get(@PathVariable Long id) {
        return R.ok(sysRoleService.getById(id));
    }

    @Operation(summary = "新增角色")
    @PostMapping
    @SaCheckPermission("sys:role:add")
    public R<Void> add(@RequestBody SysRole role) {
        sysRoleService.createRole(role);
        return R.ok();
    }

    @Operation(summary = "修改角色")
    @PutMapping
    @SaCheckPermission("sys:role:edit")
    public R<Void> update(@RequestBody SysRole role) {
        sysRoleService.updateRole(role);
        return R.ok();
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    @SaCheckPermission("sys:role:del")
    public R<Void> delete(@PathVariable Long id) {
        sysRoleService.removeById(id);
        return R.ok();
    }

    @Operation(summary = "给角色分配权限")
    @PostMapping("/{id}/permissions")
    @SaCheckPermission("sys:role:assign")
    public R<Void> assignPermissions(@PathVariable("id") Long roleId,
                                     @RequestBody List<Long> permissionIds) {
        sysRoleService.assignPermissions(roleId, permissionIds);
        return R.ok();
    }

    @Operation(summary = "查询角色已分配的权限列表")
    @GetMapping("/{id}/permissions")
    @SaCheckPermission("sys:role:query")
    public R<List<SysPermission>> rolePermissions(@PathVariable("id") Long roleId) {
        return R.ok(sysPermissionService.getPermissionsByRoleId(roleId));
    }
}
