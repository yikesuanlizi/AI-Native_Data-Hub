package com.dataphub.quality.controller;

import com.dataphub.common.R;
import com.dataphub.quality.entity.QualityTaskLog;
import com.dataphub.quality.service.QualityTaskLogService;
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

    @GetMapping("/task/{taskId}")
    public R<List<QualityTaskLog>> listByTask(@PathVariable Long taskId) {
        return R.ok(qualityTaskLogService.listByTask(taskId));
    }

    @GetMapping("/rule/{ruleId}")
    public R<List<QualityTaskLog>> listByRule(@PathVariable Long ruleId) {
        return R.ok(qualityTaskLogService.listByRule(ruleId));
    }

}
