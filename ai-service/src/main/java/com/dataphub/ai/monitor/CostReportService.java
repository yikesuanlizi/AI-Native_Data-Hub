package com.dataphub.ai.monitor;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * AI 成本统计服务
 * <p>
 * 从 Redis 聚合 CostMeter 写入的统计数据，生成报表
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CostReportService {

    private final StringRedisTemplate redis;

    /**
     * 获取某租户某天的成本统计
     */
    public CostStatisticsVO getDailyStatistics(Long tenantId, LocalDate date) {
        String day = date.format(DateTimeFormatter.ISO_DATE);
        String prefix = "ai:stats:" + day + ":";

        try {
            // 总调用数
            String callsStr = redis.opsForValue().get(prefix + "calls:" + tenantId);
            long totalCalls = callsStr != null ? Long.parseLong(callsStr) : 0L;

            // 按 Skill 分布
            Map<Object, Object> skillMap = redis.opsForHash().entries(prefix + "skill:" + tenantId);
            Map<String, Long> callsBySkill = new HashMap<>();
            skillMap.forEach((k, v) -> callsBySkill.put(String.valueOf(k), Long.parseLong(String.valueOf(v))));

            // Token 消耗（按模型分 in/out）
            Map<Object, Object> tokenMap = redis.opsForHash().entries(prefix + "tokens:" + tenantId);
            Map<String, Long> callsByModel = new HashMap<>();
            long totalInputTokens = 0L;
            long totalOutputTokens = 0L;
            for (Map.Entry<Object, Object> entry : tokenMap.entrySet()) {
                String key = String.valueOf(entry.getKey());
                long val = Long.parseLong(String.valueOf(entry.getValue()));
                String modelName = key.endsWith(":in") ? key.substring(0, key.length() - 3) : key.substring(0, key.length() - 4);
                callsByModel.merge(modelName, val, Long::sum);
                if (key.endsWith(":in")) {
                    totalInputTokens += val;
                } else if (key.endsWith(":out")) {
                    totalOutputTokens += val;
                }
            }

            // 策略分布（从独立 key 读取，CostMeter 当前未写入，这里返回空 map）
            Map<String, Long> callsByStrategy = new HashMap<>();

            // 估算成本（粗略：每 1K tokens 0.002 美元）
            double estimatedCostUsd = (totalInputTokens + totalOutputTokens) / 1000.0 * 0.002;

            return CostStatisticsVO.builder()
                    .tenantId(tenantId)
                    .date(day)
                    .totalCalls(totalCalls)
                    .totalInputTokens(totalInputTokens)
                    .totalOutputTokens(totalOutputTokens)
                    .totalTokens(totalInputTokens + totalOutputTokens)
                    .estimatedCostUsd(estimatedCostUsd)
                    .callsBySkill(callsBySkill)
                    .callsByModel(callsByModel)
                    .callsByStrategy(callsByStrategy)
                    .build();
        } catch (Exception e) {
            log.warn("获取成本统计失败: {}", e.getMessage());
            return CostStatisticsVO.builder()
                    .tenantId(tenantId)
                    .date(day)
                    .totalCalls(0L)
                    .build();
        }
    }

    /**
     * 获取最近 N 天的统计汇总
     */
    public CostStatisticsVO getRangeStatistics(Long tenantId, int days) {
        CostStatisticsVO aggregated = null;
        for (int i = 0; i < days; i++) {
            LocalDate date = LocalDate.now().minusDays(i);
            CostStatisticsVO daily = getDailyStatistics(tenantId, date);
            if (aggregated == null) {
                aggregated = daily;
                aggregated.setDate(date.minusDays(days - 1) + " ~ " + date);
            } else {
                aggregated.setTotalCalls(aggregated.getTotalCalls() + daily.getTotalCalls());
                aggregated.setTotalInputTokens(aggregated.getTotalInputTokens() + daily.getTotalInputTokens());
                aggregated.setTotalOutputTokens(aggregated.getTotalOutputTokens() + daily.getTotalOutputTokens());
                aggregated.setTotalTokens(aggregated.getTotalTokens() + daily.getTotalTokens());
                aggregated.setEstimatedCostUsd(aggregated.getEstimatedCostUsd() + daily.getEstimatedCostUsd());
                // 合并 Skill 分布
                final CostStatisticsVO agg = aggregated;
                if (daily.getCallsBySkill() != null) {
                    daily.getCallsBySkill().forEach((k, v) ->
                            agg.getCallsBySkill().merge(k, v, Long::sum));
                }
                if (daily.getCallsByModel() != null) {
                    daily.getCallsByModel().forEach((k, v) ->
                            agg.getCallsByModel().merge(k, v, Long::sum));
                }
            }
        }
        return aggregated;
    }
}
