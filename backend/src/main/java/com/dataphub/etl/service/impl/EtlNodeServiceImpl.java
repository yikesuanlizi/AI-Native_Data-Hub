package com.dataphub.etl.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.ResultCode;
import com.dataphub.etl.entity.EtlNode;
import com.dataphub.etl.mapper.EtlNodeMapper;
import com.dataphub.etl.service.EtlNodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ETL 节点服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EtlNodeServiceImpl extends ServiceImpl<EtlNodeMapper, EtlNode> implements EtlNodeService {

    @Override
    public List<EtlNode> listByPipeline(Long pipelineId) {
        LambdaQueryWrapper<EtlNode> wrapper = new LambdaQueryWrapper<EtlNode>()
                .eq(EtlNode::getPipelineId, pipelineId)
                .orderByAsc(EtlNode::getId);
        return baseMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveNodes(Long pipelineId, List<EtlNode> nodes) {
        // 先删除该流水线下全部原有节点
        LambdaQueryWrapper<EtlNode> deleteWrapper = new LambdaQueryWrapper<EtlNode>()
                .eq(EtlNode::getPipelineId, pipelineId);
        baseMapper.delete(deleteWrapper);
        // 再批量插入新节点
        if (nodes != null && !nodes.isEmpty()) {
            nodes.forEach(node -> {
                node.setPipelineId(pipelineId);
                node.setId(null);
                baseMapper.insert(node);
            });
        }
    }

    @Override
    public EtlNode getById(Long id) {
        EtlNode node = baseMapper.selectById(id);
        if (node == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 节点不存在");
        }
        return node;
    }

    @Override
    public void create(EtlNode node) {
        baseMapper.insert(node);
    }

    @Override
    public void update(EtlNode node) {
        EtlNode existing = baseMapper.selectById(node.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 节点不存在");
        }
        baseMapper.updateById(node);
    }

    @Override
    public void delete(Long id) {
        EtlNode existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "ETL 节点不存在");
        }
        baseMapper.deleteById(id);
    }

}
