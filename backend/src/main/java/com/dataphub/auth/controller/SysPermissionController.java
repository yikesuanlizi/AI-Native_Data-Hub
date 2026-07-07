package com.dataphub.auth.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.dataphub.auth.entity.SysPermission;
import com.dataphub.auth.service.SysPermissionService;
import com.dataphub.common.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限控制器
 *
 * @author DataHub
 */
@Tag(name = "权限管理", description = "权限 CRUD / 权限树")
@RestController
@RequestMapping("/api/sys/permission")
@RequiredArgsConstructor
@SaCheckLogin
public class SysPermissionController {

    private final SysPermissionService sysPermissionService;

    @Operation(summary = "权限树")
    @GetMapping("/tree")
    public R<List<SysPermission>> tree() {
        return R.ok(sysPermissionService.buildPermissionTree());
    }

    @Operation(summary = "全部权限列表")
    @GetMapping("/list")
    public R<List<SysPermission>> list() {
        return R.ok(sysPermissionService.listAll());
    }

    @Operation(summary = "权限详情")
    @GetMapping("/{id}")
    @SaCheckPermission("sys:permission:query")
    public R<SysPermission> get(@PathVariable Long id) {
        return R.ok(sysPermissionService.getById(id));
    }

    @Operation(summary = "新增权限")
    @PostMapping
    @SaCheckPermission("sys:permission:add")
    public R<Void> add(@RequestBody SysPermission permission) {
        sysPermissionService.createPermission(permission);
        return R.ok();
    }

    @Operation(summary = "修改权限")
    @PutMapping
    @SaCheckPermission("sys:permission:edit")
    public R<Void> update(@RequestBody SysPermission permission) {
        sysPermissionService.updatePermission(permission);
        return R.ok();
    }

    @Operation(summary = "删除权限")
    @DeleteMapping("/{id}")
    @SaCheckPermission("sys:permission:del")
    public R<Void> delete(@PathVariable Long id) {
        sysPermissionService.deletePermission(id);
        return R.ok();
    }
}
