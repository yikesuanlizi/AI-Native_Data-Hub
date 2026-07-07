package com.dataphub.auth.service;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.dataphub.auth.dto.LoginDTO;
import com.dataphub.auth.dto.LoginVO;
import com.dataphub.auth.dto.RegisterDTO;
import com.dataphub.auth.entity.SysRole;
import com.dataphub.auth.entity.SysUser;
import com.dataphub.auth.entity.SysUserRole;
import com.dataphub.auth.mapper.SysRoleMapper;
import com.dataphub.auth.mapper.SysUserMapper;
import com.dataphub.auth.mapper.SysUserRoleMapper;
import com.dataphub.common.BusinessException;
import com.dataphub.common.ResultCode;
import com.dataphub.tenant.entity.SysTenant;
import com.dataphub.tenant.service.SysTenantService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final SysTenantService sysTenantService;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;

    /** 注册时默认分配的普通用户角色编码 */
    private static final String DEFAULT_ROLE_CODE = "user";

    public LoginVO login(LoginDTO loginDTO) {
        // 1. 解析租户：未传 tenantCode 时默认 'system'
        String tenantCode = StringUtils.hasText(loginDTO.getTenantCode()) ? loginDTO.getTenantCode() : "system";
        SysTenant tenant = sysTenantService.getByCode(tenantCode);
        if (tenant == null) {
            throw new BusinessException(ResultCode.TENANT_NOT_FOUND);
        }
        if (tenant.getStatus() != null && tenant.getStatus() == 0) {
            throw new BusinessException("租户已被禁用，请联系管理员");
        }
        String tenantId = String.valueOf(tenant.getId());

        // 2. 按租户ID + 用户名查询用户（使用 apply 确保 bigint 类型匹配）
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, loginDTO.getUsername())
                .apply("tenant_id = {0}", Long.parseLong(tenantId))
                .last("limit 1"));
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.PASSWORD_ERROR);
        }

        StpUtil.login(user.getId());
        StpUtil.getSession().set("userId", user.getId());
        StpUtil.getSession().set("tenantId", user.getTenantId());
        StpUtil.getSession().set("username", user.getUsername());

        String token = StpUtil.getTokenValue();

        // 3. 加载用户角色
        List<String> roles = new ArrayList<>();
        List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
        if (!userRoles.isEmpty()) {
            List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).toList();
            List<SysRole> roleList = sysRoleMapper.selectBatchIds(roleIds);
            for (SysRole role : roleList) {
                roles.add(role.getRoleCode());
            }
        }

        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setTenantId(user.getTenantId());
        vo.setTenantName(tenant.getTenantName());
        vo.setRoles(roles);
        vo.setPermissions(new ArrayList<>());

        log.info("用户登录成功: username={}, tenant={}", user.getUsername(), tenantCode);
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

    /**
     * 用户注册：
     * 1. 校验两次密码一致
     * 2. 根据租户编码查询租户（默认 system），校验租户存在且启用
     * 3. 校验租户内用户名唯一
     * 4. BCrypt 加密密码，写入 sys_user（user_type=1 普通用户, status=1 启用）
     * 5. 查询普通用户角色，写入 sys_user_role 关联
     */
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto) {
        // 1. 校验两次密码一致
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 2. 解析租户：未传 tenantCode 时默认 'system'
        String tenantCode = StringUtils.hasText(dto.getTenantCode()) ? dto.getTenantCode() : "system";
        SysTenant tenant = sysTenantService.getByCode(tenantCode);
        if (tenant == null) {
            throw new BusinessException(ResultCode.TENANT_NOT_FOUND);
        }
        if (tenant.getStatus() != null && tenant.getStatus() == 0) {
            throw new BusinessException("租户已被禁用，请联系管理员");
        }
        String tenantId = String.valueOf(tenant.getId());

        // 3. 校验租户内用户名唯一
        // 注：sys_user.tenant_id 在 DB 中为 bigint，而实体字段为 String，
        // 直接用 .eq(SysUser::getTenantId, "1") 会触发 PostgreSQL 类型不匹配，
        // 因此使用 apply + Long 参数确保类型一致。
        Long existsCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername())
                .apply("tenant_id = {0}", Long.parseLong(tenantId)));
        if (existsCount != null && existsCount > 0) {
            throw new BusinessException(ResultCode.USERNAME_EXIST);
        }

        // 4. 创建用户
        // 注：sys_user.tenant_id 在 DB 中为 bigint，而实体字段 tenantId 为 String，
        // 直接 set 会导致 INSERT 时类型不匹配，因此先插入（tenant_id 留空走默认值 0），
        // 再通过 setSql 用 Long 类型更新 tenant_id。
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(1);
        user.setUserType(1); // 1=普通用户，0=系统管理员
        sysUserMapper.insert(user);

        // 更新 tenant_id（使用 setSql 确保 bigint 类型匹配）
        Long tenantIdLong = Long.parseLong(tenantId);
        sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, user.getId())
                .setSql("tenant_id = " + tenantIdLong));

        // 5. 分配默认角色（普通用户）
        SysRole defaultRole = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, DEFAULT_ROLE_CODE));
        if (defaultRole != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(defaultRole.getId());
            sysUserRoleMapper.insert(userRole);
            // 同样用 setSql 更新 sys_user_role.tenant_id
            sysUserRoleMapper.update(null, new LambdaUpdateWrapper<SysUserRole>()
                    .eq(SysUserRole::getId, userRole.getId())
                    .setSql("tenant_id = " + tenantIdLong));
        } else {
            log.warn("注册时未找到默认角色编码: {}", DEFAULT_ROLE_CODE);
        }

        log.info("用户注册成功: username={}, tenant={}", dto.getUsername(), tenantCode);
    }

}
