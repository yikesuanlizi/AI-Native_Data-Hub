package com.dataphub.quality.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.quality.entity.QualityTask;
import com.dataphub.quality.entity.QualityTaskLog;

import java.util.List;

/**
 * 质量检查任务服务
 *
 * @author DataHub
 */
public interface QualityTaskService extends IService<QualityTask> {

    /**
     * 分页查询任务
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param keyword  关键字（任务名称/编码）
     * @param status   状态（可选）
     */
    PageResult<QualityTask> list(int pageNum, int pageSize, String keyword, Integer status);

    /**
     * 查询任务详情
     */
    QualityTask getById(Long id);

    /**
     * 新增任务
     */
    void create(QualityTask task);

    /**
     * 修改任务
     */
    void update(QualityTask task);

    /**
     * 删除任务
     */
    void delete(Long id);

    /**
     * 触发任务执行，实际执行关联规则 SQL 并记录执行日志
     */
    void execute(Long id);

    /**
     * 查询任务关联的执行日志
     */
    List<QualityTaskLog> listLogs(Long taskId);

}
