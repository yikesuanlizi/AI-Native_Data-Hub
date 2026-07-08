package com.dataphub.log.controller;

import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.log.entity.LogRecord;
import com.dataphub.log.service.LogSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletionException;

/**
 * 日志检索控制器（Phase 7.5）
 * <p>
 * 提供 Elasticsearch 全文检索、索引重建等能力。
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/log/search")
@RequiredArgsConstructor
public class LogSearchController {

    private final LogSearchService logSearchService;

    /**
     * 全文检索日志
     */
    @GetMapping
    public R<PageResult<LogRecord>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String logType,
            @RequestParam(required = false) String moduleName,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        PageResult<LogRecord> result = logSearchService.search(
                keyword, logType, moduleName, username, startTime, endTime, pageNum, pageSize);
        return R.ok(result);
    }

    /**
     * 从 PostgreSQL 重建 ES 索引
     * <p>
     * Phase 7.5 改造：reindexAll 在 logExecutor 线程池异步执行，
     * 此处用 .join() 阻塞当前 HTTP 请求线程等待结果返回处理条数。
     * 重活儿在 logExecutor 执行，避免占用 Tomcat 主线程池；解包
     * CompletionException 以让原 BusinessException 走全局异常处理器。
     */
    @PostMapping("/reindex")
    public R<Long> reindex() {
        try {
            return R.ok(logSearchService.reindexAll().join());
        } catch (CompletionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof BusinessException be) {
                throw be;
            }
            throw e;
        }
    }

    /**
     * ES 状态
     */
    @GetMapping("/status")
    public R<Map<String, Object>> status() {
        Map<String, Object> status = new HashMap<>();
        status.put("esAvailable", logSearchService.isEsAvailable());
        return R.ok(status);
    }

}
