package com.dataphub.knowledge.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.knowledge.entity.KnowledgeBusiness;

import java.util.List;

/**
 * 业务知识服务
 *
 * @author DataHub
 */
public interface KnowledgeBusinessService extends IService<KnowledgeBusiness> {

    /**
     * 分页查询业务知识
     *
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @param keyword  关键字（标题/内容）
     * @param category 业务领域分类
     */
    PageResult<KnowledgeBusiness> list(int pageNum, int pageSize, String keyword, String category);

    /**
     * 获取详情
     */
    KnowledgeBusiness getById(Long id);

    /**
     * 新增
     */
    void create(KnowledgeBusiness entity);

    /**
     * 修改
     */
    void update(KnowledgeBusiness entity);

    /**
     * 删除
     */
    void delete(Long id);

    /**
     * 按分类查询
     */
    List<KnowledgeBusiness> listByCategory(String category);

    /**
     * 全文搜索（标题/内容 like）
     */
    List<KnowledgeBusiness> search(String keyword);

}
