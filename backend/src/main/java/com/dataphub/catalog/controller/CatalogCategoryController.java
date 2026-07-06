package com.dataphub.catalog.controller;

import com.dataphub.catalog.entity.CatalogCategory;
import com.dataphub.catalog.service.CatalogCategoryService;
import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资产分类控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/catalog/category")
@RequiredArgsConstructor
public class CatalogCategoryController {

    private final CatalogCategoryService catalogCategoryService;

    @GetMapping("/page")
    public R<PageResult<CatalogCategory>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return R.ok(catalogCategoryService.list(pageNum, pageSize, keyword));
    }

    @GetMapping("/tree")
    public R<List<CatalogCategory>> tree() {
        return R.ok(catalogCategoryService.listTree());
    }

    @GetMapping("/children/{parentId}")
    public R<List<CatalogCategory>> children(@PathVariable Long parentId) {
        return R.ok(catalogCategoryService.listChildren(parentId));
    }

    @GetMapping("/{id}")
    public R<CatalogCategory> detail(@PathVariable Long id) {
        return R.ok(catalogCategoryService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody CatalogCategory category) {
        catalogCategoryService.create(category);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody CatalogCategory category) {
        catalogCategoryService.update(category);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        catalogCategoryService.delete(id);
        return R.ok();
    }

}
