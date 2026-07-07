package com.dataphub.quality.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.quality.entity.QualityTaskLog;
import com.dataphub.quality.service.QualityTaskLogService;
import com.dataphub.quality.vo.QualityTaskLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 质量任务执行日志控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/quality/task-log")
@RequiredArgsConstructor
public class QualityTaskLogController {

    private final QualityTaskLogService qualityTaskLogService;

    @GetMapping("/page")
    public R<PageResult<QualityTaskLogVO>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String ruleName,
            @RequestParam(required = false) Integer result) {
        return R.ok(qualityTaskLogService.page(pageNum, pageSize, ruleName, result));
    }

    @GetMapping("/task/{taskId}")
    public R<List<QualityTaskLog>> listByTask(@PathVariable Long taskId) {
        return R.ok(qualityTaskLogService.listByTask(taskId));
    }

    @GetMapping("/rule/{ruleId}")
    public R<List<QualityTaskLog>> listByRule(@PathVariable Long ruleId) {
        return R.ok(qualityTaskLogService.listByRule(ruleId));
    }

}
