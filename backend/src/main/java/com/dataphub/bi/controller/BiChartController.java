package com.dataphub.bi.controller;

import com.dataphub.bi.entity.BiChart;
import com.dataphub.bi.service.BiChartService;
import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BI 图表控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/bi/chart")
@RequiredArgsConstructor
public class BiChartController {

    private final BiChartService biChartService;

    @GetMapping("/page")
    public R<PageResult<BiChart>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String chartType,
            @RequestParam(required = false) Long datasetId) {
        PageResult<BiChart> result = biChartService.list(pageNum, pageSize, keyword, chartType, datasetId);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<BiChart> detail(@PathVariable Long id) {
        return R.ok(biChartService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody BiChart chart) {
        biChartService.create(chart);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody BiChart chart) {
        biChartService.update(chart);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        biChartService.delete(id);
        return R.ok();
    }

    /**
     * 按数据集查询图表列表
     */
    @GetMapping("/dataset/{datasetId}")
    public R<List<BiChart>> listByDataset(@PathVariable Long datasetId) {
        return R.ok(biChartService.listByDataset(datasetId));
    }

    /**
     * 按仪表盘查询图表列表
     */
    @GetMapping("/dashboard/{dashboardId}")
    public R<List<BiChart>> listByDashboard(@PathVariable Long dashboardId) {
        return R.ok(biChartService.listByDashboard(dashboardId));
    }

}
