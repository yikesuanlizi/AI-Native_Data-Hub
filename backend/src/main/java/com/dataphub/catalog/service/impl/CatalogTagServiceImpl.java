package com.dataphub.catalog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.catalog.entity.CatalogAssetTag;
import com.dataphub.catalog.entity.CatalogTag;
import com.dataphub.catalog.mapper.CatalogAssetTagMapper;
import com.dataphub.catalog.mapper.CatalogTagMapper;
import com.dataphub.catalog.service.CatalogTagService;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 标签字典服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogTagServiceImpl extends ServiceImpl<CatalogTagMapper, CatalogTag> implements CatalogTagService {

    private final CatalogAssetTagMapper catalogAssetTagMapper;

    @Override
    public PageResult<CatalogTag> list(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<CatalogTag> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(CatalogTag::getTagName, keyword)
                    .or().like(CatalogTag::getTagCode, keyword));
        }
        wrapper.orderByDesc(CatalogTag::getCreateTime);
        Page<CatalogTag> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public CatalogTag getById(Long id) {
        CatalogTag tag = baseMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "标签不存在");
        }
        return tag;
    }

    @Override
    public void create(CatalogTag tag) {
        if (!StringUtils.hasText(tag.getTagCode())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "标签编码不能为空");
        }
        // 校验编码唯一
        Long count = baseMapper.selectCount(new LambdaQueryWrapper<CatalogTag>()
                .eq(CatalogTag::getTagCode, tag.getTagCode()));
        if (count != null && count > 0) {
            throw new BusinessException("标签编码已存在");
        }
        baseMapper.insert(tag);
    }

    @Override
    public void update(CatalogTag tag) {
        CatalogTag existing = baseMapper.selectById(tag.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "标签不存在");
        }
        baseMapper.updateById(tag);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CatalogTag existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "标签不存在");
        }
        // 清理资产标签关联
        catalogAssetTagMapper.delete(new LambdaQueryWrapper<CatalogAssetTag>()
                .eq(CatalogAssetTag::getTagId, id));
        baseMapper.deleteById(id);
    }

}
