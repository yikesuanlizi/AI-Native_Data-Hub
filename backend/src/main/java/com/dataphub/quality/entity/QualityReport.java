package com.dataphub.quality.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 质量报告实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quality_report")
public class QualityReport extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 报告名称 */
    private String reportName;
    /** 任务ID */
    private Long taskId;
    /** 报告日期 */
    private LocalDate reportDate;
    /** 规则总数 */
    private Integer totalRules;
    /** 通过规则数 */
    private Integer passedRules;
    /** 警告规则数 */
    private Integer warningRules;
    /** 失败规则数 */
    private Integer failedRules;
    /** 综合得分 */
    private BigDecimal overallScore;
    /** 详细报告 JSON */
    private String reportJson;

}
