package com.dataphub.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.workflow.entity.WfNodeLog;
import com.dataphub.workflow.mapper.WfNodeLogMapper;
import com.dataphub.workflow.service.WfNodeLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 节点执行日志服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WfNodeLogServiceImpl extends ServiceImpl<WfNodeLogMapper, WfNodeLog> implements WfNodeLogService {

    @Override
    public List<WfNodeLog> listByInstance(Long instanceId) {
        LambdaQueryWrapper<WfNodeLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WfNodeLog::getInstanceId, instanceId);
        wrapper.orderByAsc(WfNodeLog::getStartTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public void saveLog(WfNodeLog nodeLog) {
        baseMapper.insert(nodeLog);
    }

}
