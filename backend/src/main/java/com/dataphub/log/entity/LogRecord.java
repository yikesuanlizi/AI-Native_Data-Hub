package com.dataphub.log.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 日志记录实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("log_record")
public class LogRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 日志类型：LOGIN登录/OPERATION操作/SQL执行/SYSTEM系统/ERROR错误/AUDIT审计 */
    private String logType;
    /** 模块名 */
    private String moduleName;
    /** 操作名 */
    private String actionName;
    /** 用户ID */
    private Long userId;
    /** 用户名 */
    private String username;
    /** 请求方法：GET/POST/PUT/DELETE */
    private String requestMethod;
    /** 请求URL */
    private String requestUrl;
    /** 请求参数 */
    private String requestParams;
    /** 响应状态码（HTTP状态码） */
    private Integer responseStatus;
    /** 耗时（毫秒） */
    private Long costMs;
    /** IP地址 */
    private String ip;
    /** User-Agent */
    private String userAgent;
    /** 错误信息 */
    private String errorMessage;
    /** 额外信息JSON */
    private String extrasJson;
    /** 日志时间 */
    private LocalDateTime logTime;

}
