package com.dataphub.workflow.engine;

import lombok.Data;

import java.util.List;

/**
 * DAG 节点定义，解析自 {@code WfDefinition.dagJson}。
 *
 * <p>dagJson 中每个节点结构示例：
 * <pre>
 * {"id":"n1","name":"查询源数据","type":"SQL","configJson":"{...}","dependencies":[]}
 * </pre>
 *
 * @author DataHub
 */
@Data
public class DagNode {

    /** 节点 ID（在单个 DAG 内唯一） */
    private String id;
    /** 节点名称 */
    private String name;
    /** 节点类型：SQL / ETL / AI / SHELL / CONDITION */
    private String type;
    /** 节点配置 JSON（按类型不同结构不同） */
    private String configJson;
    /** 父节点 ID 列表（依赖的前置节点） */
    private List<String> dependencies;

}
