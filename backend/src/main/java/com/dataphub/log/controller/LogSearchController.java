package com.dataphub.log.controller;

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
     */
    @PostMapping("/reindex")
    public R<Long> reindex() {
        return R.ok(logSearchService.reindexAll());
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
