package com.dataphub.bi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.bi.entity.BiChart;
import com.dataphub.common.PageResult;

import java.util.List;

/**
 * BI 图表服务
 *
 * @author DataHub
 */
public interface BiChartService extends IService<BiChart> {

    /**
     * 分页查询图表
     *
     * @param pageNum    页码
     * @param pageSize   每页大小
     * @param keyword    名称/编码模糊关键字
     * @param chartType  图表类型
     * @param datasetId  关联数据集ID
     */
    PageResult<BiChart> list(int pageNum, int pageSize, String keyword, String chartType, Long datasetId);

    /**
     * 查询图表详情
     */
    BiChart getById(Long id);

    /**
     * 新增图表
     */
    void create(BiChart chart);

    /**
     * 修改图表
     */
    void update(BiChart chart);

    /**
     * 删除图表
     */
    void delete(Long id);

    /**
     * 按数据集查询图表列表
     */
    List<BiChart> listByDataset(Long datasetId);

    /**
     * 按仪表盘查询图表列表（通过 bi_dashboard_chart 关联）
     */
    List<BiChart> listByDashboard(Long dashboardId);

}
