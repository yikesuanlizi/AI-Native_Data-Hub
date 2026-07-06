package com.dataphub.bi.service;

import java.util.Map;

/**
 * 智能洞察服务
 * <p>
 * Phase 5.2 实现：对数据集执行预览查询，自动分析列类型、统计分布、数据质量，
 * 生成结构化的洞察报告。
 *
 * @author DataHub
 */
public interface InsightService {

    /**
     * 对指定数据集生成智能洞察
     *
     * @param datasetId 数据集 ID
     * @return 洞察结果（Map 结构，可序列化为 JSON）
     */
    Map<String, Object> generateInsight(Long datasetId);

}
