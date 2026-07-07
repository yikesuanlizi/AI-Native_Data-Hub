package com.dataphub.scheduler.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.scheduler.entity.SchedulerLog;

import java.util.List;

/**
 * 调度日志服务
 *
 * @author DataHub
 */
public interface SchedulerLogService extends IService<SchedulerLog> {

    /**
     * 分页查询调度日志
     *
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param jobId     任务 ID
     * @param jobName   任务名称（模糊查询）
     * @param status    执行状态
     * @param triggerType 触发类型
     * @param startDate 开始时间
     * @param endDate   结束时间
     */
    PageResult<SchedulerLog> list(int pageNum, int pageSize, Long jobId, String jobName, String status, String triggerType, String startDate, String endDate);

    /**
     * 查询日志详情
     */
    SchedulerLog getById(Long id);

    /**
     * 按任务 ID 查询日志
     */
    List<SchedulerLog> listByJob(Long jobId);

    /**
     * 保存日志
     */
    SchedulerLog saveLog(SchedulerLog log);

    /**
     * 保存错误日志
     */
    SchedulerLog saveErrorLog(Long jobId, String jobName, String errorMessage);

    /**
     * 清理 N 天前的历史日志
     *
     * @param days 保留天数
     * @return 删除条数
     */
    int clean(int days);

}
