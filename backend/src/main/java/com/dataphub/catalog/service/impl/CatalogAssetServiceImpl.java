package com.dataphub.catalog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.catalog.entity.CatalogAsset;
import com.dataphub.catalog.entity.CatalogAssetTag;
import com.dataphub.catalog.entity.CatalogCategory;
import com.dataphub.catalog.entity.CatalogTag;
import com.dataphub.catalog.mapper.CatalogAssetMapper;
import com.dataphub.catalog.mapper.CatalogTagMapper;
import com.dataphub.catalog.service.CatalogAssetService;
import com.dataphub.catalog.service.CatalogAssetTagService;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 数据资产服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogAssetServiceImpl extends ServiceImpl<CatalogAssetMapper, CatalogAsset> implements CatalogAssetService {

    private final CatalogTagMapper catalogTagMapper;
    private final CatalogAssetTagService catalogAssetTagService;

    @Override
    public PageResult<CatalogAsset> list(int pageNum, int pageSize, Long categoryId, Long tagId, String keyword, String assetType) {
        MPJLambdaWrapper<CatalogAsset> wrapper = new MPJLambdaWrapper<CatalogAsset>()
                .selectAll(CatalogAsset.class)
                .selectAs(CatalogCategory::getCategoryName, CatalogAsset::getCategoryName)
                .leftJoin(CatalogCategory.class, CatalogCategory::getId, CatalogAsset::getCategoryId);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(CatalogAsset::getAssetName, keyword)
                    .or().like(CatalogAsset::getAssetCode, keyword));
        }
        wrapper.eq(categoryId != null, CatalogAsset::getCategoryId, categoryId);
        wrapper.eq(StringUtils.hasText(assetType), CatalogAsset::getAssetType, assetType.toUpperCase());
        // 按标签过滤时连表 catalog_asset_tag
        if (tagId != null) {
            wrapper.innerJoin(CatalogAssetTag.class, CatalogAssetTag::getAssetId, CatalogAsset::getId)
                    .eq(CatalogAssetTag::getTagId, tagId);
        }
        wrapper.orderByDesc(CatalogAsset::getCreateTime);
        Page<CatalogAsset> page = baseMapper.selectJoinPage(new Page<>(pageNum, pageSize), CatalogAsset.class, wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public CatalogAsset getById(Long id) {
        CatalogAsset asset = baseMapper.selectById(id);
        if (asset == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数据资产不存在");
        }
        // 加载关联标签列表
        MPJLambdaWrapper<CatalogTag> tagWrapper = new MPJLambdaWrapper<CatalogTag>()
                .selectAll(CatalogTag.class)
                .innerJoin(CatalogAssetTag.class, CatalogAssetTag::getTagId, CatalogTag::getId)
                .eq(CatalogAssetTag::getAssetId, id);
        asset.setTagList(catalogTagMapper.selectJoinList(CatalogTag.class, tagWrapper));
        return asset;
    }

    @Override
    public void create(CatalogAsset asset) {
        if (!StringUtils.hasText(asset.getAssetCode())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "资产编码不能为空");
        }
        if (asset.getStatus() == null) {
            asset.setStatus(1);
        }
        if (asset.getVisitCount() == null) {
            asset.setVisitCount(0L);
        }
        baseMapper.insert(asset);
    }

    @Override
    public void update(CatalogAsset asset) {
        CatalogAsset existing = baseMapper.selectById(asset.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数据资产不存在");
        }
        baseMapper.updateById(asset);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        CatalogAsset existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数据资产不存在");
        }
        // 清理标签关联
        catalogAssetTagService.unbindAll(id);
        baseMapper.deleteById(id);
    }

    @Override
    public List<CatalogAsset> listByCategory(Long categoryId) {
        LambdaQueryWrapper<CatalogAsset> wrapper = new LambdaQueryWrapper<CatalogAsset>()
                .eq(CatalogAsset::getCategoryId, categoryId)
                .orderByDesc(CatalogAsset::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<CatalogAsset> listByTag(Long tagId) {
        MPJLambdaWrapper<CatalogAsset> wrapper = new MPJLambdaWrapper<CatalogAsset>()
                .selectAll(CatalogAsset.class)
                .innerJoin(CatalogAssetTag.class, CatalogAssetTag::getAssetId, CatalogAsset::getId)
                .eq(CatalogAssetTag::getTagId, tagId)
                .orderByDesc(CatalogAsset::getCreateTime);
        return baseMapper.selectJoinList(CatalogAsset.class, wrapper);
    }

    @Override
    public void publish(Long id, Integer status) {
        CatalogAsset existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "数据资产不存在");
        }
        // 只更新 status 字段（1上架 0下架）
        LambdaUpdateWrapper<CatalogAsset> wrapper = new LambdaUpdateWrapper<CatalogAsset>()
                .set(CatalogAsset::getStatus, status)
                .eq(CatalogAsset::getId, id);
        baseMapper.update(null, wrapper);
    }

}
