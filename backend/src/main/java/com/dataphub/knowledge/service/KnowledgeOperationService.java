package com.dataphub.knowledge.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.knowledge.entity.KnowledgeOperation;

import java.util.List;

/**
 * 运维知识服务
 *
 * @author DataHub
 */
public interface KnowledgeOperationService extends IService<KnowledgeOperation> {

    /**
     * 分页查询
     *
     * @param pageNum   页码
     * @param pageSize  每页条数
     * @param keyword   关键字（标题/内容）
     * @param issueType 问题类型
     */
    PageResult<KnowledgeOperation> list(int pageNum, int pageSize, String keyword, String issueType);

    /**
     * 获取详情
     */
    KnowledgeOperation getById(Long id);

    /**
     * 新增
     */
    void create(KnowledgeOperation entity);

    /**
     * 修改
     */
    void update(KnowledgeOperation entity);

    /**
     * 删除
     */
    void delete(Long id);

    /**
     * 按问题类型查询
     */
    List<KnowledgeOperation> listByIssueType(String issueType);

    /**
     * 浏览次数 +1
     */
    void incrementViewCount(Long id);

}
