package com.dataphub.catalog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.catalog.entity.CatalogAssetTag;
import com.dataphub.catalog.mapper.CatalogAssetTagMapper;
import com.dataphub.catalog.service.CatalogAssetTagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 资产标签关联服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogAssetTagServiceImpl extends ServiceImpl<CatalogAssetTagMapper, CatalogAssetTag> implements CatalogAssetTagService {

    @Override
    public List<CatalogAssetTag> listByAsset(Long assetId) {
        return baseMapper.selectList(new LambdaQueryWrapper<CatalogAssetTag>()
                .eq(CatalogAssetTag::getAssetId, assetId));
    }

    @Override
    public List<CatalogAssetTag> listByTag(Long tagId) {
        return baseMapper.selectList(new LambdaQueryWrapper<CatalogAssetTag>()
                .eq(CatalogAssetTag::getTagId, tagId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindTags(Long assetId, List<Long> tagIds) {
        // 先删后插
        baseMapper.delete(new LambdaQueryWrapper<CatalogAssetTag>()
                .eq(CatalogAssetTag::getAssetId, assetId));
        if (CollectionUtils.isEmpty(tagIds)) {
            return;
        }
        List<CatalogAssetTag> relations = new ArrayList<>(tagIds.size());
        for (Long tagId : tagIds) {
            CatalogAssetTag relation = new CatalogAssetTag();
            relation.setAssetId(assetId);
            relation.setTagId(tagId);
            relations.add(relation);
        }
        // 逐条插入（使用 basemapper 预封装方法）
        relations.forEach(baseMapper::insert);
    }

    @Override
    public void unbindAll(Long assetId) {
        baseMapper.delete(new LambdaQueryWrapper<CatalogAssetTag>()
                .eq(CatalogAssetTag::getAssetId, assetId));
    }

}
