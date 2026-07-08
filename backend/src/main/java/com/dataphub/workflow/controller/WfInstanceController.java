package com.dataphub.workflow.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.workflow.entity.WfInstance;
import com.dataphub.workflow.entity.WfNodeLog;
import com.dataphub.workflow.service.WfInstanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 工作流实例控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/workflow/instance")
@RequiredArgsConstructor
public class WfInstanceController {

    private final WfInstanceService wfInstanceService;

    @GetMapping("/page")
    public R<PageResult<WfInstance>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long wfId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String triggerType) {
        PageResult<WfInstance> result = wfInstanceService.list(pageNum, pageSize, wfId, status, triggerType);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<WfInstance> detail(@PathVariable Long id) {
        return R.ok(wfInstanceService.getById(id));
    }

    @PostMapping("/cancel/{id}")
    public R<Void> cancel(@PathVariable Long id) {
        wfInstanceService.cancel(id);
        return R.ok();
    }

    @PostMapping("/retry/{id}")
    public R<Long> retry(@PathVariable Long id) {
        // 返回新创建的 RUNNING 实例 ID，前端可据此轮询实例进度
        return R.ok(wfInstanceService.retry(id));
    }

    @GetMapping("/{instanceId}/nodes")
    public R<List<WfNodeLog>> nodeLogs(@PathVariable Long instanceId) {
        return R.ok(wfInstanceService.listNodeLogs(instanceId));
    }

}
