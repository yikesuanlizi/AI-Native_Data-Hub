package com.dataphub.quality.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 质量任务执行日志实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quality_task_log")
public class QualityTaskLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 任务ID */
    private Long taskId;
    /** 规则ID */
    private Long ruleId;
    /** 规则名称 */
    private String ruleName;
    /** 检查状态：PENDING/RUNNING/SUCCESS/FAILED/WARNING */
    private String checkStatus;
    /** 总记录数 */
    private Long totalCount;
    /** 错误数 */
    private Long errorCount;
    /** 通过率(%) */
    private BigDecimal passRate;
    /** 耗时(毫秒) */
    private Long costMs;
    /** 错误样本 JSON */
    private String errorSample;
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 错误信息 */
    private String errorMessage;

}
