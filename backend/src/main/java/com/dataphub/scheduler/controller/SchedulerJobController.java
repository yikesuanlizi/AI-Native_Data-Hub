package com.dataphub.scheduler.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.scheduler.entity.SchedulerJob;
import com.dataphub.scheduler.entity.SchedulerLog;
import com.dataphub.scheduler.service.SchedulerJobService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 调度任务控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/scheduler/job")
@RequiredArgsConstructor
public class SchedulerJobController {

    private final SchedulerJobService schedulerJobService;

    @GetMapping("/page")
    public R<PageResult<SchedulerJob>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) String jobGroup,
            @RequestParam(required = false) Integer status) {
        PageResult<SchedulerJob> result = schedulerJobService.list(pageNum, pageSize, keyword, jobType, jobGroup, status);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<SchedulerJob> detail(@PathVariable Long id) {
        return R.ok(schedulerJobService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody SchedulerJob job) {
        schedulerJobService.create(job);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody SchedulerJob job) {
        schedulerJobService.update(job);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        schedulerJobService.delete(id);
        return R.ok();
    }

    @PostMapping("/pause/{id}")
    public R<Void> pause(@PathVariable Long id) {
        schedulerJobService.pause(id);
        return R.ok();
    }

    @PostMapping("/resume/{id}")
    public R<Void> resume(@PathVariable Long id) {
        schedulerJobService.resume(id);
        return R.ok();
    }

    @PostMapping("/trigger/{id}")
    public R<SchedulerLog> trigger(@PathVariable Long id) {
        return R.ok(schedulerJobService.trigger(id));
    }

    @GetMapping("/group/{group}")
    public R<List<SchedulerJob>> listByGroup(@PathVariable("group") String jobGroup) {
        return R.ok(schedulerJobService.listByGroup(jobGroup));
    }

    @GetMapping("/type/{type}")
    public R<List<SchedulerJob>> listByType(@PathVariable("type") String jobType) {
        return R.ok(schedulerJobService.listByType(jobType));
    }

    @GetMapping("/next-fire/{id}")
    public R<LocalDateTime> nextFireTime(@PathVariable Long id) {
        return R.ok(schedulerJobService.getNextFireTime(id));
    }

}
