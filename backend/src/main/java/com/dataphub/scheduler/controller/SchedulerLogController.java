package com.dataphub.scheduler.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.scheduler.entity.SchedulerLog;
import com.dataphub.scheduler.service.SchedulerLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 调度日志控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/scheduler/log")
@RequiredArgsConstructor
public class SchedulerLogController {

    private final SchedulerLogService schedulerLogService;

    @GetMapping("/page")
    public R<PageResult<SchedulerLog>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long jobId,
            @RequestParam(required = false) String jobName,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String triggerType,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {
        PageResult<SchedulerLog> result = schedulerLogService.list(pageNum, pageSize, jobId, jobName, status, triggerType, startDate, endDate);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<SchedulerLog> detail(@PathVariable Long id) {
        return R.ok(schedulerLogService.getById(id));
    }

    @GetMapping("/job/{jobId}")
    public R<List<SchedulerLog>> listByJob(@PathVariable Long jobId) {
        return R.ok(schedulerLogService.listByJob(jobId));
    }

    @DeleteMapping("/clean")
    public R<Integer> clean(@RequestParam(defaultValue = "30") int days) {
        return R.ok(schedulerLogService.clean(days));
    }

}
