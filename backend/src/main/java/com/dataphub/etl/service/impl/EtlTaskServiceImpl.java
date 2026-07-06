package com.dataphub.etl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.etl.engine.EtlExecutionEngine;
import com.dataphub.etl.entity.EtlTask;
import com.dataphub.etl.mapper.EtlTaskMapper;
import com.dataphub.etl.service.EtlTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * ETL 任务实例服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EtlTaskServiceImpl extends ServiceImpl<EtlTaskMapper, EtlTask> implements EtlTaskService {

    private final EtlExecutionEngine executionEngine;

    @Override
    public PageResult<EtlTask> list(int pageNum, int pageSize, Long pipelineId, String status, String triggerType) {
        LambdaQueryWrapper<EtlTask> wrapper = new LambdaQueryWrapper<>();
        if (pipelineId != null) {
            wrapper.eq(EtlTask::getPipelineId, pipelineId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(EtlTask::getStatus, status);
        }
        if (StringUtils.hasText(triggerType)) {
            wrapper.eq(EtlTask::getTriggerType, triggerType);
        }
        wrapper.orderByDesc(EtlTask::getCreateTime);

        Page<EtlTask> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public EtlTask getById(Long id) {
        EtlTask task = baseMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 任务不存在");
        }
        return task;
    }

    @Override
    public void cancel(Long id) {
        EtlTask existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 任务不存在");
        }
        EtlTask update = new EtlTask();
        update.setId(id);
        update.setStatus("CANCELED");
        baseMapper.updateById(update);
    }

    @Override
    public void retry(Long id) {
        EtlTask existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 任务不存在");
        }
        // 将原任务标记为 CANCELED，再由引擎基于流水线新建任务重新执行
        EtlTask update = new EtlTask();
        update.setId(id);
        update.setStatus("CANCELED");
        update.setErrorMessage(null);
        baseMapper.updateById(update);
        // 触发重新执行（同步），triggerType=RETRY
        executionEngine.executePipeline(existing.getPipelineId(), "RETRY");
    }

}
