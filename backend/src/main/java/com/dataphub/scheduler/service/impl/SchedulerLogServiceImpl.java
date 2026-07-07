package com.dataphub.scheduler.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.scheduler.entity.SchedulerLog;
import com.dataphub.scheduler.mapper.SchedulerLogMapper;
import com.dataphub.scheduler.service.SchedulerLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 调度日志服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerLogServiceImpl extends ServiceImpl<SchedulerLogMapper, SchedulerLog> implements SchedulerLogService {

    @Override
    public PageResult<SchedulerLog> list(int pageNum, int pageSize, Long jobId, String jobName, String status, String triggerType, String startDate, String endDate) {
        LambdaQueryWrapper<SchedulerLog> wrapper = new LambdaQueryWrapper<>();
        if (jobId != null) {
            wrapper.eq(SchedulerLog::getJobId, jobId);
        }
        if (StringUtils.hasText(jobName)) {
            wrapper.like(SchedulerLog::getJobName, jobName);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(SchedulerLog::getStatus, status);
        }
        if (StringUtils.hasText(triggerType)) {
            wrapper.eq(SchedulerLog::getTriggerType, triggerType);
        }
        if (StringUtils.hasText(startDate)) {
            wrapper.ge(SchedulerLog::getStartTime, LocalDateTime.parse(startDate + "T00:00:00"));
        }
        if (StringUtils.hasText(endDate)) {
            wrapper.le(SchedulerLog::getStartTime, LocalDateTime.parse(endDate + "T23:59:59"));
        }
        wrapper.orderByDesc(SchedulerLog::getCreateTime);

        Page<SchedulerLog> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public SchedulerLog getById(Long id) {
        SchedulerLog log = baseMapper.selectById(id);
        if (log == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "调度日志不存在");
        }
        return log;
    }

    @Override
    public List<SchedulerLog> listByJob(Long jobId) {
        LambdaQueryWrapper<SchedulerLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SchedulerLog::getJobId, jobId);
        wrapper.orderByDesc(SchedulerLog::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public SchedulerLog saveLog(SchedulerLog log) {
        if (log.getRetryCount() == null) {
            log.setRetryCount(0);
        }
        baseMapper.insert(log);
        return log;
    }

    @Override
    public SchedulerLog saveErrorLog(Long jobId, String jobName, String errorMessage) {
        SchedulerLog log = new SchedulerLog();
        log.setJobId(jobId);
        log.setJobName(jobName);
        // 错误日志默认标记为调度触发
        log.setTriggerType("SCHEDULE");
        log.setStatus("FAILED");
        log.setErrorMessage(errorMessage);
        log.setRetryCount(0);
        LocalDateTime now = LocalDateTime.now();
        log.setStartTime(now);
        log.setEndTime(now);
        baseMapper.insert(log);
        return log;
    }

    @Override
    public int clean(int days) {
        if (days < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "保留天数不能为负数");
        }
        LocalDateTime threshold = LocalDateTime.now().minusDays(days);
        LambdaQueryWrapper<SchedulerLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.lt(SchedulerLog::getCreateTime, threshold);
        return baseMapper.delete(wrapper);
    }

}
