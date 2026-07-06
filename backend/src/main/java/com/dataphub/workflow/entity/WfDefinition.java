package com.dataphub.workflow.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工作流定义实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("wf_definition")
public class WfDefinition extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    /** 工作流名称 */
    private String wfName;
    /** 工作流编码（唯一） */
    private String wfCode;
    /** 描述 */
    private String description;
    /** 分类 */
    private String category;
    /** DAG 定义 JSON */
    private String dagJson;
    /** 调度 Cron 表达式 */
    private String scheduleCron;
    /** 状态：1 启用，0 禁用 */
    private Integer status;
    /** 版本号 */
    private Integer version;

}
