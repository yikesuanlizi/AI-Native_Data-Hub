package com.dataphub.metadata.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.TenantEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 元数据-血缘关系表
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("meta_lineage")
public class MetaLineage extends TenantEntity {

    /** 源类型：table/field */
    private String sourceType;

    /** 源ID */
    private Long sourceId;

    /** 目标类型：table/field */
    private String targetType;

    /** 目标ID */
    private Long targetId;

    /** 关系类型：derive/transform/copy */
    private String relationType;

    /** 生成血缘的SQL文本 */
    private String sqlText;
}
