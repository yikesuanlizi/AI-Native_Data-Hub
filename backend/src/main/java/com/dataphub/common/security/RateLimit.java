package com.dataphub.common.security;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流注解
 * <p>
 * Phase 7.4 安全加固：方法级限流控制
 * <p>
 * 用法：
 * <pre>
 * &#64;RateLimit(qps = 5)  // 每用户每秒最多 5 次
 * public R&lt;String&gt; chat(@RequestBody Map body) { ... }
 *
 * &#64;RateLimit(qps = 1, path = "ai-chat")  // 自定义限流键
 * </pre>
 *
 * @author DataHub
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {

    /**
     * 每秒最大请求数（每用户独立计数）
     */
    int qps() default 10;

    /**
     * 限流键（默认使用方法签名）
     */
    String key() default "";

    /**
     * 提示信息（被限流时返回）
     */
    String message() default "请求过于频繁，请稍后重试";

}
