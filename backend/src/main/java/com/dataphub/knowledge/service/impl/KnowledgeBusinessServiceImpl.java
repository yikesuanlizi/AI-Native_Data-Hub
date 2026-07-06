package com.dataphub.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.knowledge.entity.KnowledgeBusiness;
import com.dataphub.knowledge.mapper.KnowledgeBusinessMapper;
import com.dataphub.knowledge.service.KnowledgeBusinessService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 业务知识服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBusinessServiceImpl extends ServiceImpl<KnowledgeBusinessMapper, KnowledgeBusiness> implements KnowledgeBusinessService {

    @Override
    public PageResult<KnowledgeBusiness> list(int pageNum, int pageSize, String keyword, String category) {
        LambdaQueryWrapper<KnowledgeBusiness> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(KnowledgeBusiness::getTitle, keyword)
                    .or().like(KnowledgeBusiness::getContent, keyword));
        }
        wrapper.eq(StringUtils.hasText(category), KnowledgeBusiness::getCategory, category);
        wrapper.orderByDesc(KnowledgeBusiness::getCreateTime);
        Page<KnowledgeBusiness> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public KnowledgeBusiness getById(Long id) {
        KnowledgeBusiness entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "业务知识不存在");
        }
        return entity;
    }

    @Override
    public void create(KnowledgeBusiness entity) {
        if (!StringUtils.hasText(entity.getTitle())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "标题不能为空");
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getVersion() == null) {
            entity.setVersion(1);
        }
        if (entity.getEmbeddingStatus() == null) {
            entity.setEmbeddingStatus(0);
        }
        baseMapper.insert(entity);
    }

    @Override
    public void update(KnowledgeBusiness entity) {
        KnowledgeBusiness existing = baseMapper.selectById(entity.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "业务知识不存在");
        }
        baseMapper.updateById(entity);
    }

    @Override
    public void delete(Long id) {
        KnowledgeBusiness existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "业务知识不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public List<KnowledgeBusiness> listByCategory(String category) {
        LambdaQueryWrapper<KnowledgeBusiness> wrapper = new LambdaQueryWrapper<KnowledgeBusiness>()
                .eq(KnowledgeBusiness::getCategory, category)
                .eq(KnowledgeBusiness::getStatus, 1)
                .orderByDesc(KnowledgeBusiness::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<KnowledgeBusiness> search(String keyword) {
        LambdaQueryWrapper<KnowledgeBusiness> wrapper = new LambdaQueryWrapper<KnowledgeBusiness>()
                .eq(KnowledgeBusiness::getStatus, 1)
                .and(StringUtils.hasText(keyword), w -> w.like(KnowledgeBusiness::getTitle, keyword)
                        .or().like(KnowledgeBusiness::getContent, keyword))
                .orderByDesc(KnowledgeBusiness::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

}
