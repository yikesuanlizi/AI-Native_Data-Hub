package com.dataphub.bi.controller;

import com.dataphub.bi.entity.BiDashboardChart;
import com.dataphub.bi.service.BiDashboardChartService;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BI 仪表盘图表关联控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/bi/dashboard-chart")
@RequiredArgsConstructor
public class BiDashboardChartController {

    private final BiDashboardChartService biDashboardChartService;

    /**
     * 查询某仪表盘的全部图表关联
     */
    @GetMapping("/dashboard/{dashboardId}")
    public R<List<BiDashboardChart>> listByDashboard(@PathVariable Long dashboardId) {
        return R.ok(biDashboardChartService.listByDashboard(dashboardId));
    }

    /**
     * 绑定图表到仪表盘
     */
    @PostMapping("/bind")
    public R<Void> bind(@RequestBody BiDashboardChart relation) {
        biDashboardChartService.bindChart(relation);
        return R.ok();
    }

    /**
     * 解绑单条关联
     */
    @DeleteMapping("/unbind/{id}")
    public R<Void> unbind(@PathVariable Long id) {
        biDashboardChartService.unbindChart(id);
        return R.ok();
    }

}
