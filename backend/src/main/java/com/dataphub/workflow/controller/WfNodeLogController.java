package com.dataphub.workflow.controller;

import com.dataphub.common.R;
import com.dataphub.workflow.entity.WfNodeLog;
import com.dataphub.workflow.service.WfNodeLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 节点执行日志控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/workflow/node-log")
@RequiredArgsConstructor
public class WfNodeLogController {

    private final WfNodeLogService wfNodeLogService;

    @GetMapping("/instance/{instanceId}")
    public R<List<WfNodeLog>> listByInstance(@PathVariable Long instanceId) {
        return R.ok(wfNodeLogService.listByInstance(instanceId));
    }

}
