package com.dataphub.ai.monitor;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dataphub.common.R;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicLong;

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

    private final ConcurrentLinkedQueue<AiCallRecordVO> callRecords = new ConcurrentLinkedQueue<>();
    private final AtomicLong callIdGenerator = new AtomicLong(0);

    private static final String[] SKILLS = {
            "sql-generate", "sql-explain", "sql-optimize", "sql-review",
            "data-analysis", "quality-analyze", "etl-pipeline-gen",
            "field-describe", "lineage-parse", "dashboard-gen", "log-diagnose"
    };
    private static final String[] MODELS = {
            "gpt-4o-mini", "gpt-4o", "claude-3-opus", "glm-4", "qwen-max"
    };
    private static final String[] STATUSES = {"SUCCESS", "SUCCESS", "SUCCESS", "SUCCESS", "FAILED"};
    private static final String[] USERS = {"admin", "zhangsan", "lisi", "wangwu"};

    // ==================== 统计概览 ====================

    @GetMapping("/stats")
    public R<MonitorStatsVO> getStats() {
        long totalCalls = callRecords.size();
        long successCount = callRecords.stream().filter(r -> r.getStatus() == 1).count();
        long failCount = totalCalls - successCount;
        int totalTokens = callRecords.stream().mapToInt(AiCallRecordVO::getTotalTokens).sum();
        int promptTokens = callRecords.stream().mapToInt(AiCallRecordVO::getPromptTokens).sum();
        int completionTokens = callRecords.stream().mapToInt(AiCallRecordVO::getCompletionTokens).sum();
        double totalCost = callRecords.stream().mapToDouble(AiCallRecordVO::getCost).sum();

        long todayCalls = callRecords.stream()
                .filter(r -> r.getCreateTime() != null
                        && r.getCreateTime().startsWith(LocalDate.now().format(DateTimeFormatter.ISO_DATE)))
                .count();
        double todayCost = callRecords.stream()
                .filter(r -> r.getCreateTime() != null
                        && r.getCreateTime().startsWith(LocalDate.now().format(DateTimeFormatter.ISO_DATE)))
                .mapToDouble(AiCallRecordVO::getCost).sum();
        double failRate = totalCalls > 0 ? Math.round((failCount * 10000.0 / totalCalls)) / 100.0 : 0;

        return R.ok(MonitorStatsVO.builder()
                .totalCalls(totalCalls)
                .todayCalls(todayCalls)
                .totalTokens((long) totalTokens)
                .promptTokens((long) promptTokens)
                .completionTokens((long) completionTokens)
                .totalCost(Math.round(totalCost * 10000) / 10000.0)
                .todayCost(Math.round(todayCost * 10000) / 10000.0)
                .failRate(failRate)
                .failCount(failCount)
                .build());
    }

    // ==================== 调用记录分页 ====================

    @GetMapping("/calls/page")
    public R<IPage<AiCallRecordVO>> pageCalls(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {

        List<AiCallRecordVO> all = new ArrayList<>(callRecords);
        all.sort((a, b) -> {
            if (a.getCreateTime() == null) return 1;
            if (b.getCreateTime() == null) return -1;
            return b.getCreateTime().compareTo(a.getCreateTime());
        });

        List<AiCallRecordVO> filtered = all.stream().filter(r -> {
            if (keyword != null && !keyword.isEmpty()) {
                boolean match = (r.getSkillName() != null && r.getSkillName().contains(keyword))
                        || (r.getUsername() != null && r.getUsername().contains(keyword));
                if (!match) return false;
            }
            if (model != null && !model.isEmpty()) {
                if (!model.equals(r.getModel())) return false;
            }
            if (status != null) {
                if (!status.equals(r.getStatus())) return false;
            }
            if (startTime != null && !startTime.isEmpty()) {
                if (r.getCreateTime() == null || r.getCreateTime().compareTo(startTime) < 0) return false;
            }
            if (endTime != null && !endTime.isEmpty()) {
                if (r.getCreateTime() == null || r.getCreateTime().compareTo(endTime) > 0) return false;
            }
            return true;
        }).toList();

        long total = filtered.size();
        int from = (int) Math.min((pageNum - 1) * pageSize, total);
        int to = (int) Math.min(from + pageSize, total);
        List<AiCallRecordVO> records = filtered.subList(from, to);

        Page<AiCallRecordVO> page = new Page<>(pageNum, pageSize, total);
        page.setRecords(records);
        return R.ok(page);
    }

    // ==================== 成本报表 ====================

    @GetMapping("/cost/report")
    public R<List<CostReportItemVO>> costReport(
            @RequestParam(defaultValue = "day") String dimension,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate) {

        List<CostReportItemVO> result = new ArrayList<>();
        LocalDate start = startDate != null ? LocalDate.parse(startDate) : LocalDate.now().minusDays(6);
        LocalDate end = endDate != null ? LocalDate.parse(endDate) : LocalDate.now();

        switch (dimension) {
            case "day" -> {
                for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
                    String dayStr = date.format(DateTimeFormatter.ISO_DATE);
                    List<AiCallRecordVO> dayRecords = callRecords.stream()
                            .filter(r -> r.getCreateTime() != null && r.getCreateTime().startsWith(dayStr))
                            .toList();
                    result.add(buildReportItem(dayStr, dayRecords));
                }
            }
            case "model" -> {
                Map<String, List<AiCallRecordVO>> grouped = new HashMap<>();
                for (AiCallRecordVO r : callRecords) {
                    if (r.getModel() == null) continue;
                    grouped.computeIfAbsent(r.getModel(), k -> new ArrayList<>()).add(r);
                }
                for (Map.Entry<String, List<AiCallRecordVO>> e : grouped.entrySet()) {
                    result.add(buildReportItem(e.getKey(), e.getValue()));
                }
                result.sort((a, b) -> Double.compare(b.getTotalCost(), a.getTotalCost()));
            }
            case "skill" -> {
                Map<String, List<AiCallRecordVO>> grouped = new HashMap<>();
                for (AiCallRecordVO r : callRecords) {
                    if (r.getSkillName() == null) continue;
                    grouped.computeIfAbsent(r.getSkillName(), k -> new ArrayList<>()).add(r);
                }
                for (Map.Entry<String, List<AiCallRecordVO>> e : grouped.entrySet()) {
                    result.add(buildReportItem(e.getKey(), e.getValue()));
                }
                result.sort((a, b) -> Double.compare(b.getTotalCost(), a.getTotalCost()));
            }
            case "user" -> {
                Map<String, List<AiCallRecordVO>> grouped = new HashMap<>();
                for (AiCallRecordVO r : callRecords) {
                    if (r.getUsername() == null) continue;
                    grouped.computeIfAbsent(r.getUsername(), k -> new ArrayList<>()).add(r);
                }
                for (Map.Entry<String, List<AiCallRecordVO>> e : grouped.entrySet()) {
                    result.add(buildReportItem(e.getKey(), e.getValue()));
                }
                result.sort((a, b) -> Double.compare(b.getTotalCost(), a.getTotalCost()));
            }
            default -> {
                result.add(buildReportItem("total", new ArrayList<>(callRecords)));
            }
        }
        return R.ok(result);
    }

    private CostReportItemVO buildReportItem(String dimension, List<AiCallRecordVO> records) {
        long callCount = records.size();
        int totalTokens = records.stream().mapToInt(AiCallRecordVO::getTotalTokens).sum();
        int promptTokens = records.stream().mapToInt(AiCallRecordVO::getPromptTokens).sum();
        int completionTokens = records.stream().mapToInt(AiCallRecordVO::getCompletionTokens).sum();
        double totalCost = records.stream().mapToDouble(AiCallRecordVO::getCost).sum();
        double avgCost = callCount > 0 ? totalCost / callCount : 0;
        double avgDuration = callCount > 0
                ? records.stream().mapToLong(AiCallRecordVO::getDuration).average().orElse(0)
                : 0;

        return CostReportItemVO.builder()
                .dimension(dimension)
                .callCount(callCount)
                .totalTokens((long) totalTokens)
                .promptTokens((long) promptTokens)
                .completionTokens((long) completionTokens)
                .totalCost(Math.round(totalCost * 10000) / 10000.0)
                .avgCost(Math.round(avgCost * 10000) / 10000.0)
                .avgDuration((long) avgDuration)
                .build();
    }

    // ==================== 以下为原有接口，保持兼容 ====================

    @GetMapping("/traces")
    public List<String> listTraces(@RequestParam(defaultValue = "20") int limit) {
        return aiTracer.listRecentTraces(limit);
    }

    @GetMapping("/traces/{traceId}")
    public List<AiTraceSpan> getTrace(@PathVariable String traceId) {
        return aiTracer.getTrace(traceId);
    }

    @DeleteMapping("/traces")
    public void clearTraces() {
        aiTracer.clearAll();
    }

    @GetMapping("/cost/daily")
    public CostStatisticsVO dailyCost(
            @RequestParam Long tenantId,
            @RequestParam(required = false) String date) {
        LocalDate localDate = date != null ? LocalDate.parse(date) : LocalDate.now();
        return costReportService.getDailyStatistics(tenantId, localDate);
    }

    @GetMapping("/cost/range")
    public CostStatisticsVO rangeCost(
            @RequestParam Long tenantId,
            @RequestParam(defaultValue = "7") int days) {
        return costReportService.getRangeStatistics(tenantId, days);
    }
}
