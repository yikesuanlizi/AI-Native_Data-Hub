package com.dataphub.scheduler.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 调度任务实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("scheduler_job")
public class SchedulerJob extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    /** 任务名称 */
    private String jobName;
    /** 任务编码 */
    private String jobCode;
    /** 任务组 */
    private String jobGroup;
    /** 任务类型：ETL/WORKFLOW/QUALITY/SQL/CUSTOM */
    private String jobType;
    /** 关联目标对象 ID（如 etl_pipeline.id） */
    private Long targetId;
    /** 关联目标类型 */
    private String targetType;
    /** Cron 表达式 */
    private String cronExpression;
    /** 描述 */
    private String description;
    /** 状态：1 启用，0 禁用 */
    private Integer status;
    /** 失火策略：FIRE_NOW/DO_NOTHING/ONCE */
    private String misfirePolicy;
    /** 是否允许并发：0 不允许，1 允许 */
    private Integer concurrent;
    /** 上次执行时间 */
    private LocalDateTime previousFireTime;
    /** 下次执行时间 */
    private LocalDateTime nextFireTime;

}
