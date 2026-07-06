package com.dataphub.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.auth.entity.SysPermission;
import com.dataphub.auth.entity.SysRole;
import com.dataphub.auth.entity.SysRolePermission;
import com.dataphub.auth.entity.SysUserRole;
import com.dataphub.auth.mapper.SysPermissionMapper;
import com.dataphub.auth.mapper.SysRoleMapper;
import com.dataphub.auth.mapper.SysRolePermissionMapper;
import com.dataphub.auth.mapper.SysUserRoleMapper;
import com.dataphub.auth.service.SysPermissionService;
import com.dataphub.common.BusinessException;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 权限服务实现
 * <p>
 * 权限/角色编码以 Set 形式缓存到 Redis，TTL 30 分钟
 *
 * @author DataHub
 */
@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission> implements SysPermissionService {

    private static final String CACHE_PERM_PREFIX = "datahub:perm:user:";
    private static final String CACHE_ROLE_PREFIX = "datahub:role:user:";
    private static final long CACHE_TTL_MINUTES = 30;

    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysRoleMapper sysRoleMapper;
    private final StringRedisTemplate redisTemplate;

    public SysPermissionServiceImpl(SysUserRoleMapper sysUserRoleMapper,
                                    SysRolePermissionMapper sysRolePermissionMapper,
                                    SysRoleMapper sysRoleMapper,
                                    StringRedisTemplate redisTemplate) {
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRolePermissionMapper = sysRolePermissionMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public List<String> getUserPermissionCodes(Long userId) {
        String key = CACHE_PERM_PREFIX + userId;
        List<String> cached = redisTemplate.opsForList().range(key, 0, -1);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }
        // 缓存未命中，查库：用 MPJ 联表 user_role -> role_permission -> permission
        List<SysPermission> permissions = selectPermissionsByUserId(userId);
        List<String> codes = permissions.stream()
                .map(SysPermission::getPermissionCode)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        if (!codes.isEmpty()) {
            redisTemplate.opsForList().rightPushAll(key, codes);
            redisTemplate.expire(key, CACHE_TTL_MINUTES, TimeUnit.MINUTES);
        }
        return codes;
    }

    @Override
    public List<String> getUserRoleCodes(Long userId) {
        String key = CACHE_ROLE_PREFIX + userId;
        List<String> cached = redisTemplate.opsForList().range(key, 0, -1);
        if (cached != null && !cached.isEmpty()) {
            return cached;
        }
        List<SysRole> roles = selectRolesByUserId(userId);
        List<String> codes = roles.stream()
                .map(SysRole::getRoleCode)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        if (!codes.isEmpty()) {
            redisTemplate.opsForList().rightPushAll(key, codes);
            redisTemplate.expire(key, CACHE_TTL_MINUTES, TimeUnit.MINUTES);
        }
        return codes;
    }

    @Override
    public void refreshUserCache(Long userId) {
        clearUserCache(userId);
        getUserPermissionCodes(userId);
        getUserRoleCodes(userId);
    }

    @Override
    public void clearUserCache(Long userId) {
        redisTemplate.delete(CACHE_PERM_PREFIX + userId);
        redisTemplate.delete(CACHE_ROLE_PREFIX + userId);
    }

    @Override
    public List<SysPermission> listAll() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysPermission::getSortOrder);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<SysPermission> buildPermissionTree() {
        List<SysPermission> all = listAll();
        // 找出根节点（parentId 为 0 或 null）
        List<SysPermission> roots = all.stream()
                .filter(p -> p.getParentId() == null || p.getParentId() == 0L)
                .sorted(Comparator.comparingInt(p -> p.getSortOrder() == null ? 0 : p.getSortOrder()))
                .collect(Collectors.toList());
        return roots;
    }

    @Override
    public List<SysPermission> getPermissionsByRoleId(Long roleId) {
        if (roleId == null) {
            throw new BusinessException("角色ID不能为空");
        }
        // MPJ 联表 role_permission -> permission
        MPJLambdaWrapper<SysPermission> wrapper = new MPJLambdaWrapper<SysPermission>()
                .selectAll(SysPermission.class)
                .leftJoin(SysRolePermission.class, SysRolePermission::getPermissionId, SysPermission::getId)
                .eq(SysRolePermission::getRoleId, roleId)
                .orderByAsc(SysPermission::getSortOrder);
        return baseMapper.selectJoinList(SysPermission.class, wrapper);
    }

    @Override
    public void createPermission(SysPermission permission) {
        if (!StringUtils.hasText(permission.getPermissionCode())) {
            throw new BusinessException("权限编码不能为空");
        }
        // 校验编码唯一
        long count = this.count(new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getPermissionCode, permission.getPermissionCode()));
        if (count > 0) {
            throw new BusinessException("权限编码已存在");
        }
        if (permission.getParentId() == null) {
            permission.setParentId(0L);
        }
        if (permission.getSortOrder() == null) {
            permission.setSortOrder(0);
        }
        this.save(permission);
    }

    @Override
    public void updatePermission(SysPermission permission) {
        if (permission.getId() == null) {
            throw new BusinessException("权限ID不能为空");
        }
        this.updateById(permission);
    }

    @Override
    public void deletePermission(Long id) {
        // 检查是否有子节点
        long childCount = this.count(new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException("存在子权限，请先删除子权限");
        }
        this.removeById(id);
    }

    /**
     * 通过 userId 联表查询权限列表（user_role -> role_permission -> permission）
     */
    private List<SysPermission> selectPermissionsByUserId(Long userId) {
        MPJLambdaWrapper<SysPermission> wrapper = new MPJLambdaWrapper<SysPermission>()
                .selectAll(SysPermission.class)
                .leftJoin(SysRolePermission.class, SysRolePermission::getPermissionId, SysPermission::getId)
                .leftJoin(SysUserRole.class, SysUserRole::getRoleId, SysRolePermission::getRoleId)
                .eq(SysUserRole::getUserId, userId);
        return baseMapper.selectJoinList(SysPermission.class, wrapper);
    }

    /**
     * 通过 userId 联表查询角色列表（user_role -> role）
     */
    private List<SysRole> selectRolesByUserId(Long userId) {
        MPJLambdaWrapper<SysRole> wrapper = new MPJLambdaWrapper<SysRole>()
                .selectAll(SysRole.class)
                .leftJoin(SysUserRole.class, SysUserRole::getRoleId, SysRole::getId)
                .eq(SysUserRole::getUserId, userId)
                .orderByAsc(SysRole::getId);
        return sysRoleMapper.selectJoinList(SysRole.class, wrapper).stream()
                .filter(r -> r.getId() != null)
                .collect(Collectors.toList());
    }

    /**
     * 递归构建子节点（预留扩展，当前 buildPermissionTree 仅返回根节点列表）
     */
    @SuppressWarnings("unused")
    private List<SysPermission> buildChildren(SysPermission parent, List<SysPermission> all) {
        List<SysPermission> children = new ArrayList<>();
        for (SysPermission p : all) {
            if (parent.getId().equals(p.getParentId())) {
                children.add(p);
            }
        }
        return children;
    }
}
