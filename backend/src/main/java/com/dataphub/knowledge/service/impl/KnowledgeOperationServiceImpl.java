package com.dataphub.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.dataphub.knowledge.entity.KnowledgeOperation;
import com.dataphub.knowledge.mapper.KnowledgeOperationMapper;
import com.dataphub.knowledge.service.KnowledgeOperationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 运维知识服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeOperationServiceImpl extends ServiceImpl<KnowledgeOperationMapper, KnowledgeOperation> implements KnowledgeOperationService {

    @Override
    public PageResult<KnowledgeOperation> list(int pageNum, int pageSize, String keyword, String issueType) {
        LambdaQueryWrapper<KnowledgeOperation> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(KnowledgeOperation::getTitle, keyword)
                    .or().like(KnowledgeOperation::getContent, keyword));
        }
        wrapper.eq(StringUtils.hasText(issueType), KnowledgeOperation::getIssueType, issueType);
        wrapper.orderByDesc(KnowledgeOperation::getCreateTime);
        Page<KnowledgeOperation> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public KnowledgeOperation getById(Long id) {
        KnowledgeOperation entity = baseMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "运维知识不存在");
        }
        return entity;
    }

    @Override
    public void create(KnowledgeOperation entity) {
        if (!StringUtils.hasText(entity.getTitle())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "标题不能为空");
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getViewCount() == null) {
            entity.setViewCount(0L);
        }
        if (entity.getEmbeddingStatus() == null) {
            entity.setEmbeddingStatus(0);
        }
        baseMapper.insert(entity);
    }

    @Override
    public void update(KnowledgeOperation entity) {
        KnowledgeOperation existing = baseMapper.selectById(entity.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "运维知识不存在");
        }
        baseMapper.updateById(entity);
    }

    @Override
    public void delete(Long id) {
        KnowledgeOperation existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "运维知识不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public List<KnowledgeOperation> listByIssueType(String issueType) {
        LambdaQueryWrapper<KnowledgeOperation> wrapper = new LambdaQueryWrapper<KnowledgeOperation>()
                .eq(KnowledgeOperation::getIssueType, issueType)
                .eq(KnowledgeOperation::getStatus, 1)
                .orderByDesc(KnowledgeOperation::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public void incrementViewCount(Long id) {
        KnowledgeOperation existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "运维知识不存在");
        }
        // 使用 update set 自增，避免并发覆盖问题
        LambdaUpdateWrapper<KnowledgeOperation> wrapper = new LambdaUpdateWrapper<KnowledgeOperation>()
                .setSql("view_count = view_count + 1")
                .eq(KnowledgeOperation::getId, id);
        baseMapper.update(null, wrapper);
    }

}
