package com.dataphub.catalog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.catalog.entity.CatalogAssetTag;

import java.util.List;

/**
 * 资产标签关联服务
 *
 * @author DataHub
 */
public interface CatalogAssetTagService extends IService<CatalogAssetTag> {

    /**
     * 查询某资产的全部标签关联
     */
    List<CatalogAssetTag> listByAsset(Long assetId);

    /**
     * 查询某标签的全部资产关联
     */
    List<CatalogAssetTag> listByTag(Long tagId);

    /**
     * 批量绑定资产标签（先删后插）
     *
     * @param assetId 资产ID
     * @param tagIds  标签ID列表
     */
    void bindTags(Long assetId, List<Long> tagIds);

    /**
     * 移除某资产的全部标签关联
     */
    void unbindAll(Long assetId);

}
