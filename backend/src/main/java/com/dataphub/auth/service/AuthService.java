package com.dataphub.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dataphub.auth.dto.LoginDTO;
import com.dataphub.auth.dto.LoginVO;
import com.dataphub.auth.entity.SysUser;
import com.dataphub.auth.mapper.SysUserMapper;
import com.dataphub.common.BusinessException;
import com.dataphub.common.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper sysUserMapper;

    public LoginVO login(LoginDTO loginDTO) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, loginDTO.getUsername());
        if (loginDTO.getTenantCode() != null && !loginDTO.getTenantCode().isEmpty()) {
            wrapper.eq(SysUser::getTenantId, loginDTO.getTenantCode());
        }
        wrapper.last("limit 1");

        SysUser user = sysUserMapper.selectOne(wrapper);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        if (!BCrypt.checkpw(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        StpUtil.login(user.getId());
        StpUtil.getSession().set("userId", user.getId());
        StpUtil.getSession().set("tenantId", user.getTenantId());
        StpUtil.getSession().set("username", user.getUsername());

        String token = StpUtil.getTokenValue();

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setTenantId(user.getTenantId());
        vo.setTenantName(user.getTenantId());
        vo.setRoles(new ArrayList<>());
        vo.setPermissions(new ArrayList<>());

        log.info("用户登录成功: {}", user.getUsername());
        return vo;
    }

    public void logout() {
        StpUtil.logout();
    }

    public LoginVO getCurrentUser() {
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        LoginVO vo = new LoginVO();
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setTenantId(user.getTenantId());
        vo.setRoles(new ArrayList<>());
        vo.setPermissions(new ArrayList<>());
        return vo;
    }

    public List<String> getPermissions(Long userId) {
        return new ArrayList<>();
    }

}
