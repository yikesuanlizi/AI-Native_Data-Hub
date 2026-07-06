package com.dataphub.quality.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 质量规则实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quality_rule")
public class QualityRule extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 规则名称 */
    private String ruleName;
    /** 规则编码 */
    private String ruleCode;
    /** 规则类型：COMPLETENESS完整性/ACCURACY准确性/CONSISTENCY一致性/TIMELINESS及时性/UNIQUENESS唯一性/VALIDITY有效性 */
    private String ruleType;
    /** 数据源ID */
    private Long datasourceId;
    /** schema 名称 */
    private String schemaName;
    /** 表名 */
    private String tableName;
    /** 列名 */
    private String columnName;
    /** 规则表达式 SQL */
    private String ruleExpr;
    /** 阈值百分比 */
    private BigDecimal threshold;
    /** 严重级别：HIGH/MEDIUM/LOW */
    private String severity;
    /** 状态：1启用 0禁用 */
    private Integer status;
    /** 描述 */
    private String description;

}
