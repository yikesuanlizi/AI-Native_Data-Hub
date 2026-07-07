package com.dataphub.quality.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.quality.entity.QualityReport;
import com.dataphub.quality.service.QualityReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 质量报告控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/quality/report")
@RequiredArgsConstructor
public class QualityReportController {

    private final QualityReportService qualityReportService;

    @GetMapping("/page")
    public R<PageResult<QualityReport>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long taskId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        PageResult<QualityReport> result = qualityReportService.list(pageNum, pageSize, taskId, startDate, endDate);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<QualityReport> detail(@PathVariable Long id) {
        return R.ok(qualityReportService.getById(id));
    }

    @GetMapping("/task/{taskId}")
    public R<List<QualityReport>> listByTask(@PathVariable Long taskId) {
        return R.ok(qualityReportService.listByTask(taskId));
    }

    @PostMapping("/generate/{taskId}")
    public R<QualityReport> generate(@PathVariable Long taskId) {
        return R.ok(qualityReportService.generateReport(taskId));
    }

    @GetMapping("/date")
    public R<List<QualityReport>> listByDateRange(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return R.ok(qualityReportService.listByDateRange(startDate, endDate));
    }

}
