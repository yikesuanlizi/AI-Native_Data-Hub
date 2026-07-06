package com.dataphub.catalog.controller;

import com.dataphub.catalog.entity.CatalogTag;
import com.dataphub.catalog.service.CatalogTagService;
import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 标签字典控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/catalog/tag")
@RequiredArgsConstructor
public class CatalogTagController {

    private final CatalogTagService catalogTagService;

    @GetMapping("/page")
    public R<PageResult<CatalogTag>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return R.ok(catalogTagService.list(pageNum, pageSize, keyword));
    }

    @GetMapping("/{id}")
    public R<CatalogTag> detail(@PathVariable Long id) {
        return R.ok(catalogTagService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody CatalogTag tag) {
        catalogTagService.create(tag);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody CatalogTag tag) {
        catalogTagService.update(tag);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        catalogTagService.delete(id);
        return R.ok();
    }

}
