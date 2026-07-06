package com.dataphub.scheduler.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.scheduler.entity.SchedulerJob;
import com.dataphub.scheduler.entity.SchedulerLog;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 调度任务服务
 *
 * @author DataHub
 */
public interface SchedulerJobService extends IService<SchedulerJob> {

    /**
     * 分页查询调度任务
     *
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param keyword   名称/编码模糊关键字
     * @param jobType   任务类型
     * @param jobGroup  任务组
     * @param status    状态：1 启用，0 禁用
     */
    PageResult<SchedulerJob> list(int pageNum, int pageSize, String keyword, String jobType, String jobGroup, Integer status);

    /**
     * 查询任务详情
     */
    SchedulerJob getById(Long id);

    /**
     * 新增任务
     */
    void create(SchedulerJob job);

    /**
     * 修改任务
     */
    void update(SchedulerJob job);

    /**
     * 删除任务
     */
    void delete(Long id);

    /**
     * 暂停任务（修改 status=0 并清除 nextFireTime）
     */
    void pause(Long id);

    /**
     * 恢复任务（修改 status=1 并重新计算 nextFireTime）
     */
    void resume(Long id);

    /**
     * 手动触发任务执行
     * <p>
     * 调用 SchedulerExecutionEngine 实际执行任务（按 jobType 分发到 ETL/Workflow/Quality 引擎），
     * 并写回 scheduler_log（trigger_type=MANUAL）。
     *
     * @return 生成的调度日志（含执行结果）
     */
    SchedulerLog trigger(Long id);

    /**
     * 按任务组查询
     */
    List<SchedulerJob> listByGroup(String jobGroup);

    /**
     * 按任务类型查询
     */
    List<SchedulerJob> listByType(String jobType);

    /**
     * 预览下次执行时间（基于 Quartz CronExpression 解析）
     */
    LocalDateTime getNextFireTime(Long id);

}
