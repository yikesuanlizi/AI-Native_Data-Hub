package com.dataphub.catalog.controller;

import com.dataphub.catalog.entity.CatalogAsset;
import com.dataphub.catalog.service.CatalogAssetService;
import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 数据资产控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/catalog/asset")
@RequiredArgsConstructor
public class CatalogAssetController {

    private final CatalogAssetService catalogAssetService;

    @GetMapping("/page")
    public R<PageResult<CatalogAsset>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long tagId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String assetType) {
        return R.ok(catalogAssetService.list(pageNum, pageSize, categoryId, tagId, keyword, assetType));
    }

    @GetMapping("/{id}")
    public R<CatalogAsset> detail(@PathVariable Long id) {
        return R.ok(catalogAssetService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody CatalogAsset asset) {
        catalogAssetService.create(asset);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody CatalogAsset asset) {
        catalogAssetService.update(asset);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        catalogAssetService.delete(id);
        return R.ok();
    }

    @GetMapping("/category/{categoryId}")
    public R<List<CatalogAsset>> listByCategory(@PathVariable Long categoryId) {
        return R.ok(catalogAssetService.listByCategory(categoryId));
    }

    @GetMapping("/tag/{tagId}")
    public R<List<CatalogAsset>> listByTag(@PathVariable Long tagId) {
        return R.ok(catalogAssetService.listByTag(tagId));
    }

    @PutMapping("/publish/{id}")
    public R<Void> publish(@PathVariable Long id, @RequestParam Integer status) {
        catalogAssetService.publish(id, status);
        return R.ok();
    }

}
