package com.dataphub.workflow.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 工作流实例实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wf_instance")
public class WfInstance extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    /** 关联工作流定义 ID */
    private Long wfId;
    /** 实例编码 */
    private String instanceCode;
    /** 实例状态：PENDING/RUNNING/SUCCESS/FAILED/CANCELED */
    private String status;
    /** 触发类型：MANUAL/SCHEDULE/API */
    private String triggerType;
    /** 开始时间 */
    private LocalDateTime startTime;
    /** 结束时间 */
    private LocalDateTime endTime;
    /** 耗时（毫秒） */
    private Long costMs;
    /** 运行上下文 JSON */
    private String contextJson;
    /** 错误信息 */
    private String errorMessage;

}
