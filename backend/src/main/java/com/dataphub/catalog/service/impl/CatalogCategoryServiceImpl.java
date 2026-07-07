package com.dataphub.catalog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.catalog.entity.CatalogAsset;
import com.dataphub.catalog.entity.CatalogCategory;
import com.dataphub.catalog.mapper.CatalogAssetMapper;
import com.dataphub.catalog.mapper.CatalogCategoryMapper;
import com.dataphub.catalog.service.CatalogCategoryService;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 资产分类服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogCategoryServiceImpl extends ServiceImpl<CatalogCategoryMapper, CatalogCategory> implements CatalogCategoryService {

    private final CatalogAssetMapper catalogAssetMapper;

    @Override
    public PageResult<CatalogCategory> list(int pageNum, int pageSize, String keyword) {
        LambdaQueryWrapper<CatalogCategory> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(CatalogCategory::getCategoryName, keyword)
                    .or().like(CatalogCategory::getCategoryCode, keyword));
        }
        wrapper.orderByAsc(CatalogCategory::getSortOrder).orderByDesc(CatalogCategory::getCreateTime);
        Page<CatalogCategory> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public List<CatalogCategory> listChildren(Long parentId) {
        Long pid = parentId == null ? 0L : parentId;
        LambdaQueryWrapper<CatalogCategory> wrapper = new LambdaQueryWrapper<CatalogCategory>()
                .eq(CatalogCategory::getParentId, pid)
                .orderByAsc(CatalogCategory::getSortOrder)
                .orderByDesc(CatalogCategory::getCreateTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<CatalogCategory> listTree() {
        // 一次查出全部分类，内存递归构建树
        List<CatalogCategory> all = baseMapper.selectList(new LambdaQueryWrapper<CatalogCategory>()
                .orderByAsc(CatalogCategory::getSortOrder));
        // 统计每个分类的资产数量
        List<CatalogAsset> allAssets = catalogAssetMapper.selectList(new LambdaQueryWrapper<CatalogAsset>()
                .select(CatalogAsset::getCategoryId));
        Map<Long, Long> assetCountMap = allAssets.stream()
                .filter(a -> a.getCategoryId() != null)
                .collect(Collectors.groupingBy(CatalogAsset::getCategoryId, Collectors.counting()));
        // 为每个分类设置资产数量
        for (CatalogCategory category : all) {
            long count = assetCountMap.getOrDefault(category.getId(), 0L);
            category.setAssetCount((int) count);
        }
        // 按 parentId 分组
        Map<Long, List<CatalogCategory>> grouped = all.stream()
                .collect(Collectors.groupingBy(c -> c.getParentId() == null ? 0L : c.getParentId()));
        // 为每个节点填充 children
        for (CatalogCategory category : all) {
            List<CatalogCategory> children = grouped.getOrDefault(category.getId(), new ArrayList<>());
            children.sort(Comparator.comparingInt(c -> c.getSortOrder() == null ? 0 : c.getSortOrder()));
            category.setChildren(children);
            // 累加子分类的资产数量
            int childAssetCount = children.stream()
                    .mapToInt(c -> c.getAssetCount() == null ? 0 : c.getAssetCount())
                    .sum();
            category.setAssetCount((category.getAssetCount() == null ? 0 : category.getAssetCount()) + childAssetCount);
        }
        // 返回根节点（parentId 为 0）
        List<CatalogCategory> roots = grouped.getOrDefault(0L, new ArrayList<>());
        roots.sort(Comparator.comparingInt(c -> c.getSortOrder() == null ? 0 : c.getSortOrder()));
        return roots;
    }

    @Override
    public CatalogCategory getById(Long id) {
        CatalogCategory category = baseMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "资产分类不存在");
        }
        return category;
    }

    @Override
    public void create(CatalogCategory category) {
        if (!StringUtils.hasText(category.getCategoryCode())) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "分类编码不能为空");
        }
        // 校验编码唯一
        Long count = baseMapper.selectCount(new LambdaQueryWrapper<CatalogCategory>()
                .eq(CatalogCategory::getCategoryCode, category.getCategoryCode()));
        if (count != null && count > 0) {
            throw new BusinessException("分类编码已存在");
        }
        if (category.getParentId() == null) {
            category.setParentId(0L);
        }
        if (category.getSortOrder() == null) {
            category.setSortOrder(0);
        }
        baseMapper.insert(category);
    }

    @Override
    public void update(CatalogCategory category) {
        CatalogCategory existing = baseMapper.selectById(category.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "资产分类不存在");
        }
        baseMapper.updateById(category);
    }

    @Override
    public void delete(Long id) {
        CatalogCategory existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "资产分类不存在");
        }
        // 校验是否存在子分类
        Long childCount = baseMapper.selectCount(new LambdaQueryWrapper<CatalogCategory>()
                .eq(CatalogCategory::getParentId, id));
        if (childCount != null && childCount > 0) {
            throw new BusinessException("存在子分类，请先删除子分类");
        }
        baseMapper.deleteById(id);
    }

}
