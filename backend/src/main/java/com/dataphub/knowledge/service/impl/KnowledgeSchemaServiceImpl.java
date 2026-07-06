package com.dataphub.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.knowledge.entity.KnowledgeSchema;
import com.dataphub.knowledge.mapper.KnowledgeSchemaMapper;
import com.dataphub.knowledge.service.KnowledgeSchemaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Schema知识服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeSchemaServiceImpl extends ServiceImpl<KnowledgeSchemaMapper, KnowledgeSchema> implements KnowledgeSchemaService {

    @Override
    public PageResult<KnowledgeSchema> list(int pageNum, int pageSize, String keyword, Long datasourceId) {
        LambdaQueryWrapper<KnowledgeSchema> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(KnowledgeSchema::getTableName, keyword)
                    .or().like(KnowledgeSchema::getTableComment, keyword));
        }
        wrapper.eq(datasourceId != null, KnowledgeSchema::getDatasourceId, datasourceId);
        wrapper.orderByDesc(KnowledgeSchema::getCreateTime);
        Page<KnowledgeSchema> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public KnowledgeSchema getById(Long id) {
        KnowledgeSchema entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "Schema知识不存在");
        }
        return entity;
    }

    @Override
    public void create(KnowledgeSchema entity) {
        if (!StringUtils.hasText(entity.getTableName())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "表名不能为空");
        }
        if (entity.getEmbeddingStatus() == null) {
            entity.setEmbeddingStatus(0);
        }
        baseMapper.insert(entity);
    }

    @Override
    public void update(KnowledgeSchema entity) {
        KnowledgeSchema existing = baseMapper.selectById(entity.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "Schema知识不存在");
        }
        baseMapper.updateById(entity);
    }

    @Override
    public void delete(Long id) {
        KnowledgeSchema existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "Schema知识不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public List<KnowledgeSchema> listByDatasource(Long datasourceId) {
        LambdaQueryWrapper<KnowledgeSchema> wrapper = new LambdaQueryWrapper<KnowledgeSchema>()
                .eq(KnowledgeSchema::getDatasourceId, datasourceId)
                .orderByDesc(KnowledgeSchema::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<KnowledgeSchema> listByTable(String tableName) {
        LambdaQueryWrapper<KnowledgeSchema> wrapper = new LambdaQueryWrapper<KnowledgeSchema>()
                .eq(KnowledgeSchema::getTableName, tableName)
                .orderByDesc(KnowledgeSchema::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

}
