package com.dataphub.warehouse.controller;

import com.dataphub.common.R;
import com.dataphub.warehouse.entity.WhTable;
import com.dataphub.warehouse.service.WhTableService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数仓表控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/warehouse/table")
@RequiredArgsConstructor
public class WhTableController {

    private final WhTableService whTableService;

    @GetMapping("/model/{modelId}")
    public R<List<WhTable>> listByModel(@PathVariable Long modelId) {
        return R.ok(whTableService.listByModel(modelId));
    }

    @GetMapping("/{id}")
    public R<WhTable> detail(@PathVariable Long id) {
        return R.ok(whTableService.getDetail(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody WhTable table) {
        whTableService.create(table);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody WhTable table) {
        whTableService.update(table);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        whTableService.delete(id);
        return R.ok();
    }

    @PostMapping("/refresh/{id}")
    public R<Void> refresh(@PathVariable Long id) {
        whTableService.refreshMetadata(id);
        return R.ok();
    }

}
