package com.dataphub.scheduler.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 调度日志实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("scheduler_log")
public class SchedulerLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    /** 任务 ID */
    private Long jobId;
    /** 任务名称 */
    private String jobName;
    /** 触发类型：MANUAL/SCHEDULE */
    private String triggerType;
    /** 执行状态：PENDING/RUNNING/SUCCESS/FAILED/TIMEOUT */
    private String status;
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 耗时（毫秒） */
    private Long costMs;
    /** 输入数据 */
    private String inputData;
    /** 输出数据 */
    private String outputData;
    /** 错误信息 */
    private String errorMessage;
    /** 重试次数 */
    private Integer retryCount;

}
