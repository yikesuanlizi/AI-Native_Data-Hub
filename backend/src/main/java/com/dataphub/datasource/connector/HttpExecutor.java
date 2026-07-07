package com.dataphub.datasource.connector;

import lombok.extern.slf4j.Slf4j;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Connector 通用 HTTP 工具
 * <p>
 * 封装 java.net.http.HttpClient 的常用调用，
 * 供对象存储 / HTTP API / 搜索引擎 / 消息队列等 Connector 复用。
 *
 * @author DataHub
 */
@Slf4j
public final class HttpExecutor {

    /** 单例 HttpClient（JDK 11+ 自带，无需引入新依赖） */
    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private HttpExecutor() {
    }

    public static HttpClient client() {
        return CLIENT;
    }

    /**
     * 执行 GET 请求并返回响应体字符串，失败抛 RuntimeException。
     */
    public static String getString(String url) {
        return getString(url, null, null);
    }

    /**
     * 执行 GET 请求（可带 Basic Auth）。
     */
    public static String getString(String url, String user, String password) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .GET();
            applyBasicAuth(builder, user, password);
            HttpResponse<String> resp = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return resp.body();
        } catch (Exception e) {
            throw new RuntimeException("HTTP GET 失败: " + url + " - " + e.getMessage(), e);
        }
    }

    /**
     * 执行请求并返回完整 HttpResponse（含状态码、响应体），失败抛 RuntimeException。
     */
    public static HttpResponse<String> request(String method, String url, String body,
                                                String user, String password) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .method(method, body == null
                            ? HttpRequest.BodyPublishers.noBody()
                            : HttpRequest.BodyPublishers.ofString(body));
            applyBasicAuth(builder, user, password);
            return CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        } catch (Exception e) {
            throw new RuntimeException("HTTP " + method + " 失败: " + url + " - " + e.getMessage(), e);
        }
    }

    /**
     * 仅检测 URL 是否可达（任意 HTTP 响应都算可达，包括 4xx）。
     */
    public static boolean reachable(String url, String user, String password) {
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(8))
                    .GET();
            applyBasicAuth(builder, user, password);
            HttpResponse<Void> resp = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.discarding());
            int code = resp.statusCode();
            // 5xx 视为不可达，其他都算可达（包括 401/403/404）
            return code < 500;
        } catch (Exception e) {
            log.debug("HTTP 可达性检测失败: {} - {}", url, e.getMessage());
            return false;
        }
    }

    private static void applyBasicAuth(HttpRequest.Builder builder, String user, String password) {
        if (user != null && !user.isEmpty() && password != null && !password.isEmpty()) {
            String token = java.util.Base64.getEncoder()
                    .encodeToString((user + ":" + password).getBytes(java.nio.charset.StandardCharsets.UTF_8));
            builder.header("Authorization", "Basic " + token);
        }
    }
}
