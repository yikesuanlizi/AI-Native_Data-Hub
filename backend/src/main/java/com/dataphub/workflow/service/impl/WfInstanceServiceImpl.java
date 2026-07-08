package com.dataphub.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.workflow.engine.WfExecutionEngine;
import com.dataphub.workflow.entity.WfInstance;
import com.dataphub.workflow.entity.WfNodeLog;
import com.dataphub.workflow.mapper.WfInstanceMapper;
import com.dataphub.workflow.service.WfInstanceService;
import com.dataphub.workflow.service.WfNodeLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * 工作流实例服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WfInstanceServiceImpl extends ServiceImpl<WfInstanceMapper, WfInstance> implements WfInstanceService {

    private final WfNodeLogService wfNodeLogService;

    /** 调度引擎，@Lazy 打破与 WfExecutionEngine 的循环依赖 */
    @Autowired
    @Lazy
    private WfExecutionEngine wfExecutionEngine;

    /** 执行引擎线程池：工作流异步执行专用，已挂载 TenantContextTaskDecorator 传递租户上下文 */
    @Autowired
    @Qualifier("engineExecutor")
    private Executor engineExecutor;

    @Override
    public PageResult<WfInstance> list(int pageNum, int pageSize, Long wfId, String status, String triggerType) {
        LambdaQueryWrapper<WfInstance> wrapper = new LambdaQueryWrapper<>();
        if (wfId != null) {
            wrapper.eq(WfInstance::getWfId, wfId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(WfInstance::getStatus, status);
        }
        if (triggerType != null && !triggerType.isEmpty()) {
            wrapper.eq(WfInstance::getTriggerType, triggerType);
        }
        wrapper.orderByDesc(WfInstance::getCreateTime);

        Page<WfInstance> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public WfInstance getById(Long id) {
        WfInstance instance = baseMapper.selectById(id);
        if (instance == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "工作流实例不存在");
        }
        return instance;
    }

    @Override
    public void cancel(Long id) {
        WfInstance existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "工作流实例不存在");
        }
        WfInstance update = new WfInstance();
        update.setId(id);
        update.setStatus("CANCELED");
        baseMapper.updateById(update);
    }

    @Override
    public Long retry(Long id) {
        WfInstance existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "工作流实例不存在");
        }
        // 基于原实例对应的工作流定义重新执行（触发类型 RETRY）
        Long wfId = existing.getWfId();
        // 并发保护：检查同一工作流定义下是否已有 RUNNING/PENDING 状态的未完成实例
        LambdaQueryWrapper<WfInstance> runningWrapper = new LambdaQueryWrapper<>();
        runningWrapper.eq(WfInstance::getWfId, wfId)
                .in(WfInstance::getStatus, "RUNNING", "PENDING");
        Long runningCount = baseMapper.selectCount(runningWrapper);
        if (runningCount != null && runningCount > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "工作流已有正在执行的实例，请等待完成后再重试");
        }
        // 先同步创建 RUNNING 实例并落库，拿到可轮询的新 instanceId 立即返回给前端；
        // 再把实际节点执行提交到 engineExecutor 异步线程池，避免阻塞 Tomcat 主线程。
        // 租户上下文由 TenantContextTaskDecorator 自动传递到异步线程。
        Long instanceId = wfExecutionEngine.createRunningInstance(wfId, "RETRY");
        CompletableFuture.runAsync(() -> wfExecutionEngine.executeExistingInstance(instanceId), engineExecutor);
        return instanceId;
    }

    @Override
    public List<WfNodeLog> listNodeLogs(Long instanceId) {
        return wfNodeLogService.listByInstance(instanceId);
    }

}
