package com.dataphub.catalog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.catalog.entity.CatalogTag;
import com.dataphub.common.PageResult;

/**
 * 标签字典服务
 *
 * @author DataHub
 */
public interface CatalogTagService extends IService<CatalogTag> {

    /**
     * 分页查询标签
     *
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @param keyword  关键字（标签名称/编码）
     */
    PageResult<CatalogTag> list(int pageNum, int pageSize, String keyword);

    /**
     * 获取标签详情
     */
    CatalogTag getById(Long id);

    /**
     * 新增标签
     */
    void create(CatalogTag tag);

    /**
     * 修改标签
     */
    void update(CatalogTag tag);

    /**
     * 删除标签（同时清理资产关联）
     */
    void delete(Long id);

}
