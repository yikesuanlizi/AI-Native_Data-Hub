package com.dataphub.metadata.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.metadata.entity.MetaLineage;
import com.dataphub.metadata.mapper.MetaLineageMapper;
import com.dataphub.metadata.service.MetaLineageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 元数据血缘服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
public class MetaLineageServiceImpl extends ServiceImpl<MetaLineageMapper, MetaLineage> implements MetaLineageService {

    @Override
    public List<MetaLineage> listUpstream(String targetType, Long targetId) {
        LambdaQueryWrapper<MetaLineage> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(targetType)) {
            wrapper.eq(MetaLineage::getTargetType, targetType);
        }
        if (targetId != null) {
            wrapper.eq(MetaLineage::getTargetId, targetId);
        }
        return this.list(wrapper);
    }

    @Override
    public List<MetaLineage> listDownstream(String sourceType, Long sourceId) {
        LambdaQueryWrapper<MetaLineage> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(sourceType)) {
            wrapper.eq(MetaLineage::getSourceType, sourceType);
        }
        if (sourceId != null) {
            wrapper.eq(MetaLineage::getSourceId, sourceId);
        }
        return this.list(wrapper);
    }

    @Override
    public List<MetaLineage> listUpstreamDeep(String targetType, Long targetId, int maxDepth) {
        List<MetaLineage> result = new ArrayList<>();
        // 访问集合，防止循环引用
        Set<String> visited = new HashSet<>();
        // BFS 队列：每层附带当前层深度
        List<long[]> frontier = new ArrayList<>();
        // 简化处理：直接按 targetType + targetId 递归
        recursiveUpstream(targetType, targetId, 0, maxDepth, visited, result);
        return result;
    }

    /**
     * 递归向上追溯血缘
     */
    private void recursiveUpstream(String targetType, Long targetId, int depth, int maxDepth,
                                   Set<String> visited, List<MetaLineage> result) {
        if (depth >= maxDepth) {
            return;
        }
        String key = targetType + ":" + targetId;
        if (visited.contains(key)) {
            // 循环引用，跳过
            return;
        }
        visited.add(key);

        List<MetaLineage> direct = this.listUpstream(targetType, targetId);
        if (direct == null || direct.isEmpty()) {
            return;
        }
        for (MetaLineage lineage : direct) {
            result.add(lineage);
            // 继续向上追溯源
            recursiveUpstream(lineage.getSourceType(), lineage.getSourceId(),
                    depth + 1, maxDepth, visited, result);
        }
    }

    @Override
    public List<MetaLineage> listDownstreamDeep(String sourceType, Long sourceId, int maxDepth) {
        List<MetaLineage> result = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        recursiveDownstream(sourceType, sourceId, 0, maxDepth, visited, result);
        return result;
    }

    /**
     * 递归向下展开血缘
     */
    private void recursiveDownstream(String sourceType, Long sourceId, int depth, int maxDepth,
                                     Set<String> visited, List<MetaLineage> result) {
        if (depth >= maxDepth) {
            return;
        }
        String key = sourceType + ":" + sourceId;
        if (visited.contains(key)) {
            return;
        }
        visited.add(key);

        List<MetaLineage> direct = this.listDownstream(sourceType, sourceId);
        if (direct == null || direct.isEmpty()) {
            return;
        }
        for (MetaLineage lineage : direct) {
            result.add(lineage);
            recursiveDownstream(lineage.getTargetType(), lineage.getTargetId(),
                    depth + 1, maxDepth, visited, result);
        }
    }

    @Override
    public void saveLineage(MetaLineage lineage) {
        this.save(lineage);
    }

    @Override
    public void deleteBySource(String sourceType, Long sourceId) {
        LambdaQueryWrapper<MetaLineage> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(sourceType)) {
            wrapper.eq(MetaLineage::getSourceType, sourceType);
        }
        if (sourceId != null) {
            wrapper.eq(MetaLineage::getSourceId, sourceId);
        }
        this.remove(wrapper);
    }

    @Override
    public void deleteByTarget(String targetType, Long targetId) {
        LambdaQueryWrapper<MetaLineage> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(targetType)) {
            wrapper.eq(MetaLineage::getTargetType, targetType);
        }
        if (targetId != null) {
            wrapper.eq(MetaLineage::getTargetId, targetId);
        }
        this.remove(wrapper);
    }
}
