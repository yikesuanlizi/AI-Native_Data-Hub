package com.dataphub.quality.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.quality.entity.QualityRule;

import java.util.List;

/**
 * 质量规则服务
 *
 * @author DataHub
 */
public interface QualityRuleService extends IService<QualityRule> {

    /**
     * 分页查询质量规则
     *
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param keyword   关键字（规则名称/编码）
     * @param ruleType  规则类型（可选）
     * @param severity  严重级别（可选）
     */
    PageResult<QualityRule> list(int pageNum, int pageSize, String keyword, String ruleType, String severity);

    /**
     * 查询规则详情
     */
    QualityRule getById(Long id);

    /**
     * 新增规则
     */
    void create(QualityRule rule);

    /**
     * 修改规则
     */
    void update(QualityRule rule);

    /**
     * 删除规则
     */
    void delete(Long id);

    /**
     * 按规则类型查询
     */
    List<QualityRule> listByType(String ruleType);

    /**
     * 按表名查询规则
     */
    List<QualityRule> listByTable(String tableName);

}
