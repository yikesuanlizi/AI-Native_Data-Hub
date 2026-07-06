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
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.List;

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
    public void retry(Long id) {
        WfInstance existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "工作流实例不存在");
        }
        // 基于原实例对应的工作流定义重新执行（触发类型 RETRY），由引擎创建新实例并调度
        wfExecutionEngine.executeWorkflow(existing.getWfId(), "RETRY");
    }

    @Override
    public List<WfNodeLog> listNodeLogs(Long instanceId) {
        return wfNodeLogService.listByInstance(instanceId);
    }

}
