package com.dataphub.workflow.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.workflow.entity.WfDefinition;
import com.dataphub.workflow.service.WfDefinitionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 工作流定义控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/workflow/definition")
@RequiredArgsConstructor
public class WfDefinitionController {

    private final WfDefinitionService wfDefinitionService;

    @GetMapping("/page")
    public R<PageResult<WfDefinition>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status) {
        PageResult<WfDefinition> result = wfDefinitionService.list(pageNum, pageSize, keyword, category, status);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<WfDefinition> detail(@PathVariable Long id) {
        return R.ok(wfDefinitionService.getDetailById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody WfDefinition definition) {
        wfDefinitionService.create(definition);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody WfDefinition definition) {
        wfDefinitionService.update(definition);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        wfDefinitionService.delete(id);
        return R.ok();
    }

    @PostMapping("/publish/{id}")
    public R<Void> publish(@PathVariable Long id) {
        wfDefinitionService.publish(id);
        return R.ok();
    }

    @PostMapping("/copy/{id}")
    public R<WfDefinition> copy(@PathVariable Long id) {
        return R.ok(wfDefinitionService.copy(id));
    }

    @PostMapping("/{id}/run")
    public R<Long> run(@PathVariable Long id) {
        // 返回新创建的 RUNNING 实例 ID，前端可据此轮询实例进度
        return R.ok(wfDefinitionService.execute(id));
    }

}
