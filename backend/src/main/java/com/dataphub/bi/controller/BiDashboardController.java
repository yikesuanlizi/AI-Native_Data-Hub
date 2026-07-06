package com.dataphub.bi.controller;

import com.dataphub.bi.entity.BiChart;
import com.dataphub.bi.entity.BiDashboard;
import com.dataphub.bi.entity.BiDashboardChart;
import com.dataphub.bi.service.BiDashboardService;
import com.dataphub.common.PageResult;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * BI 仪表盘控制器
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/bi/dashboard")
@RequiredArgsConstructor
public class BiDashboardController {

    private final BiDashboardService biDashboardService;

    @GetMapping("/page")
    public R<PageResult<BiDashboard>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        PageResult<BiDashboard> result = biDashboardService.list(pageNum, pageSize, keyword, status);
        return R.ok(result);
    }

    @GetMapping("/{id}")
    public R<BiDashboard> detail(@PathVariable Long id) {
        return R.ok(biDashboardService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody BiDashboard dashboard) {
        biDashboardService.create(dashboard);
        return R.ok();
    }

    @PutMapping
    public R<Void> update(@RequestBody BiDashboard dashboard) {
        biDashboardService.update(dashboard);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        biDashboardService.delete(id);
        return R.ok();
    }

    /**
     * 发布仪表盘（status 置为 1）
     */
    @PostMapping("/publish/{id}")
    public R<Void> publish(@PathVariable Long id) {
        biDashboardService.publish(id);
        return R.ok();
    }

    /**
     * 查询仪表盘下的图表列表
     */
    @GetMapping("/{id}/charts")
    public R<List<BiChart>> listCharts(@PathVariable Long id) {
        return R.ok(biDashboardService.listCharts(id));
    }

    /**
     * 保存仪表盘布局（先删后插）
     */
    @PutMapping("/{id}/layout")
    public R<Void> saveLayout(@PathVariable Long id, @RequestBody List<BiDashboardChart> chartRelations) {
        biDashboardService.saveLayout(id, chartRelations);
        return R.ok();
    }

}
