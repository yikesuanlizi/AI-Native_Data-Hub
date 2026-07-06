package com.dataphub.scheduler.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.scheduler.engine.SchedulerExecutionEngine;
import com.dataphub.scheduler.entity.SchedulerJob;
import com.dataphub.scheduler.entity.SchedulerLog;
import com.dataphub.scheduler.mapper.SchedulerJobMapper;
import com.dataphub.scheduler.service.SchedulerJobService;
import com.dataphub.scheduler.service.SchedulerLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 调度任务服务实现
 * <p>
 * Phase 4.5 接入 Quartz CronExpression：
 * <ul>
 *   <li>{@link #getNextFireTime(Long)} 使用 {@link org.quartz.CronExpression} 计算下次执行时间</li>
 *   <li>{@link #trigger(Long)} 实际调用 {@link SchedulerExecutionEngine#executeJob} 执行任务并回写日志</li>
 *   <li>{@link #create(SchedulerJob)} / {@link #update(SchedulerJob)} 创建/修改时校验 Cron 并持久化 nextFireTime</li>
 * </ul>
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerJobServiceImpl extends ServiceImpl<SchedulerJobMapper, SchedulerJob> implements SchedulerJobService {

    private final SchedulerLogService schedulerLogService;
    private final SchedulerExecutionEngine schedulerExecutionEngine;

    @Override
    public PageResult<SchedulerJob> list(int pageNum, int pageSize, String keyword, String jobType, String jobGroup, Integer status) {
        LambdaQueryWrapper<SchedulerJob> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SchedulerJob::getJobName, keyword)
                    .or().like(SchedulerJob::getJobCode, keyword));
        }
        if (StringUtils.hasText(jobType)) {
            wrapper.eq(SchedulerJob::getJobType, jobType);
        }
        if (StringUtils.hasText(jobGroup)) {
            wrapper.eq(SchedulerJob::getJobGroup, jobGroup);
        }
        if (status != null) {
            wrapper.eq(SchedulerJob::getStatus, status);
        }
        wrapper.orderByDesc(SchedulerJob::getCreateTime);

        Page<SchedulerJob> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public SchedulerJob getById(Long id) {
        SchedulerJob job = baseMapper.selectById(id);
        if (job == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "调度任务不存在");
        }
        return job;
    }

    @Override
    public void create(SchedulerJob job) {
        // 默认状态：启用
        if (job.getStatus() == null) {
            job.setStatus(1);
        }
        // 默认不允许并发
        if (job.getConcurrent() == null) {
            job.setConcurrent(0);
        }
        // 默认失火策略
        if (!StringUtils.hasText(job.getMisfirePolicy())) {
            job.setMisfirePolicy("FIRE_NOW");
        }
        // 校验 Cron 表达式并计算下次执行时间
        validateAndFillNextFireTime(job);
        baseMapper.insert(job);
    }

    @Override
    public void update(SchedulerJob job) {
        SchedulerJob existing = baseMapper.selectById(job.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "调度任务不存在");
        }
        // 如果 Cron 表达式有变更，重新计算下次执行时间
        String newCron = job.getCronExpression();
        if (newCron != null && !newCron.equals(existing.getCronExpression())) {
            validateAndFillNextFireTime(job);
        }
        baseMapper.updateById(job);
    }

    @Override
    public void delete(Long id) {
        SchedulerJob existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "调度任务不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public void pause(Long id) {
        SchedulerJob existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "调度任务不存在");
        }
        // 修改 status=0；后台调度器（如有）应监听状态变化取消已注册的定时任务
        SchedulerJob update = new SchedulerJob();
        update.setId(id);
        update.setStatus(0);
        baseMapper.updateById(update);
    }

    @Override
    public void resume(Long id) {
        SchedulerJob existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "调度任务不存在");
        }
        // 修改 status=1 并重新计算下次执行时间
        SchedulerJob update = new SchedulerJob();
        update.setId(id);
        update.setStatus(1);
        LocalDateTime nextFire = schedulerExecutionEngine.calculateNextFireTime(existing.getCronExpression());
        if (nextFire != null) {
            update.setNextFireTime(nextFire);
        }
        baseMapper.updateById(update);
    }

    @Override
    public SchedulerLog trigger(Long id) {
        SchedulerJob job = baseMapper.selectById(id);
        if (job == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "调度任务不存在");
        }
        // 实际执行任务并回写日志（trigger_type=MANUAL）
        return schedulerExecutionEngine.executeJob(job, SchedulerExecutionEngine.TRIGGER_MANUAL);
    }

    @Override
    public java.util.List<SchedulerJob> listByGroup(String jobGroup) {
        LambdaQueryWrapper<SchedulerJob> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SchedulerJob::getJobGroup, jobGroup);
        wrapper.orderByDesc(SchedulerJob::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public java.util.List<SchedulerJob> listByType(String jobType) {
        LambdaQueryWrapper<SchedulerJob> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SchedulerJob::getJobType, jobType);
        wrapper.orderByDesc(SchedulerJob::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public LocalDateTime getNextFireTime(Long id) {
        SchedulerJob job = baseMapper.selectById(id);
        if (job == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "调度任务不存在");
        }
        return schedulerExecutionEngine.calculateNextFireTime(job.getCronExpression());
    }

    /**
     * 校验 Cron 表达式并填充 nextFireTime
     * <p>
     * 如果 Cron 表达式非法，抛出 BusinessException；
     * 如果合法，计算下次执行时间并写入 job.nextFireTime
     */
    private void validateAndFillNextFireTime(SchedulerJob job) {
        String cron = job.getCronExpression();
        if (!StringUtils.hasText(cron)) {
            // 无 Cron 表达式视为手动触发型任务，不计算下次时间
            job.setNextFireTime(null);
            return;
        }
        if (!schedulerExecutionEngine.isValidCron(cron)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "无效的 Cron 表达式: " + cron);
        }
        LocalDateTime nextFire = schedulerExecutionEngine.calculateNextFireTime(cron);
        job.setNextFireTime(nextFire);
    }

}
