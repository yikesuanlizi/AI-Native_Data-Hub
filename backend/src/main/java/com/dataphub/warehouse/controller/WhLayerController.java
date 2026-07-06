package com.dataphub.warehouse.controller;

import com.dataphub.common.R;
import com.dataphub.warehouse.entity.WhLayer;
import com.dataphub.warehouse.service.WhLayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数仓分层配置控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/warehouse/layer")
@RequiredArgsConstructor
public class WhLayerController {

    private final WhLayerService whLayerService;

    @GetMapping("/list")
    public R<List<WhLayer>> list() {
        return R.ok(whLayerService.listAll());
    }

    @GetMapping("/{id}")
    public R<WhLayer> detail(@PathVariable Long id) {
        return R.ok(whLayerService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody WhLayer layer) {
        whLayerService.create(layer);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody WhLayer layer) {
        whLayerService.update(layer);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        whLayerService.delete(id);
        return R.ok();
    }

}
