package com.dataphub.etl.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.etl.entity.EtlTask;
import com.dataphub.etl.service.EtlTaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * ETL 任务实例控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/etl/task")
@RequiredArgsConstructor
public class EtlTaskController {

    private final EtlTaskService etlTaskService;

    @GetMapping("/page")
    public R<PageResult<EtlTask>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long pipelineId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String triggerType) {
        PageResult<EtlTask> result = etlTaskService.list(pageNum, pageSize, pipelineId, status, triggerType);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<EtlTask> detail(@PathVariable Long id) {
        return R.ok(etlTaskService.getById(id));
    }

    @PostMapping("/cancel/{id}")
    public R<Void> cancel(@PathVariable Long id) {
        etlTaskService.cancel(id);
        return R.ok();
    }

    @PostMapping("/retry/{id}")
    public R<Void> retry(@PathVariable Long id) {
        etlTaskService.retry(id);
        return R.ok();
    }

}
