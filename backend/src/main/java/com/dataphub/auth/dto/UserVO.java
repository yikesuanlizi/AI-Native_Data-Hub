package com.dataphub.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

import com.dataphub.auth.entity.SysRole;

@Data
@Schema(description = "用户信息")
public class UserVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "状态：1启用 0禁用")
    private Integer status;

    @Schema(description = "密码（仅内部使用，不返回前端）")
    private String password;

    @Schema(description = "角色列表")
    private List<SysRole> roles;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
