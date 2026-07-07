package com.dataphub.quality.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.dataphub.common.PageResult;
import com.dataphub.quality.entity.QualityReport;

import java.time.LocalDate;
import java.util.List;

/**
 * 质量报告服务
 *
 * @author DataHub
 */
public interface QualityReportService extends IService<QualityReport> {

    /**
     * 分页查询报告
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param taskId   任务ID（可选）
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     */
    PageResult<QualityReport> list(int pageNum, int pageSize, Long taskId, LocalDate startDate, LocalDate endDate);

    /**
     * 查询报告详情
     */
    QualityReport getById(Long id);

    /**
     * 生成质量报告（根据 task_log 聚合统计）
     */
    QualityReport generateReport(Long taskId);

    /**
     * 按任务查询报告
     */
    List<QualityReport> listByTask(Long taskId);

    /**
     * 按日期范围查询报告
     */
    List<QualityReport> listByDateRange(LocalDate startDate, LocalDate endDate);

}
