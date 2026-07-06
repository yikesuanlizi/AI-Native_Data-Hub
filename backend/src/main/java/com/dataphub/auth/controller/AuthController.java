package com.dataphub.auth.controller;

import com.dataphub.auth.dto.LoginDTO;
import com.dataphub.auth.dto.LoginVO;
import com.dataphub.auth.service.AuthService;
import com.dataphub.common.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public R<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
        LoginVO vo = authService.login(loginDTO);
        return R.ok(vo);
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

}
