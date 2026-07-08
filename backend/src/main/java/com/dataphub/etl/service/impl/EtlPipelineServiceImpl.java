package com.dataphub.etl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.etl.engine.EtlExecutionEngine;
import com.dataphub.etl.entity.EtlPipeline;
import com.dataphub.etl.entity.EtlTask;
import com.dataphub.etl.mapper.EtlPipelineMapper;
import com.dataphub.etl.service.EtlPipelineService;
import com.dataphub.etl.service.EtlTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * ETL 流水线服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EtlPipelineServiceImpl extends ServiceImpl<EtlPipelineMapper, EtlPipeline> implements EtlPipelineService {

    private final EtlExecutionEngine executionEngine;
    private final EtlTaskService etlTaskService;

    /**
     * 执行引擎线程池：用于异步触发 ETL 流水线执行（fire-and-forget）
     * 线程池已挂载 TenantContextTaskDecorator，会自动把租户上下文传递到异步线程
     */
    @Autowired
    @Qualifier("engineExecutor")
    private Executor engineExecutor;

    @Override
    public PageResult<EtlPipeline> list(int pageNum, int pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<EtlPipeline> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(EtlPipeline::getPipelineName, keyword)
                    .or().like(EtlPipeline::getPipelineCode, keyword));
        }
        if (status != null) {
            wrapper.eq(EtlPipeline::getStatus, status);
        }
        wrapper.orderByDesc(EtlPipeline::getCreateTime);

        Page<EtlPipeline> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public EtlPipeline getDetail(Long id) {
        EtlPipeline pipeline = baseMapper.selectById(id);
        if (pipeline == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 流水线不存在");
        }
        return pipeline;
    }

    @Override
    public void create(EtlPipeline pipeline) {
        // 默认状态：启用
        if (pipeline.getStatus() == null) {
            pipeline.setStatus(1);
        }
        baseMapper.insert(pipeline);
    }

    @Override
    public void update(EtlPipeline pipeline) {
        EtlPipeline existing = baseMapper.selectById(pipeline.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 流水线不存在");
        }
        baseMapper.updateById(pipeline);
    }

    @Override
    public void delete(Long id) {
        EtlPipeline existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 流水线不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public void start(Long id) {
        EtlPipeline existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 流水线不存在");
        }
        // 并发保护：检查是否已有 RUNNING/PENDING 状态的未完成任务
        LambdaQueryWrapper<EtlTask> runningWrapper = new LambdaQueryWrapper<>();
        runningWrapper.eq(EtlTask::getPipelineId, id)
                .in(EtlTask::getStatus, "RUNNING", "PENDING");
        long runningCount = etlTaskService.count(runningWrapper);
        if (runningCount > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "流水线已有正在执行的任务，请等待完成后再触发");
        }
        // 先启用流水线（同步落库，保证后续异步执行时状态已生效）
        EtlPipeline update = new EtlPipeline();
        update.setId(id);
        update.setStatus(1);
        baseMapper.updateById(update);
        // 异步触发实际执行（fire-and-forget）：提交到 engineExecutor 线程池，避免阻塞 Tomcat 主线程
        // engineExecutor 已挂载 TenantContextTaskDecorator，会自动把租户上下文传递到异步线程
        // 执行状态通过 etl_task 表记录，前端可查询 ETL 执行日志接口获取进度
        CompletableFuture.runAsync(() -> {
            try {
                executionEngine.executePipeline(id, "MANUAL");
            } catch (Exception e) {
                // 引擎内部已对业务异常落库（task 状态置为 FAILED 并写入 error_message），
                // 此处仅兜底记录未预期异常，避免被 CompletableFuture 静默吞掉
                log.error("ETL 流水线异步执行异常: pipelineId={}", id, e);
            }
        }, engineExecutor);
    }

    @Override
    public void stop(Long id) {
        EtlPipeline existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 流水线不存在");
        }
        EtlPipeline update = new EtlPipeline();
        update.setId(id);
        update.setStatus(0);
        baseMapper.updateById(update);
    }

}
