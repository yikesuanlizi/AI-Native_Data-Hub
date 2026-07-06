package com.dataphub.bi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dataphub.bi.entity.BiChart;
import com.dataphub.bi.entity.BiDashboardChart;
import com.dataphub.bi.mapper.BiChartMapper;
import com.dataphub.bi.service.BiChartService;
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
 * BI 图表服务实现
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BiChartServiceImpl extends ServiceImpl<BiChartMapper, BiChart> implements BiChartService {

    @Override
    public PageResult<BiChart> list(int pageNum, int pageSize, String keyword, String chartType, Long datasetId) {
        LambdaQueryWrapper<BiChart> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(BiChart::getChartName, keyword)
                    .or().like(BiChart::getChartCode, keyword));
        }
        if (StringUtils.hasText(chartType)) {
            wrapper.eq(BiChart::getChartType, chartType);
        }
        if (datasetId != null) {
            wrapper.eq(BiChart::getDatasetId, datasetId);
        }
        wrapper.orderByDesc(BiChart::getCreateTime);

        Page<BiChart> page = baseMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), pageNum, pageSize);
    }

    @Override
    public BiChart getById(Long id) {
        BiChart chart = baseMapper.selectById(id);
        if (chart == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "图表不存在");
        }
        return chart;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(BiChart chart) {
        if (!StringUtils.hasText(chart.getChartType())) {
            chart.setChartType("LINE");
        }
        baseMapper.insert(chart);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(BiChart chart) {
        BiChart existing = baseMapper.selectById(chart.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "图表不存在");
        }
        baseMapper.updateById(chart);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        BiChart existing = baseMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "图表不存在");
        }
        baseMapper.deleteById(id);
    }

    @Override
    public List<BiChart> listByDataset(Long datasetId) {
        return baseMapper.selectList(new LambdaQueryWrapper<BiChart>()
                .eq(BiChart::getDatasetId, datasetId)
                .orderByDesc(BiChart::getCreateTime));
    }

    @Override
    public List<BiChart> listByDashboard(Long dashboardId) {
        // 连表 bi_dashboard_chart 查询仪表盘下的图表
        MPJLambdaWrapper<BiChart> wrapper = new MPJLambdaWrapper<BiChart>()
                .selectAll(BiChart.class)
                .innerJoin(BiDashboardChart.class, BiDashboardChart::getChartId, BiChart::getId)
                .eq(BiDashboardChart::getDashboardId, dashboardId)
                .orderByAsc(BiDashboardChart::getPositionY)
                .orderByAsc(BiDashboardChart::getPositionX);
        return baseMapper.selectJoinList(BiChart.class, wrapper);
    }

}
