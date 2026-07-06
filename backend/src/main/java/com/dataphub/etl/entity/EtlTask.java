package com.dataphub.etl.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * ETL 任务实例实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("etl_task")
public class EtlTask extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    /** 所属流水线 ID */
    private Long pipelineId;
    /** 任务编码 */
    private String taskCode;
    /** 任务状态：PENDING/RUNNING/SUCCESS/FAILED/CANCELED */
    private String status;
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 耗时（毫秒） */
    private Long costMs;
    /** 处理记录数 */
    private Long recordCount;
    /** 错误信息 */
    private String errorMessage;
    /** 触发类型：MANUAL/SCHEDULE */
    private String triggerType;

}
