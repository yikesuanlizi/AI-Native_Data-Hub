package com.dataphub.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.auth.dto.UserDTO;
import com.dataphub.auth.entity.SysUser;
import com.dataphub.auth.entity.SysRole;
import com.dataphub.auth.dto.UserVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 用户服务
 *
 * @author DataHub
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 用户名密码登录校验，返回匹配的用户（密码已校验通过）
     */
    SysUser login(String username, String password);

    /**
     * 新增用户（密码 BCrypt 加密 + 分配角色）
     */
    void createUser(UserDTO dto);

    /**
     * 修改用户（含角色重新分配）
     */
    void updateUser(UserDTO dto);

    /**
     * 重置密码
     */
    void resetPassword(Long userId, String newPassword);

    /**
     * 修改密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);

    /**
     * 启用/禁用用户
     */
    void toggleStatus(Long userId, Integer status);

    /**
     * 更新最后登录时间
     */
    void updateLastLoginTime(Long userId);

    /**
     * 转换为 UserVO（脱敏，不返回密码）
     */
    UserVO toUserVO(SysUser user);

    /**
     * 分页查询用户
     */
    IPage<UserVO> pageUsers(long pageNum, long pageSize, String username, Integer status);

    /**
     * MPJ 联表分页查询用户（带角色列表）
     */
    IPage<UserVO> pageUsersWithRoles(long pageNum, long pageSize, String username, Integer status, Long roleId);

    /**
     * 根据用户ID查询角色列表（MPJ 联表）
     */
    List<SysRole> getRolesByUserId(Long userId);
}
