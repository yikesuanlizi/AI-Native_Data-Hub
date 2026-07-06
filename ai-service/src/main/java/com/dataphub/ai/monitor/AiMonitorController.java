package com.dataphub.ai.monitor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * AI Monitor Controller
 * <p>
 * 提供调用链查询、成本报表、质量评估接口
 *
 * @author DataHub
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/monitor")
@RequiredArgsConstructor
public class AiMonitorController {

    private final AiTracer aiTracer;
    private final CostReportService costReportService;

    /**
     * 列出最近的 traceId
     */
    @GetMapping("/traces")
    public List<String> listTraces(@RequestParam(defaultValue = "20") int limit) {
        return aiTracer.listRecentTraces(limit);
    }

    /**
     * 查询某次 trace 的完整调用链
     */
    @GetMapping("/traces/{traceId}")
    public List<AiTraceSpan> getTrace(@PathVariable String traceId) {
        return aiTracer.getTrace(traceId);
    }

    /**
     * 清空全部 trace
     */
    @DeleteMapping("/traces")
    public void clearTraces() {
        aiTracer.clearAll();
    }

    /**
     * 获取某天的成本统计
     */
    @GetMapping("/cost/daily")
    public CostStatisticsVO dailyCost(
            @RequestParam Long tenantId,
            @RequestParam(required = false) String date) {
        LocalDate localDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        return costReportService.getDailyStatistics(tenantId, localDate);
    }

    /**
     * 获取最近 N 天的成本统计
     */
    @GetMapping("/cost/range")
    public CostStatisticsVO rangeCost(
            @RequestParam Long tenantId,
            @RequestParam(defaultValue = "7") int days) {
        return costReportService.getRangeStatistics(tenantId, days);
    }
}
