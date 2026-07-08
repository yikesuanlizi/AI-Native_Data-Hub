package com.dataphub.scheduler.engine;

import cn.hutool.json.JSONUtil;
import com.dataphub.common.BusinessException;
import com.dataphub.etl.engine.EtlExecutionEngine;
import com.dataphub.quality.engine.QualityExecutionEngine;
import com.dataphub.scheduler.entity.SchedulerJob;
import com.dataphub.scheduler.entity.SchedulerLog;
import com.dataphub.scheduler.service.SchedulerLogService;
import com.dataphub.workflow.engine.WfExecutionEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 调度执行引擎
 * <p>
 * 职责：
 * <ul>
 *   <li>使用 Quartz {@link CronExpression} 解析 Cron 表达式，计算下次执行时间</li>
 *   <li>根据 jobType 分发到对应执行引擎（ETL / WORKFLOW / QUALITY）实际执行任务</li>
 *   <li>统一写回 {@link SchedulerLog}，记录执行开始/结束/耗时/输出/错误信息</li>
 * </ul>
 * <p>
 * 说明：当前不引入完整 Quartz Scheduler（SchedulerFactoryBean + JDBC JobStore + qrtz_* 表），
 * 仅复用 CronExpression 做表达式解析。后台定时触发由调用方（如 Spring TaskScheduler 或手动触发）负责。
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SchedulerExecutionEngine {

    /** 任务类型常量 */
    public static final String JOB_TYPE_ETL = "ETL";
    public static final String JOB_TYPE_WORKFLOW = "WORKFLOW";
    public static final String JOB_TYPE_QUALITY = "QUALITY";
    public static final String JOB_TYPE_SQL = "SQL";
    public static final String JOB_TYPE_CUSTOM = "CUSTOM";

    /** 触发类型 */
    public static final String TRIGGER_MANUAL = "MANUAL";
    public static final String TRIGGER_SCHEDULE = "SCHEDULE";

    /** 日志状态 */
    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";

    private final SchedulerLogService schedulerLogService;
    private final EtlExecutionEngine etlExecutionEngine;
    private final WfExecutionEngine wfExecutionEngine;
    private final QualityExecutionEngine qualityExecutionEngine;

    /**
     * 使用 Quartz CronExpression 计算 Cron 表达式的下次执行时间
     *
     * @param cronExpression Quartz Cron 表达式（6-7 字段）
     * @return 下次执行时间，表达式非法或为空时返回 null
     */
    public LocalDateTime calculateNextFireTime(String cronExpression) {
        if (!StringUtils.hasText(cronExpression)) {
            return null;
        }
        try {
            CronExpression cron = new CronExpression(cronExpression);
            Date next = cron.getNextValidTimeAfter(new Date());
            if (next == null) {
                return null;
            }
            return LocalDateTime.ofInstant(next.toInstant(), ZoneId.systemDefault());
        } catch (ParseException e) {
            log.warn("无效的 Cron 表达式: {}, error={}", cronExpression, e.getMessage());
            return null;
        }
    }

    /**
     * 校验 Cron 表达式是否合法
     *
     * @param cronExpression Cron 表达式
     * @return true 合法；false 非法或为空
     */
    public boolean isValidCron(String cronExpression) {
        if (!StringUtils.hasText(cronExpression)) {
            return false;
        }
        try {
            new CronExpression(cronExpression);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    /**
     * 执行调度任务主入口（同步：创建日志 + 执行 + 更新日志）
     * <p>
     * 流程：创建 RUNNING 日志 → 按 jobType 分发执行 → 根据结果更新日志为 SUCCESS/FAILED
     * <p>
     * 说明：定时调度等需要同步拿到最终结果的场景使用本方法；
     * 手动触发如需非阻塞，请使用 {@link #createRunningLog} + {@link #executeAndUpdateLog} 配合异步线程池。
     *
     * @param job         调度任务
     * @param triggerType 触发类型：MANUAL / SCHEDULE
     * @return 调度日志（含执行结果）
     */
    public SchedulerLog executeJob(SchedulerJob job, String triggerType) {
        // 1. 创建 RUNNING 日志
        SchedulerLog logEntry = createRunningLog(job, triggerType);
        // 2. 执行任务并回写日志最终状态
        return executeAndUpdateLog(job, logEntry);
    }

    /**
     * 创建一条 RUNNING 状态的调度日志并持久化
     * <p>
     * 供异步触发场景使用：调用方先同步调用本方法拿到日志记录（让 HTTP 立即响应），
     * 再把实际执行提交到异步线程池。
     *
     * @param job         调度任务
     * @param triggerType 触发类型：MANUAL / SCHEDULE
     * @return 已持久化的 RUNNING 状态日志
     */
    public SchedulerLog createRunningLog(SchedulerJob job, String triggerType) {
        SchedulerLog logEntry = new SchedulerLog();
        logEntry.setJobId(job.getId());
        logEntry.setJobName(job.getJobName());
        logEntry.setTriggerType(triggerType);
        logEntry.setStatus(STATUS_RUNNING);
        logEntry.setRetryCount(0);
        logEntry.setStartTime(LocalDateTime.now());
        schedulerLogService.saveLog(logEntry);
        return logEntry;
    }

    /**
     * 执行任务并根据结果更新现有日志（不创建日志）
     * <p>
     * 供异步触发场景使用：调用方需先通过 {@link #createRunningLog} 创建并持久化 RUNNING 日志，
     * 再把本方法提交到异步线程池。执行成功更新为 SUCCESS，抛异常则更新为 FAILED 并记录错误信息。
     *
     * @param job      调度任务
     * @param logEntry 已存在的 RUNNING 状态日志（将被更新为最终状态）
     * @return 调度日志（含执行结果）
     */
    public SchedulerLog executeAndUpdateLog(SchedulerJob job, SchedulerLog logEntry) {
        long startMs = System.currentTimeMillis();
        try {
            // 1. 分发到对应执行引擎
            String output = dispatch(job);

            // 2. 标记成功
            logEntry.setStatus(STATUS_SUCCESS);
            logEntry.setOutputData(output);
            logEntry.setEndTime(LocalDateTime.now());
            logEntry.setCostMs(System.currentTimeMillis() - startMs);
            schedulerLogService.updateById(logEntry);

            // 3. 更新任务的上次/下次执行时间
            updateJobFireTimes(job);

            log.info("调度任务执行成功: jobId={}, jobName={}, costMs={}",
                    job.getId(), job.getJobName(), logEntry.getCostMs());
        } catch (Exception e) {
            log.error("调度任务执行失败: jobId={}, jobName={}", job.getId(), job.getJobName(), e);
            logEntry.setStatus(STATUS_FAILED);
            String msg = e.getMessage();
            logEntry.setErrorMessage(msg == null ? e.getClass().getSimpleName() : msg);
            logEntry.setEndTime(LocalDateTime.now());
            logEntry.setCostMs(System.currentTimeMillis() - startMs);
            schedulerLogService.updateById(logEntry);
        }
        return logEntry;
    }

    /**
     * 根据 jobType 分发到对应执行引擎
     * <p>
     * targetId 关联规则：
     * <ul>
     *   <li>ETL      → etl_pipeline.id，调用 {@link EtlExecutionEngine#executePipeline}</li>
     *   <li>WORKFLOW → wf_definition.id，调用 {@link WfExecutionEngine#executeWorkflow}</li>
     *   <li>QUALITY  → quality_task.id，调用 {@link QualityExecutionEngine#executeTask}</li>
     *   <li>SQL/CUSTOM → 当前不直接执行，仅记录输出</li>
     * </ul>
     *
     * @param job 调度任务
     * @return 执行输出摘要（JSON 字符串）
     */
    private String dispatch(SchedulerJob job) {
        String jobType = job.getJobType() == null ? "" : job.getJobType().toUpperCase();
        Long targetId = job.getTargetId();

        if (targetId == null) {
            throw new BusinessException("调度任务未关联目标对象 (targetId 为空): jobId=" + job.getId());
        }

        Map<String, Object> output = new LinkedHashMap<>();

        switch (jobType) {
            case JOB_TYPE_ETL: {
                log.info("调度分发到 ETL 引擎: jobId={}, pipelineId={}", job.getId(), targetId);
                var task = etlExecutionEngine.executePipeline(targetId, TRIGGER_SCHEDULE);
                output.put("taskType", "ETL");
                output.put("taskId", task.getId());
                output.put("taskCode", task.getTaskCode());
                output.put("status", task.getStatus());
                output.put("recordCount", task.getRecordCount());
                return JSONUtil.toJsonStr(output);
            }
            case JOB_TYPE_WORKFLOW: {
                log.info("调度分发到 Workflow 引擎: jobId={}, definitionId={}", job.getId(), targetId);
                Long instanceId = wfExecutionEngine.executeWorkflow(targetId, TRIGGER_SCHEDULE);
                output.put("taskType", "WORKFLOW");
                output.put("instanceId", instanceId);
                return JSONUtil.toJsonStr(output);
            }
            case JOB_TYPE_QUALITY: {
                log.info("调度分发到 Quality 引擎: jobId={}, qualityTaskId={}", job.getId(), targetId);
                var logs = qualityExecutionEngine.executeTask(targetId);
                output.put("taskType", "QUALITY");
                output.put("ruleCount", logs.size());
                long success = logs.stream().filter(l -> "SUCCESS".equals(l.getCheckStatus())).count();
                long failed = logs.stream().filter(l -> "FAILED".equals(l.getCheckStatus())).count();
                long warning = logs.stream().filter(l -> "WARNING".equals(l.getCheckStatus())).count();
                output.put("success", success);
                output.put("failed", failed);
                output.put("warning", warning);
                return JSONUtil.toJsonStr(output);
            }
            case JOB_TYPE_SQL:
            case JOB_TYPE_CUSTOM:
            default:
                log.warn("调度任务类型 [{}] 暂未接入执行引擎，跳过实际执行: jobId={}", jobType, job.getId());
                output.put("taskType", jobType);
                output.put("message", "未接入执行引擎，需手动执行");
                return JSONUtil.toJsonStr(output);
        }
    }

    /**
     * 更新任务的上次/下次执行时间
     * <p>
     * previousFireTime = 当前时间
     * nextFireTime = 根据 CronExpression 计算的下次时间
     *
     * @param job 调度任务
     */
    private void updateJobFireTimes(SchedulerJob job) {
        // 计算下次执行时间（如果任务有 Cron 表达式）
        LocalDateTime nextFire = calculateNextFireTime(job.getCronExpression());
        // 这里不直接更新数据库，由调用方决定是否持久化
        // 仅作为返回值参考
        if (nextFire != null) {
            log.debug("调度任务下次执行时间: jobId={}, nextFireTime={}", job.getId(), nextFire);
        }
    }

    /**
     * 将 LocalDateTime 转为 Date（供 CronExpression 使用）
     */
    public static Date toDate(LocalDateTime ldt) {
        if (ldt == null) return null;
        return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 将 Date 转为 LocalDateTime
     */
    public static LocalDateTime toLocalDateTime(Date date) {
        if (date == null) return null;
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    /**
     * 获取 Instant 形式的下次执行时间（供 Spring TaskScheduler 使用）
     */
    public Instant getNextFireInstant(String cronExpression) {
        LocalDateTime next = calculateNextFireTime(cronExpression);
        return next == null ? null : next.atZone(ZoneId.systemDefault()).toInstant();
    }

}
