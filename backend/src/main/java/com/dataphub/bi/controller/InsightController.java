package com.dataphub.bi.controller;

import com.dataphub.bi.service.InsightService;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 智能洞察控制器
 * <p>
 * Phase 5.3 实现：提供数据集智能洞察 REST API，
 * 返回列级统计、数据质量、异常检测、推荐建议等分析结果。
 *
 * @author DataHub
 */
@RestController
@RequestMapping("/api/bi/insight")
@RequiredArgsConstructor
public class InsightController {

    private final InsightService insightService;

    /**
     * 对指定数据集生成智能洞察
     * <p>
     * 返回结构：
     * <pre>
     * {
     *   "datasetName": "...",
     *   "totalRows": N,
     *   "columnCount": N,
     *   "columns": [{ name, semanticType, stats... }],
     *   "quality": { completeness, avgNullRate, highNullColumns, lowCardinalityColumns },
     *   "anomalies": [{ column, type, outlierCount, lowerBound, upperBound }],
     *   "recommendations": ["建议1", "建议2", ...]
     * }
     * </pre>
     */
    @GetMapping("/{datasetId}")
    public R<Map<String, Object>> generateInsight(@PathVariable Long datasetId) {
        return R.ok(insightService.generateInsight(datasetId));
    }

}
