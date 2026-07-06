package com.dataphub.knowledge.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.knowledge.entity.KnowledgeSchema;

import java.util.List;

/**
 * Schema知识服务
 *
 * @author DataHub
 */
public interface KnowledgeSchemaService extends IService<KnowledgeSchema> {

    /**
     * 分页查询
     *
     * @param pageNum      页码
     * @param pageSize     每页条数
     * @param keyword      关键字（表名/表注释）
     * @param datasourceId 数据源ID
     */
    PageResult<KnowledgeSchema> list(int pageNum, int pageSize, String keyword, Long datasourceId);

    /**
     * 获取详情
     */
    KnowledgeSchema getById(Long id);

    /**
     * 新增
     */
    void create(KnowledgeSchema entity);

    /**
     * 修改
     */
    void update(KnowledgeSchema entity);

    /**
     * 删除
     */
    void delete(Long id);

    /**
     * 按数据源查询
     */
    List<KnowledgeSchema> listByDatasource(Long datasourceId);

    /**
     * 按表名查询
     */
    List<KnowledgeSchema> listByTable(String tableName);

}
