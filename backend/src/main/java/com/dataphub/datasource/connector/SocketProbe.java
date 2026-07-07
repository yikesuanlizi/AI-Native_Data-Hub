package com.dataphub.datasource.connector;

import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.net.Socket;

/**
 * TCP 端口探测工具
 * <p>
 * 用于在未引入客户端 SDK 的情况下验证 Kafka / MongoDB / Redis / MQTT / RabbitMQ 等
 * 服务的网络可达性。
 *
 * @author DataHub
 */
@Slf4j
public final class SocketProbe {

    private SocketProbe() {
    }

    /**
     * 探测 host:port 是否可建立 TCP 连接，超时秒。
     */
    public static boolean reachable(String host, int port, int timeoutMillis) {
        if (host == null || host.isBlank() || port <= 0) {
            return false;
        }
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, port), timeoutMillis);
            return socket.isConnected();
        } catch (Exception e) {
            log.debug("TCP 探测失败 {}:{} - {}", host, port, e.getMessage());
            return false;
        }
    }

    /**
     * 探测 host:port 是否可达（默认 5 秒超时）。
     */
    public static boolean reachable(String host, int port) {
        return reachable(host, port, 5000);
    }

    /**
     * 探测并返回耗时（毫秒），不可达返回 -1。
     */
    public static long ping(String host, int port, int timeoutMillis) {
        long start = System.currentTimeMillis();
        if (reachable(host, port, timeoutMillis)) {
            return System.currentTimeMillis() - start;
        }
        return -1L;
    }
}
