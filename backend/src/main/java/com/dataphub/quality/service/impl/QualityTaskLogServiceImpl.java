package com.dataphub.quality.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.quality.entity.QualityTaskLog;
import com.dataphub.quality.mapper.QualityTaskLogMapper;
import com.dataphub.quality.service.QualityTaskLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 质量任务执行日志服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityTaskLogServiceImpl extends ServiceImpl<QualityTaskLogMapper, QualityTaskLog> implements QualityTaskLogService {

    @Override
    public List<QualityTaskLog> listByTask(Long taskId) {
        LambdaQueryWrapper<QualityTaskLog> wrapper = new LambdaQueryWrapper<QualityTaskLog>()
                .eq(QualityTaskLog::getTaskId, taskId)
                .orderByDesc(QualityTaskLog::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<QualityTaskLog> listByRule(Long ruleId) {
        LambdaQueryWrapper<QualityTaskLog> wrapper = new LambdaQueryWrapper<QualityTaskLog>()
                .eq(QualityTaskLog::getRuleId, ruleId)
                .orderByDesc(QualityTaskLog::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveLog(QualityTaskLog log) {
        baseMapper.insert(log);
    }

}
