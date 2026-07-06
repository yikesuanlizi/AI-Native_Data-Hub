package com.dataphub.etl.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.etl.entity.EtlNode;

import java.util.List;

/**
 * ETL 节点服务
 *
 * @author DataHub
 */
public interface EtlNodeService extends IService<EtlNode> {

    /**
     * 按流水线 ID 查询全部节点
     */
    List<EtlNode> listByPipeline(Long pipelineId);

    /**
     * 批量保存流水线节点（先清空原有节点再批量插入）
     */
    void saveNodes(Long pipelineId, List<EtlNode> nodes);

    /**
     * 查询节点详情
     */
    EtlNode getById(Long id);

    /**
     * 新增节点
     */
    void create(EtlNode node);

    /**
     * 修改节点
     */
    void update(EtlNode node);

    /**
     * 删除节点
     */
    void delete(Long id);

}
