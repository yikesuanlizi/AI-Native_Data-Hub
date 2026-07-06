package com.dataphub.etl.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ETL 流水线实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("etl_pipeline")
public class EtlPipeline extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    /** 流水线名称 */
    private String pipelineName;
    /** 流水线编码 */
    private String pipelineCode;
    /** 描述 */
    private String description;
    /** 源数据源 ID */
    private Long datasourceId;
    /** 目标数据源 ID */
    private Long targetDatasourceId;
    /** 调度 Cron 表达式 */
    private String scheduleCron;
    /** 状态：1 启用，0 禁用 */
    private Integer status;

}
