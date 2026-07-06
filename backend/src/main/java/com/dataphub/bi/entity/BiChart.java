package com.dataphub.bi.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * BI 图表实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bi_chart")
public class BiChart extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 租户ID */
    private String tenantId;
    /** 图表名称 */
    private String chartName;
    /** 图表编码 */
    private String chartCode;
    /** 关联数据集ID */
    private Long datasetId;
    /** 图表类型：LINE/BAR/PIE/TABLE/METRIC/SCATTER/FUNNEL/HEATMAP */
    private String chartType;
    /** 图表配置 JSON */
    private String configJson;
    /** 样式配置 JSON */
    private String styleJson;
    /** 描述 */
    private String description;
    /** 缩略图 */
    private String thumbnail;

}
