package com.dataphub.quality.engine;

import cn.hutool.json.JSONUtil;
import com.dataphub.common.BusinessException;
import com.dataphub.datasource.service.DatasourceService;
import com.dataphub.quality.entity.QualityRule;
import com.dataphub.quality.entity.QualityTask;
import com.dataphub.quality.entity.QualityTaskLog;
import com.dataphub.quality.service.QualityRuleService;
import com.dataphub.quality.service.QualityTaskLogService;
import com.dataphub.quality.service.QualityTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据质量规则执行引擎
 * <p>
 * 负责实际执行质量检查任务的规则 SQL，统计通过率并写入执行日志。
 * 单条规则失败不影响其他规则，仅记录 FAILED 日志后继续执行下一条。
 * <p>
 * rule_expr 约定：返回违反规则的错误数据行，例如：
 * <pre>
 * -- 规则：邮箱不能为空
 * rule_expr = "SELECT * FROM users WHERE email IS NULL"
 *
 * -- 规则：订单金额必须大于 0
 * rule_expr = "SELECT * FROM orders WHERE amount <= 0"
 *
 * -- 规则：用户名必须唯一
 * rule_expr = "SELECT username, COUNT(*) as cnt FROM users GROUP BY username HAVING COUNT(*) > 1"
 * </pre>
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class QualityExecutionEngine {

    /** 规则 SQL 查询超时时间（秒） */
    private static final int RULE_QUERY_TIMEOUT = 300;
    /** 错误样本最大条数 */
    private static final int ERROR_SAMPLE_LIMIT = 10;

    private final QualityTaskService qualityTaskService;
    private final QualityRuleService qualityRuleService;
    private final QualityTaskLogService qualityTaskLogService;
    private final DatasourceService datasourceService;

    /**
     * 执行质量检查任务主入口（同步：创建汇总日志 + 执行规则 + 更新汇总状态）。
     * <p>
     * 保留给调度器等需要同步拿到结果的场景调用；手动触发请使用
     * {@link #createRunningSummaryLog} + {@link #executeTaskAndUpdateSummary} 配合异步线程池。
     *
     * @param taskId 任务 ID
     * @return 所有规则的任务日志列表
     */
    public List<QualityTaskLog> executeTask(Long taskId) {
        // 同步行为不变：先创建汇总 RUNNING 日志，再同步执行规则并更新汇总状态
        Long summaryLogId = createRunningSummaryLog(taskId);
        return executeTaskAndUpdateSummary(taskId, summaryLogId);
    }

    /**
     * 同步创建一条任务级 RUNNING 汇总日志并落库，同时更新任务最近执行时间。
     * <p>
     * 校验任务存在（不存在抛 {@link BusinessException}，让 HTTP 返回 400）。
     * <p>
     * 供异步触发场景使用：调用方先同步调用本方法拿到 summaryLogId（让 HTTP 立即响应），
     * 再把实际执行 {@link #executeTaskAndUpdateSummary} 提交到异步线程池。
     *
     * @param taskId 任务 ID
     * @return 新创建并已落库的 RUNNING 汇总日志 ID
     */
    public Long createRunningSummaryLog(Long taskId) {
        // 1. 校验任务存在（不存在抛 BusinessException）
        qualityTaskService.getById(taskId);

        // 2. 同步更新最近执行时间（原 executeTask 中的更新逻辑移至此处同步执行）
        QualityTask update = new QualityTask();
        update.setId(taskId);
        update.setLastExecuteTime(LocalDateTime.now());
        qualityTaskService.update(update);

        // 3. 创建任务级汇总日志（ruleId=null 表示汇总记录）
        QualityTaskLog summaryLog = new QualityTaskLog();
        summaryLog.setTaskId(taskId);
        summaryLog.setRuleId(null);
        summaryLog.setRuleName("任务执行汇总");
        summaryLog.setCheckStatus("RUNNING");
        summaryLog.setStartTime(LocalDateTime.now());
        qualityTaskLogService.saveLog(summaryLog);

        return summaryLog.getId();
    }

    /**
     * 执行任务关联的所有规则并根据结果更新汇总日志状态。
     * <p>
     * 供异步触发场景使用：调用方需先通过 {@link #createRunningSummaryLog} 创建并持久化 RUNNING 汇总日志，
     * 再把本方法提交到异步线程池。全部规则执行完后根据结果更新汇总日志：
     * <ul>
     *   <li>所有规则 SUCCESS → SUCCESS</li>
     *   <li>存在 FAILED → FAILED</li>
     *   <li>存在 WARNING（且无 FAILED）→ WARNING</li>
     *   <li>无规则 → SUCCESS（空任务）</li>
     * </ul>
     * 异常被内部捕获并更新汇总日志为 FAILED，不向外抛（因为可能运行在异步线程中）。
     *
     * @param taskId       任务 ID
     * @param summaryLogId 已存在的 RUNNING 汇总日志 ID
     * @return 所有规则的任务日志列表
     */
    public List<QualityTaskLog> executeTaskAndUpdateSummary(Long taskId, Long summaryLogId) {
        long startMs = System.currentTimeMillis();
        QualityTaskLog summaryLog = qualityTaskLogService.getById(summaryLogId);
        List<QualityTaskLog> logs = new ArrayList<>();

        try {
            // 1. 查任务（createRunningSummaryLog 已校验存在并更新 lastExecuteTime，此处仅取规则列表）
            QualityTask task = qualityTaskService.getById(taskId);
            String ruleIds = task.getRuleIds();
            if (!StringUtils.hasText(ruleIds)) {
                log.warn("质量检查任务没有关联规则，taskId={}", taskId);
            } else {
                // 2. 解析 rule_ids（逗号分隔），逐个查 QualityRule 并执行
                String[] idArr = ruleIds.split(",");
                for (String rid : idArr) {
                    String trimmed = rid.trim();
                    if (!StringUtils.hasText(trimmed)) {
                        continue;
                    }
                    Long ruleId;
                    try {
                        ruleId = Long.parseLong(trimmed);
                    } catch (NumberFormatException e) {
                        log.warn("质量任务关联规则ID非法，taskId={}, ruleId={}", taskId, trimmed);
                        continue;
                    }

                    // 查规则，不存在时记录 FAILED 日志
                    QualityRule rule;
                    try {
                        rule = qualityRuleService.getById(ruleId);
                    } catch (BusinessException e) {
                        log.warn("质量规则不存在，taskId={}, ruleId={}", taskId, ruleId);
                        QualityTaskLog failedLog = new QualityTaskLog();
                        failedLog.setTaskId(taskId);
                        failedLog.setRuleId(ruleId);
                        failedLog.setCheckStatus("FAILED");
                        failedLog.setErrorMessage("规则不存在");
                        LocalDateTime now = LocalDateTime.now();
                        failedLog.setStartTime(now);
                        failedLog.setEndTime(now);
                        qualityTaskLogService.saveLog(failedLog);
                        logs.add(failedLog);
                        continue;
                    }

                    // 3. 执行单条规则
                    QualityTaskLog taskLog = executeRule(rule, taskId);
                    logs.add(taskLog);
                }
            }

            // 4. 根据结果更新汇总日志
            summaryLog.setCheckStatus(determineSummaryStatus(logs));
            summaryLog.setEndTime(LocalDateTime.now());
            summaryLog.setCostMs(System.currentTimeMillis() - startMs);
            summaryLog.setErrorMessage(buildSummaryMessage(logs));
            qualityTaskLogService.updateById(summaryLog);

            log.info("质量检查任务执行完成，taskId={}, 规则数={}", taskId, logs.size());
            return logs;
        } catch (Exception e) {
            log.error("质量检查任务执行失败，taskId={}", taskId, e);
            summaryLog.setCheckStatus("FAILED");
            summaryLog.setErrorMessage(e.getMessage());
            summaryLog.setEndTime(LocalDateTime.now());
            summaryLog.setCostMs(System.currentTimeMillis() - startMs);
            qualityTaskLogService.updateById(summaryLog);
            return logs;
        }
    }

    /**
     * 根据单规则日志列表判定任务级汇总状态。
     * <ul>
     *   <li>无规则 → SUCCESS（空任务）</li>
     *   <li>存在 FAILED → FAILED（失败优先）</li>
     *   <li>存在 WARNING（且无 FAILED）→ WARNING</li>
     *   <li>全部 SUCCESS → SUCCESS</li>
     * </ul>
     */
    private String determineSummaryStatus(List<QualityTaskLog> logs) {
        if (logs.isEmpty()) {
            return "SUCCESS";
        }
        boolean hasFailed = false;
        boolean hasWarning = false;
        for (QualityTaskLog taskLog : logs) {
            String status = taskLog.getCheckStatus();
            if ("FAILED".equals(status)) {
                hasFailed = true;
            } else if ("WARNING".equals(status)) {
                hasWarning = true;
            }
        }
        if (hasFailed) {
            return "FAILED";
        }
        if (hasWarning) {
            return "WARNING";
        }
        return "SUCCESS";
    }

    /**
     * 构建汇总信息：总规则数 / 成功 / 失败 / 告警 计数。
     */
    private String buildSummaryMessage(List<QualityTaskLog> logs) {
        long success = logs.stream().filter(l -> "SUCCESS".equals(l.getCheckStatus())).count();
        long failed = logs.stream().filter(l -> "FAILED".equals(l.getCheckStatus())).count();
        long warning = logs.stream().filter(l -> "WARNING".equals(l.getCheckStatus())).count();
        return String.format("总规则数:%d, 成功:%d, 失败:%d, 告警:%d", logs.size(), success, failed, warning);
    }

    /**
     * 执行单条质量规则
     * <p>
     * 流程：创建 RUNNING 日志 → 获取数据源连接 → 执行 rule_expr → 统计 → 更新日志
     *
     * @param rule  质量规则
     * @param taskId 任务 ID
     * @return 任务日志（含执行结果）
     */
    public QualityTaskLog executeRule(QualityRule rule, Long taskId) {
        // 1. 创建 RUNNING 日志
        QualityTaskLog taskLog = new QualityTaskLog();
        taskLog.setTaskId(taskId);
        taskLog.setRuleId(rule.getId());
        taskLog.setRuleName(rule.getRuleName());
        taskLog.setCheckStatus("RUNNING");
        LocalDateTime startTime = LocalDateTime.now();
        taskLog.setStartTime(startTime);
        qualityTaskLogService.saveLog(taskLog);

        long startMs = System.currentTimeMillis();
        Long datasourceId = rule.getDatasourceId();
        String ruleExpr = rule.getRuleExpr();

        // 校验数据源和规则表达式
        if (datasourceId == null) {
            finishFailed(taskLog, startMs, "规则未关联数据源");
            return taskLog;
        }
        if (!StringUtils.hasText(ruleExpr)) {
            finishFailed(taskLog, startMs, "规则表达式为空");
            return taskLog;
        }

        // 2. 获取数据源连接并执行规则 SQL
        try (Connection conn = datasourceService.getConnection(datasourceId);
             Statement stmt = conn.createStatement()) {
            stmt.setQueryTimeout(RULE_QUERY_TIMEOUT);

            // 3. 执行 rule_expr，收集错误数据
            List<Map<String, Object>> errorRows = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery(ruleExpr)) {
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= colCount; i++) {
                        row.put(meta.getColumnLabel(i), rs.getObject(i));
                    }
                    errorRows.add(row);
                }
            }

            long errorCount = errorRows.size();

            // 4. 统计总数：有 table_name 则查全表 COUNT(*)，否则用错误数作为总数
            long totalCount;
            String tableName = rule.getTableName();
            if (StringUtils.hasText(tableName)) {
                totalCount = queryTotalCount(stmt, tableName);
            } else {
                totalCount = errorCount;
            }

            // 5. 计算通过率 pass_rate = (total - error) / total * 100
            BigDecimal passRate;
            if (totalCount <= 0L) {
                // 无数据视为全部通过
                passRate = new BigDecimal("100.00");
            } else {
                passRate = BigDecimal.valueOf((double) (totalCount - errorCount) * 100.0 / totalCount)
                        .setScale(2, RoundingMode.HALF_UP);
            }

            // 6. 错误样本：取前 10 条转 JSON
            String errorSample = null;
            if (!errorRows.isEmpty()) {
                List<Map<String, Object>> sample = errorRows.subList(0, Math.min(ERROR_SAMPLE_LIMIT, errorRows.size()));
                errorSample = JSONUtil.toJsonStr(sample);
            }

            // 7. 判定状态
            BigDecimal threshold = rule.getThreshold() == null ? BigDecimal.ZERO : rule.getThreshold();
            String status = determineStatus(passRate, threshold);

            // 8. 更新日志
            taskLog.setCheckStatus(status);
            taskLog.setTotalCount(totalCount);
            taskLog.setErrorCount(errorCount);
            taskLog.setPassRate(passRate);
            taskLog.setCostMs(System.currentTimeMillis() - startMs);
            taskLog.setErrorSample(errorSample);
            taskLog.setEndTime(LocalDateTime.now());
            qualityTaskLogService.updateById(taskLog);

        } catch (SQLException e) {
            log.error("质量规则执行失败，ruleId={}, expr={}", rule.getId(), ruleExpr, e);
            finishFailed(taskLog, startMs, e.getMessage());
        } catch (BusinessException e) {
            log.error("质量规则获取连接失败，ruleId={}", rule.getId(), e);
            finishFailed(taskLog, startMs, e.getMessage());
        }

        return taskLog;
    }

    /**
     * 判定检查状态：
     * <ul>
     *   <li>pass_rate == 0 → FAILED</li>
     *   <li>pass_rate >= threshold → SUCCESS</li>
     *   <li>0 &lt; pass_rate &lt; threshold → WARNING</li>
     * </ul>
     */
    private String determineStatus(BigDecimal passRate, BigDecimal threshold) {
        if (passRate.compareTo(BigDecimal.ZERO) == 0) {
            return "FAILED";
        }
        if (passRate.compareTo(threshold) >= 0) {
            return "SUCCESS";
        }
        return "WARNING";
    }

    /**
     * 查询表总行数（用于有 table_name 的规则）
     */
    private long queryTotalCount(Statement stmt, String tableName) throws SQLException {
        try (ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + tableName)) {
            return rs.next() ? rs.getLong(1) : 0L;
        }
    }

    /**
     * 标记任务日志为失败并补充结束信息
     */
    private void finishFailed(QualityTaskLog taskLog, long startMs, String errorMessage) {
        taskLog.setCheckStatus("FAILED");
        taskLog.setErrorMessage(errorMessage);
        taskLog.setCostMs(System.currentTimeMillis() - startMs);
        taskLog.setEndTime(LocalDateTime.now());
        qualityTaskLogService.updateById(taskLog);
    }

}
