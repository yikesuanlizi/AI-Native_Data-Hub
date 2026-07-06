package com.dataphub.bi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.bi.entity.BiChart;
import com.dataphub.bi.entity.BiDashboard;
import com.dataphub.bi.entity.BiDashboardChart;
import com.dataphub.bi.mapper.BiDashboardMapper;
import com.dataphub.bi.service.BiChartService;
import com.dataphub.bi.service.BiDashboardChartService;
import com.dataphub.bi.service.BiDashboardService;
import com.dataphub.common.BusinessException;
import com.dataphub.common.PageResult;
import com.dataphub.common.ResultCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * BI 仪表盘服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BiDashboardServiceImpl extends ServiceImpl<BiDashboardMapper, BiDashboard> implements BiDashboardService {

    private final BiDashboardChartService biDashboardChartService;
    private final BiChartService biChartService;

    @Override
    public PageResult<BiDashboard> list(int pageNum, int pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<BiDashboard> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BiDashboard::getDashboardName, keyword)
                    .or().like(BiDashboard::getDashboardCode, keyword));
        }
        if (status != null) {
            wrapper.eq(BiDashboard::getStatus, status);
        }
        wrapper.orderByDesc(BiDashboard::getCreateTime);

        Page<BiDashboard> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public BiDashboard getById(Long id) {
        BiDashboard dashboard = baseMapper.selectById(id);
        if (dashboard == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "仪表盘不存在");
        }
        return dashboard;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(BiDashboard dashboard) {
        if (dashboard.getStatus() == null) {
            dashboard.setStatus(0);
        }
        baseMapper.insert(dashboard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(BiDashboard dashboard) {
        BiDashboard existing = baseMapper.selectById(dashboard.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "仪表盘不存在");
        }
        baseMapper.updateById(dashboard);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        BiDashboard existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "仪表盘不存在");
        }
        // 级联清理图表关联
        biDashboardChartService.removeAll(id);
        baseMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(Long id) {
        BiDashboard existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "仪表盘不存在");
        }
        // 只更新 status 字段（1 发布）
        LambdaUpdateWrapper<BiDashboard> wrapper = new LambdaUpdateWrapper<BiDashboard>()
                .set(BiDashboard::getStatus, 1)
                .eq(BiDashboard::getId, id);
        baseMapper.update(null, wrapper);
    }

    @Override
    public List<BiChart> listCharts(Long id) {
        return biChartService.listByDashboard(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveLayout(Long dashboardId, List<BiDashboardChart> chartRelations) {
        BiDashboard existing = baseMapper.selectById(dashboardId);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "仪表盘不存在");
        }
        // 委托关联服务：先删后插
        biDashboardChartService.saveLayout(dashboardId, chartRelations);
    }

}
