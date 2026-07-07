package com.dataphub.auth.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.dataphub.auth.dto.UserDTO;
import com.dataphub.auth.dto.UserVO;
import com.dataphub.auth.service.SysUserService;
import com.dataphub.common.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.Map;

/**
 * 用户管理控制器
 *
 * @author DataHub
 */
@Tag(name = "用户管理", description = "用户 CRUD / 重置密码 / 启用禁用")
@RestController
@RequestMapping("/api/sys/user")
@RequiredArgsConstructor
@SaCheckLogin
public class SysUserController {

    private final SysUserService sysUserService;

    private static final String PASSWORD_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!@#$%";
    private static final SecureRandom random = new SecureRandom();

    @Operation(summary = "用户分页查询")
    @GetMapping("/page")
    @SaCheckPermission("sys:user:list")
    public R<IPage<UserVO>> page(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        return R.ok(sysUserService.pageUsers(pageNum, pageSize, keyword, status));
    }

    @Operation(summary = "用户详情")
    @GetMapping("/{id}")
    @SaCheckPermission("sys:user:query")
    public R<UserVO> get(@PathVariable Long id) {
        return R.ok(sysUserService.toUserVO(sysUserService.getById(id)));
    }

    @Operation(summary = "新增用户")
    @PostMapping
    @SaCheckPermission("sys:user:add")
    public R<Void> add(@Valid @RequestBody UserDTO dto) {
        sysUserService.createUser(dto);
        return R.ok();
    }

    @Operation(summary = "修改用户")
    @PutMapping
    @SaCheckPermission("sys:user:edit")
    public R<Void> update(@Valid @RequestBody UserDTO dto) {
        sysUserService.updateUser(dto);
        return R.ok();
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    @SaCheckPermission("sys:user:del")
    public R<Void> delete(@PathVariable Long id) {
        sysUserService.removeById(id);
        return R.ok();
    }

    @Operation(summary = "重置密码（自动生成新密码并返回）")
    @PostMapping("/{id}/reset-password")
    @SaCheckPermission("sys:user:reset-pwd")
    public R<Map<String, String>> resetPassword(@PathVariable Long id) {
        String newPassword = generateRandomPassword(8);
        sysUserService.resetPassword(id, newPassword);
        return R.ok(Map.of("newPassword", newPassword));
    }

    @Operation(summary = "启用/禁用用户")
    @PutMapping("/{id}/status")
    @SaCheckPermission("sys:user:edit")
    public R<Void> toggleStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        sysUserService.toggleStatus(id, body.get("status"));
        return R.ok();
    }

    private String generateRandomPassword(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(PASSWORD_CHARS.charAt(random.nextInt(PASSWORD_CHARS.length())));
        }
        return sb.toString();
    }
}
