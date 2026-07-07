package com.dataphub.auth.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.dataphub.auth.dto.ChangePasswordDTO;
import com.dataphub.auth.dto.LoginDTO;
import com.dataphub.auth.dto.LoginVO;
import com.dataphub.auth.dto.RegisterDTO;
import com.dataphub.auth.dto.UserDTO;
import com.dataphub.auth.entity.SysUser;
import com.dataphub.auth.service.AuthService;
import com.dataphub.auth.service.SysUserService;
import com.dataphub.common.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final SysUserService sysUserService;

    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO vo = authService.login(loginDTO);
        return R.ok(vo);
    }

    @PostMapping("/register")
    public R<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
        authService.register(registerDTO);
        return R.ok();
    }

    @PostMapping("/logout")
    public R<Void> logout() {
        authService.logout();
        return R.ok();
    }

    @GetMapping("/user-info")
    public R<LoginVO> getUserInfo() {
        LoginVO vo = authService.getCurrentUser();
        return R.ok(vo);
    }

    @PutMapping("/profile")
    public R<Void> updateProfile(@RequestBody UserDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = sysUserService.getById(userId);
        if (user == null) {
            return R.fail(404, "用户不存在");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setNickname(dto.getNickname());
        update.setEmail(dto.getEmail());
        update.setPhone(dto.getPhone());
        update.setRemark(dto.getRemark());
        sysUserService.updateById(update);
        return R.ok();
    }

    @PutMapping("/password")
    public R<Void> changePassword(@Valid @RequestBody ChangePasswordDTO dto) {
        Long userId = StpUtil.getLoginIdAsLong();
        sysUserService.changePassword(userId, dto.getOldPassword(), dto.getNewPassword());
        return R.ok();
    }

}
