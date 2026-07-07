package com.dataphub.quality.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.PageResult;
import com.dataphub.quality.entity.QualityRule;
import com.dataphub.quality.entity.QualityTaskLog;
import com.dataphub.quality.mapper.QualityTaskLogMapper;
import com.dataphub.quality.service.QualityTaskLogService;
import com.dataphub.quality.vo.QualityTaskLogVO;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.TimeUnit;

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
    public PageResult<QualityTaskLogVO> page(int pageNum, int pageSize, String ruleName, Integer result) {
        MPJLambdaWrapper<QualityTaskLog> wrapper = new MPJLambdaWrapper<QualityTaskLog>()
                .selectAll(QualityTaskLog.class)
                .selectAs(QualityRule::getTableName, QualityTaskLogVO::getTableName)
                .selectAs(QualityRule::getColumnName, QualityTaskLogVO::getColumnName)
                .selectAs(QualityRule::getThreshold, QualityTaskLogVO::getThreshold)
                .leftJoin(QualityRule.class, QualityRule::getId, QualityTaskLog::getRuleId);

        if (StringUtils.hasText(ruleName)) {
            wrapper.like(QualityTaskLog::getRuleName, ruleName);
        }
        if (result != null) {
            if (result == 1) {
                wrapper.eq(QualityTaskLog::getCheckStatus, "SUCCESS");
            } else if (result == 0) {
                wrapper.eq(QualityTaskLog::getCheckStatus, "FAILED");
            } else if (result == 2) {
                wrapper.eq(QualityTaskLog::getCheckStatus, "WARNING");
            }
        }
        wrapper.orderByDesc(QualityTaskLog::getStartTime);

        Page<QualityTaskLogVO> page = baseMapper.selectJoinPage(new Page<>(pageNum, pageSize), QualityTaskLogVO.class, wrapper);
        List<QualityTaskLogVO> records = page.getRecords();
        for (QualityTaskLogVO vo : records) {
            String status = vo.getCheckStatus();
            if ("SUCCESS".equals(status)) {
                vo.setResult(1);
            } else if ("FAILED".equals(status)) {
                vo.setResult(0);
            } else if ("WARNING".equals(status)) {
                vo.setResult(2);
            }
            if (vo.getPassRate() != null) {
                vo.setScore(vo.getPassRate());
            }
            if (vo.getErrorCount() != null) {
                vo.setActualValue(new BigDecimal(vo.getErrorCount()));
            }
            if (vo.getCostMs() != null) {
                long seconds = TimeUnit.MILLISECONDS.toSeconds(vo.getCostMs());
                long ms = vo.getCostMs() % 1000;
                if (seconds > 0) {
                    vo.setDuration(seconds + "." + (ms / 100) + "s");
                } else {
                    vo.setDuration(vo.getCostMs() + "ms");
                }
            }
        }
        return PageResult.of(records, page.getTotal(), pageNum, pageSize);
    }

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
