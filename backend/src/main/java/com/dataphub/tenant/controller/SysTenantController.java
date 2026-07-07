package com.dataphub.tenant.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dataphub.common.R;
import com.dataphub.tenant.entity.SysTenant;
import com.dataphub.tenant.entity.SysTenantQuota;
import com.dataphub.tenant.service.SysTenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 租户管理控制器
 *
 * @author DataHub
 */
@Tag(name = "租户管理", description = "租户 CRUD / 配额查询")
@RestController
@RequestMapping("/api/sys/tenant")
@RequiredArgsConstructor
@SaCheckLogin
public class SysTenantController {

    private final SysTenantService sysTenantService;

    @Operation(summary = "租户分页查询")
    @GetMapping("/page")
    @SaCheckPermission("sys:tenant:list")
    public R<IPage<SysTenant>> page(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return R.ok(sysTenantService.page(pageNum, pageSize, keyword, status));
    }

    @Operation(summary = "租户列表")
    @GetMapping("/list")
    @SaCheckPermission("sys:tenant:list")
    public R<java.util.List<SysTenant>> list() {
        return R.ok(sysTenantService.list());
    }

    @Operation(summary = "租户详情")
    @GetMapping("/{id}")
    @SaCheckPermission("sys:tenant:query")
    public R<SysTenant> get(@PathVariable Long id) {
        return R.ok(sysTenantService.getById(id));
    }

    @Operation(summary = "新增租户")
    @PostMapping
    @SaCheckPermission("sys:tenant:add")
    public R<Void> add(@RequestBody SysTenant tenant) {
        sysTenantService.save(tenant);
        return R.ok();
    }

    @Operation(summary = "修改租户")
    @PutMapping
    @SaCheckPermission("sys:tenant:edit")
    public R<Void> update(@RequestBody SysTenant tenant) {
        sysTenantService.updateById(tenant);
        return R.ok();
    }

    @Operation(summary = "删除租户")
    @DeleteMapping("/{id}")
    @SaCheckPermission("sys:tenant:del")
    public R<Void> delete(@PathVariable Long id) {
        sysTenantService.removeById(id);
        return R.ok();
    }

    @Operation(summary = "查询租户配额使用情况")
    @GetMapping("/{id}/quota")
    @SaCheckPermission("sys:tenant:query")
    public R<SysTenantQuota> quota(@PathVariable Long id) {
        return R.ok(sysTenantService.getQuota(id));
    }
}
