package com.dataphub.log.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.log.entity.LogRecord;
import com.dataphub.log.service.LogRecordService;
import com.dataphub.log.vo.LogStatisticsVO;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 日志记录控制器
 *
 * @author DataHub
 */
@Slf4j
@RestController
@RequestMapping("/api/log/record")
@RequiredArgsConstructor
public class LogRecordController {

    private final LogRecordService logRecordService;

    @GetMapping("/page")
    public R<PageResult<LogRecord>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String logType,
            @RequestParam(required = false) String moduleName,
            @RequestParam(required = false) String username) {
        PageResult<LogRecord> result = logRecordService.list(pageNum, pageSize, logType, moduleName, username);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<LogRecord> detail(@PathVariable Long id) {
        return R.ok(logRecordService.getById(id));
    }

    @GetMapping("/type/{logType}")
    public R<List<LogRecord>> listByType(@PathVariable String logType) {
        return R.ok(logRecordService.listByType(logType));
    }

    @GetMapping("/user/{userId}")
    public R<List<LogRecord>> listByUser(@PathVariable Long userId) {
        return R.ok(logRecordService.listByUser(userId));
    }

    @GetMapping("/module/{moduleName}")
    public R<List<LogRecord>> listByModule(@PathVariable String moduleName) {
        return R.ok(logRecordService.listByModule(moduleName));
    }

    @GetMapping("/statistics")
    public R<LogStatisticsVO> statistics(@RequestParam(defaultValue = "7") int days) {
        return R.ok(logRecordService.statistics(days));
    }

    @DeleteMapping("/clean")
    public R<Integer> clean(@RequestParam(defaultValue = "30") int days) {
        return R.ok(logRecordService.clean(days));
    }

    /**
     * 导出日志为 Excel（Phase 7.5）
     */
    @GetMapping("/export")
    public void export(
            @RequestParam(required = false) String logType,
            @RequestParam(required = false) String moduleName,
            @RequestParam(required = false) String username,
            @RequestParam(defaultValue = "10000") int maxRows,
            HttpServletResponse response) {
        String fileName = URLEncoder.encode("日志记录_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
        try (OutputStream out = response.getOutputStream()) {
            logRecordService.export(out, logType, moduleName, username, maxRows);
            out.flush();
        } catch (Exception e) {
            log.error("日志导出失败", e);
            throw new RuntimeException("日志导出失败: " + e.getMessage(), e);
        }
    }

}
