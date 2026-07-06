package com.dataphub.workflow.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 节点执行日志实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wf_node_log")
public class WfNodeLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    /** 关联工作流实例 ID */
    private Long instanceId;
    /** 节点 ID */
    private String nodeId;
    /** 节点名称 */
    private String nodeName;
    /** 节点类型 */
    private String nodeType;
    /** 节点状态：PENDING/RUNNING/SUCCESS/FAILED/SKIPPED */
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

}
