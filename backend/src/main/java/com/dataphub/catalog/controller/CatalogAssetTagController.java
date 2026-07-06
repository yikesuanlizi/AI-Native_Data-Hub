package com.dataphub.catalog.controller;

import com.dataphub.catalog.entity.CatalogAssetTag;
import com.dataphub.catalog.service.CatalogAssetTagService;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 资产标签关联控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/catalog/asset-tag")
@RequiredArgsConstructor
public class CatalogAssetTagController {

    private final CatalogAssetTagService catalogAssetTagService;

    /**
     * 批量绑定请求体
     */
    public record BindRequest(Long assetId, List<Long> tagIds) {
    }

    @GetMapping("/asset/{assetId}")
    public R<List<CatalogAssetTag>> listByAsset(@PathVariable Long assetId) {
        return R.ok(catalogAssetTagService.listByAsset(assetId));
    }

    @GetMapping("/tag/{tagId}")
    public R<List<CatalogAssetTag>> listByTag(@PathVariable Long tagId) {
        return R.ok(catalogAssetTagService.listByTag(tagId));
    }

    @PostMapping("/bind")
    public R<Void> bind(@RequestBody BindRequest request) {
        catalogAssetTagService.bindTags(request.assetId(), request.tagIds());
        return R.ok();
    }

}
