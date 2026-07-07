package com.dataphub.catalog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.catalog.entity.CatalogAsset;
import com.dataphub.common.PageResult;

import java.util.List;

/**
 * 数据资产服务
 *
 * @author DataHub
 */
public interface CatalogAssetService extends IService<CatalogAsset> {

    /**
     * 分页查询资产（可按分类/标签/关键字/类型过滤）
     *
     * @param pageNum    页码
     * @param pageSize   每页条数
     * @param categoryId 分类ID
     * @param tagId      标签ID
     * @param keyword    关键字（资产名称/编码）
     * @param assetType  资产类型
     */
    PageResult<CatalogAsset> list(int pageNum, int pageSize, Long categoryId, Long tagId, String keyword, String assetType);

    /**
     * 获取资产详情（含关联标签列表）
     */
    CatalogAsset getById(Long id);

    /**
     * 新增资产
     */
    void create(CatalogAsset asset);

    /**
     * 修改资产
     */
    void update(CatalogAsset asset);

    /**
     * 删除资产（同时清理标签关联）
     */
    void delete(Long id);

    /**
     * 按分类查询资产列表
     */
    List<CatalogAsset> listByCategory(Long categoryId);

    /**
     * 按标签查询资产列表
     */
    List<CatalogAsset> listByTag(Long tagId);

    /**
     * 上架/下架资产（1上架 0下架）
     */
    void publish(Long id, Integer status);

}
