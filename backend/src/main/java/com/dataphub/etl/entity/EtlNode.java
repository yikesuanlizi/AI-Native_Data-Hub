package com.dataphub.etl.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.dataphub.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ETL 节点实体
 *
 * @author DataHub
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("etl_node")
public class EtlNode extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private String tenantId;
    /** 所属流水线 ID */
    private Long pipelineId;
    /** 节点名称 */
    private String nodeName;
    /** 节点类型：SOURCE/TRANSFORM/SINK/JOIN/FILTER */
    private String nodeType;
    /** 节点 JSON 配置 */
    private String nodeConfig;
    /** 前置节点 ID */
    private Long prevNodeId;
    /** 后继节点 ID */
    private Long nextNodeId;
    /** 画布横坐标 */
    private Integer positionX;
    /** 画布纵坐标 */
    private Integer positionY;

}
