package com.dataphub.log.service.impl;

import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.log.entity.LogRecord;
import com.dataphub.log.mapper.LogRecordMapper;
import com.dataphub.log.service.LogRecordService;
import com.dataphub.log.service.LogSearchService;
import com.dataphub.log.vo.LogStatisticsVO;
import com.dataphub.log.vo.LogRecordExcel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.OutputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 日志记录服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogRecordServiceImpl extends ServiceImpl<LogRecordMapper, LogRecord> implements LogRecordService {

    /**
     * Phase 7.5 日志检索服务（可选，未启用 ES 时不影响主流程）
     */
    @Autowired(required = false)
    private LogSearchService logSearchService;

    @Override
    public PageResult<LogRecord> list(int pageNum, int pageSize, String logType, String moduleName, String username) {
        LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(logType)) {
            wrapper.eq(LogRecord::getLogType, logType);
        }
        if (StringUtils.hasText(moduleName)) {
            wrapper.eq(LogRecord::getModuleName, moduleName);
        }
        if (StringUtils.hasText(username)) {
            wrapper.like(LogRecord::getUsername, username);
        }
        wrapper.orderByDesc(LogRecord::getLogTime);

        Page<LogRecord> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public LogRecord getById(Long id) {
        LogRecord logRecord = baseMapper.selectById(id);
        if (logRecord == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "日志记录不存在");
        }
        return logRecord;
    }

    @Async("logExecutor")
    @Override
    public void saveLog(LogRecord logRecord) {
        // Phase 7.4 改造：审计日志异步写入，避免阻塞写请求响应。
        // logRecord 已在调用方（AuditLogInterceptor.saveAuditLog）中
        // 完成 userId/tenantId/username 等从 ThreadLocal/Sa-Token 读取的字段填充，
        // 此处仅做 PG 落库 + ES 索引，不再访问 ThreadLocal。
        // 租户上下文通过 TenantContextTaskDecorator 自动传递到 logExecutor 线程。
        if (logRecord.getLogTime() == null) {
            logRecord.setLogTime(LocalDateTime.now());
        }
        baseMapper.insert(logRecord);
        // Phase 7.5：索引到 ES（失败不影响主流程）
        if (logSearchService != null) {
            try {
                logSearchService.indexLog(logRecord);
            } catch (Exception e) {
                log.warn("ES 索引日志失败，不影响主流程: {}", e.getMessage());
            }
        }
    }

    @Override
    public List<LogRecord> listByType(String logType) {
        LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<LogRecord>()
                .eq(LogRecord::getLogType, logType)
                .orderByDesc(LogRecord::getLogTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<LogRecord> listByUser(Long userId) {
        LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<LogRecord>()
                .eq(LogRecord::getUserId, userId)
                .orderByDesc(LogRecord::getLogTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<LogRecord> listByModule(String moduleName) {
        LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<LogRecord>()
                .eq(LogRecord::getModuleName, moduleName)
                .orderByDesc(LogRecord::getLogTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public LogStatisticsVO statistics(int days) {
        // 查询最近 N 天的日志记录，在内存中聚合统计（不在 Mapper 写聚合 SQL）
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<LogRecord>()
                .ge(LogRecord::getLogTime, startTime);
        List<LogRecord> records = baseMapper.selectList(wrapper);

        LogStatisticsVO vo = new LogStatisticsVO();
        vo.setTotalRecords((long) records.size());

        // 今日记录数
        LocalDate today = LocalDate.now();
        long todayCount = records.stream()
                .filter(r -> r.getLogTime() != null && r.getLogTime().toLocalDate().equals(today))
                .count();
        vo.setTodayRecords(todayCount);

        // 错误日志数
        long errorCount = records.stream()
                .filter(r -> "ERROR".equals(r.getLogType()))
                .count();
        vo.setErrorCount(errorCount);

        // 类型分布
        Map<String, Long> typeDistribution = records.stream()
                .filter(r -> r.getLogType() != null)
                .collect(Collectors.groupingBy(LogRecord::getLogType, Collectors.counting()));
        vo.setTypeDistribution(typeDistribution);

        // 模块分布
        Map<String, Long> moduleDistribution = records.stream()
                .filter(r -> r.getModuleName() != null)
                .collect(Collectors.groupingBy(LogRecord::getModuleName, Collectors.counting()));
        vo.setModuleDistribution(moduleDistribution);

        // 平均耗时
        double avgCostMs = records.stream()
                .filter(r -> r.getCostMs() != null)
                .mapToLong(LogRecord::getCostMs)
                .average()
                .orElse(0.0);
        vo.setAvgCostMs(avgCostMs);

        return vo;
    }

    @Override
    public int clean(int days) {
        // 清理 N 天前的历史日志（逻辑删除）
        LocalDateTime threshold = LocalDateTime.now().minusDays(days);
        LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<LogRecord>()
                .lt(LogRecord::getLogTime, threshold);
        int count = baseMapper.delete(wrapper);
        log.info("清理历史日志完成，天数阈值：{} 天前，清理记录数：{}", days, count);
        return count;
    }

    @Override
    public void export(OutputStream outputStream, String logType, String moduleName, String username, int maxRows) {
        LambdaQueryWrapper<LogRecord> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(logType)) {
            wrapper.eq(LogRecord::getLogType, logType);
        }
        if (StringUtils.hasText(moduleName)) {
            wrapper.eq(LogRecord::getModuleName, moduleName);
        }
        if (StringUtils.hasText(username)) {
            wrapper.like(LogRecord::getUsername, username);
        }
        wrapper.orderByDesc(LogRecord::getLogTime);
        int limit = Math.max(1, Math.min(maxRows, 100000));
        wrapper.last(" LIMIT " + limit);
        List<LogRecord> records = baseMapper.selectList(wrapper);

        List<LogRecordExcel> excelData = records.stream().map(this::toExcelVo).collect(Collectors.toList());

        EasyExcel.write(outputStream, LogRecordExcel.class)
                .sheet("日志记录")
                .doWrite(excelData);
        log.info("日志导出完成，导出记录数：{}", excelData.size());
    }

    private LogRecordExcel toExcelVo(LogRecord r) {
        LogRecordExcel e = new LogRecordExcel();
        e.setId(r.getId());
        e.setLogType(r.getLogType());
        e.setModuleName(r.getModuleName());
        e.setActionName(r.getActionName());
        e.setUsername(r.getUsername());
        e.setRequestMethod(r.getRequestMethod());
        e.setRequestUrl(r.getRequestUrl());
        e.setResponseStatus(r.getResponseStatus());
        e.setCostMs(r.getCostMs());
        e.setIp(r.getIp());
        e.setErrorMessage(r.getErrorMessage());
        e.setLogTime(r.getLogTime());
        return e;
    }

}
