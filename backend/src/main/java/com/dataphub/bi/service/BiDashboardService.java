package com.dataphub.bi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.bi.entity.BiChart;
import com.dataphub.bi.entity.BiDashboard;
import com.dataphub.common.PageResult;

import java.util.List;

/**
 * BI 仪表盘服务
 *
 * @author DataHub
 */
public interface BiDashboardService extends IService<BiDashboard> {

    /**
     * 分页查询仪表盘
     *
     * @param pageNum   页码
     * @param pageSize  每页大小
     * @param keyword   名称/编码模糊关键字
     * @param status    状态：1 发布，0 草稿
     */
    PageResult<BiDashboard> list(int pageNum, int pageSize, String keyword, Integer status);

    /**
     * 查询仪表盘详情
     */
    BiDashboard getById(Long id);

    /**
     * 新增仪表盘
     */
    void create(BiDashboard dashboard);

    /**
     * 修改仪表盘
     */
    void update(BiDashboard dashboard);

    /**
     * 删除仪表盘
     */
    void delete(Long id);

    /**
     * 发布仪表盘（status 置为 1）
     */
    void publish(Long id);

    /**
     * 查询仪表盘下的图表列表
     */
    List<BiChart> listCharts(Long id);

    /**
     * 保存仪表盘布局（dashboardId + 关联列表，先删后插）
     */
    void saveLayout(Long dashboardId, List<com.dataphub.bi.entity.BiDashboardChart> chartRelations);

}
