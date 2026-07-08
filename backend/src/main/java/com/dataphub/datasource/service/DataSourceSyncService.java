package com.dataphub.datasource.service;

import com.dataphub.datasource.entity.DatasourceConfig;

import java.util.concurrent.CompletableFuture;

/**
 * 数据源元数据同步服务
 * <p>
 * 通过 JDBC DatabaseMetaData 扫描目标库的库/表/字段，结果写入 meta_* 表
 *
 * @author DataHub
 */
public interface DataSourceSyncService {

    /**
     * 异步同步元数据（走 ragExecutor 线程池）。
     * <p>
     * 扫描期间不再持有长事务与 DB 连接：删除旧元数据与扫描写入均在异步线程内分批提交，
     * 调用方提交后立即返回，不阻塞。
     *
     * @param config           数据源配置（含密文密码）
     * @param decryptedPassword 已解密的明文密码
     * @return 异步执行结果（调用方通常不等待，失败仅记日志）
     */
    CompletableFuture<Void> sync(DatasourceConfig config, String decryptedPassword);
}
