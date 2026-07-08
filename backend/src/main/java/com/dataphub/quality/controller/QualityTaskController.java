package com.dataphub.quality.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.quality.entity.QualityTask;
import com.dataphub.quality.entity.QualityTaskLog;
import com.dataphub.quality.service.QualityTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 质量检查任务控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/quality/task")
@RequiredArgsConstructor
public class QualityTaskController {

    private final QualityTaskService qualityTaskService;

    @GetMapping("/page")
    public R<PageResult<QualityTask>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        PageResult<QualityTask> result = qualityTaskService.list(pageNum, pageSize, keyword, status);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<QualityTask> detail(@PathVariable Long id) {
        return R.ok(qualityTaskService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody QualityTask task) {
        qualityTaskService.create(task);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody QualityTask task) {
        qualityTaskService.update(task);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        qualityTaskService.delete(id);
        return R.ok();
    }

    @PostMapping("/execute/{id}")
    public R<Long> execute(@PathVariable Long id) {
        // 返回新创建的 RUNNING 汇总日志 ID，前端可据此轮询任务执行进度
        return R.ok(qualityTaskService.execute(id));
    }

    @GetMapping("/{taskId}/logs")
    public R<List<QualityTaskLog>> logs(@PathVariable Long taskId) {
        return R.ok(qualityTaskService.listLogs(taskId));
    }

}
