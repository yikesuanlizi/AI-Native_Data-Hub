package com.dataphub.catalog.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.catalog.entity.CatalogCategory;
import com.dataphub.common.PageResult;

import java.util.List;

/**
 * 资产分类服务
 *
 * @author DataHub
 */
public interface CatalogCategoryService extends IService<CatalogCategory> {

    /**
     * 分页查询分类
     *
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @param keyword  关键字（分类名称/编码）
     */
    PageResult<CatalogCategory> list(int pageNum, int pageSize, String keyword);

    /**
     * 按父级ID查询子分类列表
     */
    List<CatalogCategory> listChildren(Long parentId);

    /**
     * 构建分类树（parent_id=0 为根节点，内存递归构建）
     */
    List<CatalogCategory> listTree();

    /**
     * 获取分类详情
     */
    CatalogCategory getById(Long id);

    /**
     * 新增分类
     */
    void create(CatalogCategory category);

    /**
     * 修改分类
     */
    void update(CatalogCategory category);

    /**
     * 删除分类
     */
    void delete(Long id);

}
