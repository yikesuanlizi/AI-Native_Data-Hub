package com.dataphub.warehouse.controller;

import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import com.dataphub.warehouse.entity.WhModel;
import com.dataphub.warehouse.service.WhModelService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数仓模型控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/warehouse/model")
@RequiredArgsConstructor
public class WhModelController {

    private final WhModelService whModelService;

    @GetMapping("/page")
    public R<PageResult<WhModel>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String layerType,
            @RequestParam(required = false) Integer status) {
        PageResult<WhModel> result = whModelService.list(pageNum, pageSize, keyword, layerType, status);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<WhModel> detail(@PathVariable Long id) {
        return R.ok(whModelService.getDetail(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody WhModel model) {
        whModelService.create(model);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody WhModel model) {
        whModelService.update(model);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        whModelService.delete(id);
        return R.ok();
    }

    @PostMapping("/execute/{id}")
    public R<Long> execute(@PathVariable Long id) {
        // 立即返回 RUNNING 状态 DDL 历史记录 ID，实际 DDL 执行在 aiExecutor 线程池异步进行
        return R.ok(whModelService.executeDdl(id));
    }

    @GetMapping("/layer/{layerType}")
    public R<List<WhModel>> listByLayer(@PathVariable String layerType) {
        return R.ok(whModelService.listByLayer(layerType));
    }

}
