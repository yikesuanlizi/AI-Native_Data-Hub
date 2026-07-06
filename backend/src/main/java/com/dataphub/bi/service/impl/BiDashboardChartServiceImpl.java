package com.dataphub.bi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.bi.entity.BiDashboardChart;
import com.dataphub.bi.mapper.BiDashboardChartMapper;
import com.dataphub.bi.service.BiDashboardChartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * BI 仪表盘图表关联服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BiDashboardChartServiceImpl extends ServiceImpl<BiDashboardChartMapper, BiDashboardChart> implements BiDashboardChartService {

    @Override
    public List<BiDashboardChart> listByDashboard(Long dashboardId) {
        return baseMapper.selectList(new LambdaQueryWrapper<BiDashboardChart>()
                .eq(BiDashboardChart::getDashboardId, dashboardId)
                .orderByAsc(BiDashboardChart::getPositionY)
                .orderByAsc(BiDashboardChart::getPositionX));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveLayout(Long dashboardId, List<BiDashboardChart> chartRelations) {
        // 先删后插
        baseMapper.delete(new LambdaQueryWrapper<BiDashboardChart>()
                .eq(BiDashboardChart::getDashboardId, dashboardId));
        if (CollectionUtils.isEmpty(chartRelations)) {
            return;
        }
        // 统一注入 dashboardId，逐条插入（使用 basemapper 预封装方法）
        chartRelations.forEach(relation -> {
            relation.setDashboardId(dashboardId);
            relation.setId(null);
            baseMapper.insert(relation);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindChart(BiDashboardChart relation) {
        baseMapper.insert(relation);
    }

    @Override
    public void unbindChart(Long id) {
        baseMapper.deleteById(id);
    }

    @Override
    public void removeAll(Long dashboardId) {
        baseMapper.delete(new LambdaQueryWrapper<BiDashboardChart>()
                .eq(BiDashboardChart::getDashboardId, dashboardId));
    }

}
