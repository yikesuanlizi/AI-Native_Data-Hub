package com.dataphub.log.service;

import com.dataphub.common.PageResult;
import com.dataphub.log.entity.LogRecord;

import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;

/**
 * 日志检索服务（Phase 7.5）
 * <p>
 * 优先使用 Elasticsearch 全文检索；ES 不可用时降级为数据库 like 查询。
 *
 * @author DataHub
 */
public interface LogSearchService {

    /**
     * 全文检索日志
     *
     * @param keyword    关键词（在 actionName / username / requestUrl / requestParams / errorMessage / moduleName 中匹配）
     * @param logType    日志类型过滤
     * @param moduleName 模块名过滤
     * @param username   用户名过滤（精确）
     * @param startTime  起始时间
     * @param endTime    截止时间
     * @param pageNum    页码（从 1 开始）
     * @param pageSize   每页大小
     */
    PageResult<LogRecord> search(String keyword, String logType, String moduleName,
                                  String username, LocalDateTime startTime, LocalDateTime endTime,
                                  int pageNum, int pageSize);

    /**
     * 索引单条日志到 ES
     */
    void indexLog(LogRecord logRecord);

    /**
     * 从 PostgreSQL 全量重建 ES 索引
     * <p>
     * Phase 7.5 改造：方法在 logExecutor 线程池异步执行，避免长时间占用 Tomcat 主线程池。
     * 调用方可通过返回的 CompletableFuture 选择 .join() 同步等待或异步回调。
     *
     * @return 索引文档数（异步结果）
     */
    CompletableFuture<Long> reindexAll();

    /**
     * ES 是否可用
     */
    boolean isEsAvailable();

}
