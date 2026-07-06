package com.dataphub.etl.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.etl.entity.EtlPipeline;
import com.dataphub.etl.service.EtlPipelineService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * ETL 流水线控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/etl/pipeline")
@RequiredArgsConstructor
public class EtlPipelineController {

    private final EtlPipelineService etlPipelineService;

    @GetMapping("/page")
    public R<PageResult<EtlPipeline>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        PageResult<EtlPipeline> result = etlPipelineService.list(pageNum, pageSize, keyword, status);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<EtlPipeline> detail(@PathVariable Long id) {
        return R.ok(etlPipelineService.getDetail(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody EtlPipeline pipeline) {
        etlPipelineService.create(pipeline);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody EtlPipeline pipeline) {
        etlPipelineService.update(pipeline);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        etlPipelineService.delete(id);
        return R.ok();
    }

    @PostMapping("/start/{id}")
    public R<Void> start(@PathVariable Long id) {
        etlPipelineService.start(id);
        return R.ok();
    }

    @PostMapping("/stop/{id}")
    public R<Void> stop(@PathVariable Long id) {
        etlPipelineService.stop(id);
        return R.ok();
    }

}
