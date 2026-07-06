package com.dataphub.common;

import lombok.Getter;

@Getter
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未登录或token已过期"),
    FORBIDDEN(403, "没有相关权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    TENANT_NOT_FOUND(1001, "租户不存在"),
    DATA_SOURCE_NOT_FOUND(1002, "数据源不存在"),
    DATA_SOURCE_CONNECT_FAIL(1003, "数据源连接失败"),
    SQL_EXECUTE_FAIL(1004, "SQL执行失败"),
    MODEL_CONFIG_NOT_FOUND(1005, "模型配置不存在"),
    MODEL_CONNECT_FAIL(1006, "模型连接失败"),
    AI_SERVICE_UNAVAILABLE(1007, "AI服务不可用"),
    USER_NOT_FOUND(2001, "用户不存在"),
    PASSWORD_ERROR(2002, "密码错误"),
    USER_DISABLED(2003, "用户已禁用"),
    USERNAME_EXIST(2004, "用户名已存在");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

}
