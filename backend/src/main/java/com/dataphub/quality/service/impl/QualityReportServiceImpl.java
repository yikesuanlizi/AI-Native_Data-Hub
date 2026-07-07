package com.dataphub.quality.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.quality.entity.QualityReport;
import com.dataphub.quality.entity.QualityTask;
import com.dataphub.quality.entity.QualityTaskLog;
import com.dataphub.quality.mapper.QualityReportMapper;
import com.dataphub.quality.mapper.QualityTaskLogMapper;
import com.dataphub.quality.mapper.QualityTaskMapper;
import com.dataphub.quality.service.QualityReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 质量报告服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityReportServiceImpl extends ServiceImpl<QualityReportMapper, QualityReport> implements QualityReportService {

    private final QualityTaskMapper qualityTaskMapper;
    private final QualityTaskLogMapper qualityTaskLogMapper;

    @Override
    public PageResult<QualityReport> list(int pageNum, int pageSize, Long taskId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<QualityReport> wrapper = new LambdaQueryWrapper<>();
        if (taskId != null) {
            wrapper.eq(QualityReport::getTaskId, taskId);
        }
        if (startDate != null) {
            wrapper.ge(QualityReport::getReportDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(QualityReport::getReportDate, endDate);
        }
        wrapper.orderByDesc(QualityReport::getReportDate);

        Page<QualityReport> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public QualityReport getById(Long id) {
        QualityReport report = baseMapper.selectById(id);
        if (report == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "质量报告不存在");
        }
        return report;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public QualityReport generateReport(Long taskId) {
        QualityTask task = qualityTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "质量检查任务不存在");
        }
        // 查询任务关联的所有执行日志
        LambdaQueryWrapper<QualityTaskLog> logWrapper = new LambdaQueryWrapper<QualityTaskLog>()
                .eq(QualityTaskLog::getTaskId, taskId);
        List<QualityTaskLog> logs = qualityTaskLogMapper.selectList(logWrapper);

        int totalRules = logs.size();
        int passedRules = 0;
        int warningRules = 0;
        int failedRules = 0;
        for (QualityTaskLog log : logs) {
            String status = log.getCheckStatus();
            if ("SUCCESS".equals(status)) {
                passedRules++;
            } else if ("WARNING".equals(status)) {
                warningRules++;
            } else if ("FAILED".equals(status)) {
                failedRules++;
            }
        }
        // 综合得分 = passed_rules / total_rules * 100（简单算法）
        BigDecimal overallScore = BigDecimal.ZERO;
        if (totalRules > 0) {
            overallScore = BigDecimal.valueOf(passedRules)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(totalRules), 2, RoundingMode.HALF_UP);
        }

        // 构建详细报告 JSON
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("taskId", taskId);
        detail.put("taskName", task.getTaskName());
        detail.put("totalRules", totalRules);
        detail.put("passedRules", passedRules);
        detail.put("warningRules", warningRules);
        detail.put("failedRules", failedRules);
        detail.put("overallScore", overallScore);
        String reportJson = JSONUtil.toJsonStr(detail);

        QualityReport report = new QualityReport();
        report.setReportName(task.getTaskName() + "-" + LocalDate.now());
        report.setTaskId(taskId);
        report.setReportDate(LocalDate.now());
        report.setTotalRules(totalRules);
        report.setPassedRules(passedRules);
        report.setWarningRules(warningRules);
        report.setFailedRules(failedRules);
        report.setOverallScore(overallScore);
        report.setReportJson(reportJson);
        baseMapper.insert(report);
        log.info("质量报告生成完成，taskId={}, reportId={}, score={}", taskId, report.getId(), overallScore);
        return report;
    }

    @Override
    public List<QualityReport> listByTask(Long taskId) {
        LambdaQueryWrapper<QualityReport> wrapper = new LambdaQueryWrapper<QualityReport>()
                .eq(QualityReport::getTaskId, taskId)
                .orderByDesc(QualityReport::getReportDate);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<QualityReport> listByDateRange(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<QualityReport> wrapper = new LambdaQueryWrapper<QualityReport>()
                .ge(startDate != null, QualityReport::getReportDate, startDate)
                .le(endDate != null, QualityReport::getReportDate, endDate)
                .orderByDesc(QualityReport::getReportDate);
        return baseMapper.selectList(wrapper);
    }

}
