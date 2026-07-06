package com.dataphub.quality.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.quality.engine.QualityExecutionEngine;
import com.dataphub.quality.entity.QualityTask;
import com.dataphub.quality.entity.QualityTaskLog;
import com.dataphub.quality.mapper.QualityTaskLogMapper;
import com.dataphub.quality.mapper.QualityTaskMapper;
import com.dataphub.quality.service.QualityTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 质量检查任务服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
public class QualityTaskServiceImpl extends ServiceImpl<QualityTaskMapper, QualityTask> implements QualityTaskService {

    private final QualityTaskLogMapper qualityTaskLogMapper;
    private final QualityExecutionEngine executionEngine;

    /**
     * QualityExecutionEngine 反向注入 QualityTaskService，用 @Lazy 打破循环依赖。
     */
    public QualityTaskServiceImpl(QualityTaskLogMapper qualityTaskLogMapper,
                                  @Lazy QualityExecutionEngine executionEngine) {
        this.qualityTaskLogMapper = qualityTaskLogMapper;
        this.executionEngine = executionEngine;
    }

    @Override
    public PageResult<QualityTask> list(int pageNum, int pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<QualityTask> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(QualityTask::getTaskName, keyword)
                    .or().like(QualityTask::getTaskCode, keyword));
        }
        if (status != null) {
            wrapper.eq(QualityTask::getStatus, status);
        }
        wrapper.orderByDesc(QualityTask::getCreateTime);

        Page<QualityTask> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public QualityTask getById(Long id) {
        QualityTask task = baseMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "质量检查任务不存在");
        }
        return task;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(QualityTask task) {
        if (task.getStatus() == null) {
            task.setStatus(1);
        }
        baseMapper.insert(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(QualityTask task) {
        QualityTask existing = baseMapper.selectById(task.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "质量检查任务不存在");
        }
        baseMapper.updateById(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        QualityTask existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "质量检查任务不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public void execute(Long id) {
        executionEngine.executeTask(id);
    }

    @Override
    public List<QualityTaskLog> listLogs(Long taskId) {
        LambdaQueryWrapper<QualityTaskLog> wrapper = new LambdaQueryWrapper<QualityTaskLog>()
                .eq(QualityTaskLog::getTaskId, taskId)
                .orderByDesc(QualityTaskLog::getCreateTime);
        return qualityTaskLogMapper.selectList(wrapper);
    }

}
