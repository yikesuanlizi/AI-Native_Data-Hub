package com.dataphub.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import com.dataphub.auth.dto.UserDTO;
import com.dataphub.auth.dto.UserVO;
import com.dataphub.auth.entity.SysUser;
import com.dataphub.auth.entity.SysRole;
import com.dataphub.auth.entity.SysUserRole;
import com.dataphub.auth.mapper.SysRoleMapper;
import com.dataphub.auth.mapper.SysUserMapper;
import com.dataphub.auth.mapper.SysUserRoleMapper;
import com.dataphub.auth.service.SysPermissionService;
import com.dataphub.auth.service.SysUserService;
import com.dataphub.common.BusinessException;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现
 *
 * @author DataHub
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final PasswordEncoder passwordEncoder;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysPermissionService sysPermissionService;

    public SysUserServiceImpl(PasswordEncoder passwordEncoder,
                              SysUserRoleMapper sysUserRoleMapper,
                              SysRoleMapper sysRoleMapper,
                              SysPermissionService sysPermissionService) {
        this.passwordEncoder = passwordEncoder;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysPermissionService = sysPermissionService;
    }

    @Override
    public SysUser login(String username, String password) {
        MPJLambdaWrapper<SysUser> wrapper = new MPJLambdaWrapper<SysUser>()
                .selectAll(SysUser.class)
                .eq(SysUser::getUsername, username);
        List<SysUser> candidates = baseMapper.selectJoinList(SysUser.class, wrapper);
        if (CollectionUtils.isEmpty(candidates)) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        for (SysUser user : candidates) {
            if (user.getStatus() != null && user.getStatus() == 0) {
                throw new BusinessException(403, "账号已被禁用，请联系管理员");
            }
            if (passwordEncoder.matches(password, user.getPassword())) {
                return user;
            }
        }
        throw new BusinessException(401, "用户名或密码错误");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(UserDTO dto) {
        // 检查用户名是否重复（当前租户内）
        long count = this.count(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (count > 0) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = new SysUser();
        BeanUtils.copyProperties(dto, user);
        if (StringUtils.hasText(dto.getPassword())) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        } else {
            throw new BusinessException("新增用户密码不能为空");
        }
        user.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        this.save(user);
        // 分配角色
        saveUserRoles(user.getId(), dto.getRoleIds());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserDTO dto) {
        if (dto.getId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        SysUser existing = this.getById(dto.getId());
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        SysUser user = new SysUser();
        BeanUtils.copyProperties(dto, user);
        // 不通过 DTO 修改密码（密码走重置/改密接口）
        user.setPassword(null);
        this.updateById(user);
        // 重新分配角色
        if (dto.getRoleIds() != null) {
            sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getUserId, dto.getId()));
            saveUserRoles(dto.getId(), dto.getRoleIds());
        }
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        if (!StringUtils.hasText(newPassword)) {
            throw new BusinessException("新密码不能为空");
        }
        SysUser user = new SysUser();
        user.setId(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(user);
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        SysUser user = this.getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        this.updateById(user);
    }

    @Override
    public void toggleStatus(Long userId, Integer status) {
        this.update(new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getStatus, status));
        // 禁用时清除权限缓存
        if (status != null && status == 0) {
            sysPermissionService.clearUserCache(userId);
        }
    }

    @Override
    public void updateLastLoginTime(Long userId) {
        // SysUser 没有 lastLoginAt 字段，刷新 updateTime 作为最后登录时间
        this.update(new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, userId)
                .set(SysUser::getUpdateTime, LocalDateTime.now()));
    }

    @Override
    public UserVO toUserVO(SysUser user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    public IPage<UserVO> pageUsers(long pageNum, long pageSize, String username, Integer status) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        IPage<SysUser> userPage = this.page(page, wrapper);
        // 转换为 VO（脱敏）
        return userPage.convert(this::toUserVO);
    }

    /**
     * 保存用户-角色关联
     */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return;
        }
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            sysUserRoleMapper.insert(ur);
        }
    }

    @Override
    public IPage<UserVO> pageUsersWithRoles(long pageNum, long pageSize, String username, Integer status, Long roleId) {
        MPJLambdaWrapper<SysUser> wrapper = new MPJLambdaWrapper<SysUser>()
                .selectAll(SysUser.class)
                .selectCollection(SysRole.class, UserVO::getRoles)
                .leftJoin(SysUserRole.class, SysUserRole::getUserId, SysUser::getId)
                .leftJoin(SysRole.class, SysRole::getId, SysUserRole::getRoleId)
                .like(StringUtils.hasText(username), SysUser::getUsername, username)
                .eq(status != null, SysUser::getStatus, status)
                .eq(roleId != null, SysRole::getId, roleId)
                .orderByDesc(SysUser::getCreateTime);

        Page<UserVO> page = new Page<>(pageNum, pageSize);
        IPage<UserVO> result = baseMapper.selectJoinPage(page, UserVO.class, wrapper);
        result.getRecords().forEach(vo -> vo.setPassword(null));
        return result;
    }

    @Override
    public List<SysRole> getRolesByUserId(Long userId) {
        MPJLambdaWrapper<SysRole> wrapper = new MPJLambdaWrapper<SysRole>()
                .selectAll(SysRole.class)
                .leftJoin(SysUserRole.class, SysUserRole::getRoleId, SysRole::getId)
                .eq(SysUserRole::getUserId, userId)
                .orderByAsc(SysRole::getId);
        return sysRoleMapper.selectJoinList(SysRole.class, wrapper).stream()
                .filter(r -> r.getId() != null)
                .collect(Collectors.toList());
    }
}
