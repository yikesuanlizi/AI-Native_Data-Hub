package com.dataphub.bi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.bi.entity.BiDashboardChart;

import java.util.List;

/**
 * BI 仪表盘图表关联服务
 *
 * @author DataHub
 */
public interface BiDashboardChartService extends IService<BiDashboardChart> {

    /**
     * 查询某仪表盘的全部图表关联
     */
    List<BiDashboardChart> listByDashboard(Long dashboardId);

    /**
     * 批量保存仪表盘布局（先删后插）
     *
     * @param dashboardId      仪表盘ID
     * @param chartRelations   图表关联列表
     */
    void saveLayout(Long dashboardId, List<BiDashboardChart> chartRelations);

    /**
     * 绑定图表到仪表盘（单条插入）
     */
    void bindChart(BiDashboardChart relation);

    /**
     * 解绑单条关联
     */
    void unbindChart(Long id);

    /**
     * 移除某仪表盘的全部图表关联
     */
    void removeAll(Long dashboardId);

}
