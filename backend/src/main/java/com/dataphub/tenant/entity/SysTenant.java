package com.dataphub.tenant.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 租户表
 * <p>
 * 系统级表（在 IGNORE_TABLES 中，不受多租户拦截器影响）
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_tenant")
public class SysTenant extends BaseEntity {

    /** 租户名称 */
    private String tenantName;

    /** 租户编码（唯一） */
    private String tenantCode;

    /** 联系人 */
    private String contact;

    /** 联系电话 */
    private String phone;

    /** 联系邮箱 */
    private String email;

    /** 状态：1启用 0禁用 */
    private Integer status;

    /** 过期时间 */
    private LocalDateTime expireAt;

    /** 用户数量配额 */
    private Integer quotaUsers;

    /** 数据源数量配额 */
    private Integer quotaDatasources;

    /** 每月AI Token配额 */
    private Long quotaAiTokensMonthly;
}
