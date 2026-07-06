package com.dataphub.quality.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 质量检查任务实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quality_task")
public class QualityTask extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 任务名称 */
    private String taskName;
    /** 任务编码 */
    private String taskCode;
    /** 关联规则ID（逗号分隔） */
    private String ruleIds;
    /** 调度 cron 表达式 */
    private String scheduleCron;
    /** 状态：1启用 0禁用 */
    private Integer status;
    /** 最近执行时间 */
    private LocalDateTime lastExecuteTime;

}
