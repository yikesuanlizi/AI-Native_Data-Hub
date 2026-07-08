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
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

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
    /** 执行引擎线程池，用于异步执行质量检查任务，避免阻塞 Tomcat 主线程 */
    private final Executor engineExecutor;

    /**
     * QualityExecutionEngine 反向注入 QualityTaskService，用 @Lazy 打破循环依赖。
     */
    public QualityTaskServiceImpl(QualityTaskLogMapper qualityTaskLogMapper,
                                  @Lazy QualityExecutionEngine executionEngine,
                                  @Qualifier("engineExecutor") Executor engineExecutor) {
        this.qualityTaskLogMapper = qualityTaskLogMapper;
        this.executionEngine = executionEngine;
        this.engineExecutor = engineExecutor;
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
    public Long execute(Long id) {
        QualityTask task = baseMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "质量检查任务不存在");
        }
        // 并发保护：检查是否已有 RUNNING/PENDING 状态的未完成任务
        LambdaQueryWrapper<QualityTaskLog> runningWrapper = new LambdaQueryWrapper<>();
        runningWrapper.eq(QualityTaskLog::getTaskId, id)
                .in(QualityTaskLog::getCheckStatus, "RUNNING", "PENDING");
        Long runningCount = qualityTaskLogMapper.selectCount(runningWrapper);
        if (runningCount != null && runningCount > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "任务已有正在执行的实例，请等待完成后再触发");
        }
        // 先同步创建 RUNNING 汇总日志并落库（同时更新 lastExecuteTime），拿到 summaryLogId 立即返回给前端；
        // 再把实际规则执行提交到 engineExecutor 异步线程池，避免阻塞 Tomcat 主线程。
        // engineExecutor 已挂载 TenantContextTaskDecorator，租户上下文会自动传递到异步线程。
        // 执行进度与结果通过 GET /api/quality/task/{taskId}/logs 接口轮询 QualityTaskLog 获取。
        // 说明：QualityTask.status 为启用/禁用语义（1/0），任务执行状态由
        // QualityTaskLog.checkStatus（RUNNING/SUCCESS/WARNING/FAILED）体现。
        Long summaryLogId = executionEngine.createRunningSummaryLog(id);
        CompletableFuture.runAsync(() -> executionEngine.executeTaskAndUpdateSummary(id, summaryLogId), engineExecutor);
        return summaryLogId;
    }

    @Override
    public List<QualityTaskLog> listLogs(Long taskId) {
        LambdaQueryWrapper<QualityTaskLog> wrapper = new LambdaQueryWrapper<QualityTaskLog>()
                .eq(QualityTaskLog::getTaskId, taskId)
                .orderByDesc(QualityTaskLog::getCreateTime);
        return qualityTaskLogMapper.selectList(wrapper);
    }

}
