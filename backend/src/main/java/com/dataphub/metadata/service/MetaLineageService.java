package com.dataphub.metadata.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.metadata.entity.MetaLineage;

import java.util.List;

/**
 * 元数据血缘服务
 *
 * @author DataHub
 */
public interface MetaLineageService extends IService<MetaLineage> {

    /**
     * 按目标查询直接上游血缘（一层）
     *
     * @param targetType 目标类型：table/field
     * @param targetId   目标ID
     */
    List<MetaLineage> listUpstream(String targetType, Long targetId);

    /**
     * 按源查询直接下游血缘（一层）
     *
     * @param sourceType 源类型：table/field
     * @param sourceId   源ID
     */
    List<MetaLineage> listDownstream(String sourceType, Long sourceId);

    /**
     * 递归查询全部上游血缘（多层追溯到根）
     *
     * @param targetType 目标类型
     * @param targetId   目标ID
     * @param maxDepth   最大深度，防止循环引用
     */
    List<MetaLineage> listUpstreamDeep(String targetType, Long targetId, int maxDepth);

    /**
     * 递归查询全部下游血缘（多层展开到叶子）
     *
     * @param sourceType 源类型
     * @param sourceId   源ID
     * @param maxDepth   最大深度，防止循环引用
     */
    List<MetaLineage> listDownstreamDeep(String sourceType, Long sourceId, int maxDepth);

    /**
     * 保存一条血缘关系
     */
    void saveLineage(MetaLineage lineage);

    /**
     * 删除指定源的下游血缘（重置血缘时调用）
     */
    void deleteBySource(String sourceType, Long sourceId);

    /**
     * 删除指定目标的上游血缘
     */
    void deleteByTarget(String targetType, Long targetId);
}
