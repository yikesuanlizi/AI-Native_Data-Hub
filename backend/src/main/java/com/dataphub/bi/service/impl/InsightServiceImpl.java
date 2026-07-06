package com.dataphub.bi.service.impl;

import com.dataphub.bi.entity.BiDataset;
import com.dataphub.bi.service.BiDatasetService;
import com.dataphub.bi.service.InsightService;
import com.dataphub.common.BusinessException;
import com.dataphub.datasource.service.DatasourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 智能洞察服务实现
 * <p>
 * Phase 5.2 实现：通过 JDBC 执行数据集 query_sql，采集前 N 行样本数据，
 * 在内存中计算列级统计指标（数值型 min/max/avg/stddev，分类型 top values/distinct count，
 * 时间型范围），并生成数据质量摘要和异常检测提示。
 * <p>
 * 分析维度：
 * <ol>
 *   <li>概览：总行数、列数、分析样本数</li>
 *   <li>列分析：每列的类型推断、统计指标、空值率、基数</li>
 *   <li>数据质量：完整性评分、建议字段</li>
 *   <li>异常检测：数值列离群点（IQR 法）</li>
 * </ol>
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InsightServiceImpl implements InsightService {

    /** 分析样本最大行数 */
    private static final int SAMPLE_LIMIT = 1000;
    /** 查询超时时间（秒） */
    private static final int QUERY_TIMEOUT_SECONDS = 60;
    /** 分类列 Top N 值 */
    private static final int CATEGORICAL_TOP_N = 10;
    /** 离群点 IQR 系数 */
    private static final double IQR_FACTOR = 1.5;

    private final BiDatasetService biDatasetService;
    private final DatasourceService datasourceService;

    @Override
    public Map<String, Object> generateInsight(Long datasetId) {
        BiDataset dataset = biDatasetService.getById(datasetId);

        if (!StringUtils.hasText(dataset.getQuerySql())) {
            throw new BusinessException("数据集 query_sql 为空，无法生成洞察");
        }
        if (dataset.getDatasourceId() == null) {
            throw new BusinessException("数据集未关联数据源，无法生成洞察");
        }

        // 执行查询采集样本
        SampleData sample = collectSample(dataset.getDatasourceId(), dataset.getQuerySql());

        // 分析并生成洞察
        return analyze(sample, dataset.getDatasetName());
    }

    /**
     * 执行查询并采集样本数据
     */
    private SampleData collectSample(Long datasourceId, String querySql) {
        String wrappedSql = wrapSelectWithLimit(querySql.trim().replaceAll(";+$", ""), SAMPLE_LIMIT);

        try (Connection conn = datasourceService.getConnection(datasourceId);
             Statement stmt = conn.createStatement()) {
            stmt.setQueryTimeout(QUERY_TIMEOUT_SECONDS);

            try (ResultSet rs = stmt.executeQuery(wrappedSql)) {
                ResultSetMetaData meta = rs.getMetaData();
                int colCount = meta.getColumnCount();

                List<String> columnNames = new ArrayList<>(colCount);
                List<String> columnTypes = new ArrayList<>(colCount);
                for (int i = 1; i <= colCount; i++) {
                    columnNames.add(meta.getColumnLabel(i));
                    columnTypes.add(meta.getColumnTypeName(i));
                }

                List<Object[]> rows = new ArrayList<>();
                while (rows.size() < SAMPLE_LIMIT && rs.next()) {
                    Object[] row = new Object[colCount];
                    for (int i = 0; i < colCount; i++) {
                        row[i] = rs.getObject(i + 1);
                    }
                    rows.add(row);
                }

                return new SampleData(columnNames, columnTypes, rows);
            }
        } catch (SQLException e) {
            log.error("洞察采样查询失败: datasourceId={}, sql={}", datasourceId, querySql, e);
            throw new BusinessException("洞察采样查询失败: " + e.getMessage());
        }
    }

    /**
     * 分析样本数据并生成洞察报告
     */
    private Map<String, Object> analyze(SampleData sample, String datasetName) {
        Map<String, Object> insight = new LinkedHashMap<>();

        // 1. 概览
        insight.put("datasetName", datasetName);
        insight.put("totalRows", sample.rows.size());
        insight.put("columnCount", sample.columnNames.size());
        insight.put("sampleSize", sample.rows.size());
        insight.put("analyzedAt", LocalDateTime.now().toString());

        // 2. 列分析
        List<Map<String, Object>> columns = new ArrayList<>();
        for (int i = 0; i < sample.columnNames.size(); i++) {
            columns.add(analyzeColumn(sample, i));
        }
        insight.put("columns", columns);

        // 3. 数据质量
        insight.put("quality", analyzeQuality(columns));

        // 4. 异常检测
        List<Map<String, Object>> anomalies = detectAnomalies(sample, columns);
        insight.put("anomalies", anomalies);

        // 5. 洞察建议
        insight.put("recommendations", generateRecommendations(columns, sample.rows.size()));

        return insight;
    }

    /**
     * 分析单列：类型推断 + 统计指标
     */
    private Map<String, Object> analyzeColumn(SampleData sample, int colIndex) {
        Map<String, Object> colInfo = new LinkedHashMap<>();
        String colName = sample.columnNames.get(colIndex);
        String sqlType = sample.columnTypes.get(colIndex);
        colInfo.put("name", colName);
        colInfo.put("sqlType", sqlType);

        // 收集非空值
        List<Object> values = new ArrayList<>();
        int nullCount = 0;
        for (Object[] row : sample.rows) {
            Object val = row[colIndex];
            if (val == null) {
                nullCount++;
            } else {
                values.add(val);
            }
        }

        int totalRows = sample.rows.size();
        double nullRate = totalRows == 0 ? 0 : (double) nullCount / totalRows;
        colInfo.put("nullCount", nullCount);
        colInfo.put("nullRate", Math.round(nullRate * 10000) / 10000.0);
        colInfo.put("nonNullCount", values.size());

        // 推断语义类型并计算统计指标
        String semanticType = inferSemanticType(values, sqlType);
        colInfo.put("semanticType", semanticType);
        colInfo.putAll(computeStats(values, semanticType));

        return colInfo;
    }

    /**
     * 推断列的语义类型：NUMERIC / CATEGORICAL / TEMPORAL / BOOLEAN / UNKNOWN
     */
    private String inferSemanticType(List<Object> values, String sqlType) {
        if (values.isEmpty()) {
            return "UNKNOWN";
        }

        String upperSqlType = sqlType == null ? "" : sqlType.toUpperCase();

        // 基于 SQL 类型快速判断
        if (upperSqlType.contains("INT") || upperSqlType.contains("FLOAT") || upperSqlType.contains("DOUBLE")
                || upperSqlType.contains("DECIMAL") || upperSqlType.contains("NUMERIC")) {
            return "NUMERIC";
        }
        if (upperSqlType.contains("DATE") || upperSqlType.contains("TIME") || upperSqlType.contains("TIMESTAMP")) {
            return "TEMPORAL";
        }
        if (upperSqlType.contains("BOOL")) {
            return "BOOLEAN";
        }

        // 基于值推断
        int numericCount = 0;
        int temporalCount = 0;
        int booleanCount = 0;
        int sampleSize = Math.min(values.size(), 100);

        for (int i = 0; i < sampleSize; i++) {
            Object val = values.get(i);
            if (val instanceof Number) {
                numericCount++;
            } else if (val instanceof Timestamp || val instanceof Date || val instanceof LocalDateTime
                    || val instanceof LocalDate) {
                temporalCount++;
            } else if (val instanceof Boolean) {
                booleanCount++;
            } else if (val instanceof String str) {
                if (isNumericString(str)) numericCount++;
                else if (isTemporalString(str)) temporalCount++;
                else if ("true".equalsIgnoreCase(str) || "false".equalsIgnoreCase(str)) booleanCount++;
            }
        }

        int threshold = sampleSize / 2;
        if (numericCount > threshold) return "NUMERIC";
        if (temporalCount > threshold) return "TEMPORAL";
        if (booleanCount > threshold) return "BOOLEAN";
        return "CATEGORICAL";
    }

    /**
     * 根据语义类型计算统计指标
     */
    private Map<String, Object> computeStats(List<Object> values, String semanticType) {
        Map<String, Object> stats = new LinkedHashMap<>();

        switch (semanticType) {
            case "NUMERIC" -> computeNumericStats(values, stats);
            case "CATEGORICAL" -> computeCategoricalStats(values, stats);
            case "TEMPORAL" -> computeTemporalStats(values, stats);
            case "BOOLEAN" -> computeBooleanStats(values, stats);
            default -> {
                stats.put("distinctCount", (long) values.stream().distinct().count());
            }
        }

        return stats;
    }

    /**
     * 数值列统计：min/max/avg/stddev/median/quartiles
     */
    private void computeNumericStats(List<Object> values, Map<String, Object> stats) {
        List<Double> nums = new ArrayList<>();
        for (Object v : values) {
            Double d = toDouble(v);
            if (d != null) nums.add(d);
        }
        if (nums.isEmpty()) {
            stats.put("distinctCount", 0L);
            return;
        }

        nums.sort(Double::compare);
        int n = nums.size();

        stats.put("min", nums.get(0));
        stats.put("max", nums.get(n - 1));
        double sum = nums.stream().mapToDouble(Double::doubleValue).sum();
        double avg = sum / n;
        stats.put("avg", Math.round(avg * 10000) / 10000.0);
        stats.put("sum", Math.round(sum * 100) / 100.0);

        // 标准差
        double variance = nums.stream().mapToDouble(d -> Math.pow(d - avg, 2)).sum() / n;
        stats.put("stddev", Math.round(Math.sqrt(variance) * 10000) / 10000.0);

        // 中位数
        stats.put("median", n % 2 == 0 ? (nums.get(n / 2 - 1) + nums.get(n / 2)) / 2 : nums.get(n / 2));

        // 四分位数
        stats.put("q1", nums.get(n / 4));
        stats.put("q3", nums.get(3 * n / 4));

        // 基数
        stats.put("distinctCount", (long) nums.stream().distinct().count());
    }

    /**
     * 分类列统计：distinct count + top N 值
     */
    private void computeCategoricalStats(List<Object> values, Map<String, Object> stats) {
        stats.put("distinctCount", (long) values.stream().distinct().count());

        // Top N 值频率统计
        Map<String, Integer> freq = new LinkedHashMap<>();
        for (Object v : values) {
            String key = v == null ? "null" : v.toString();
            freq.merge(key, 1, Integer::sum);
        }

        List<Map<String, Object>> topValues = freq.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(CATEGORICAL_TOP_N)
                .map(e -> {
                    Map<String, Object> tv = new LinkedHashMap<>();
                    tv.put("value", e.getKey());
                    tv.put("count", e.getValue());
                    tv.put("ratio", Math.round((double) e.getValue() / values.size() * 10000) / 10000.0);
                    return tv;
                })
                .collect(Collectors.toList());

        stats.put("topValues", topValues);
    }

    /**
     * 时间列统计：min/max/range
     */
    private void computeTemporalStats(List<Object> values, Map<String, Object> stats) {
        stats.put("distinctCount", (long) values.stream().distinct().count());

        List<LocalDateTime> times = new ArrayList<>();
        for (Object v : values) {
            LocalDateTime ldt = toLocalDateTime(v);
            if (ldt != null) times.add(ldt);
        }
        if (times.isEmpty()) return;

        times.sort(Comparator.naturalOrder());
        stats.put("min", times.get(0).toString());
        stats.put("max", times.get(times.size() - 1).toString());
    }

    /**
     * 布尔列统计：true/false 计数
     */
    private void computeBooleanStats(List<Object> values, Map<String, Object> stats) {
        long trueCount = 0;
        long falseCount = 0;
        for (Object v : values) {
            if (v instanceof Boolean b) {
                if (b) trueCount++;
                else falseCount++;
            } else if (v instanceof String s) {
                if ("true".equalsIgnoreCase(s)) trueCount++;
                else if ("false".equalsIgnoreCase(s)) falseCount++;
            }
        }
        stats.put("trueCount", trueCount);
        stats.put("falseCount", falseCount);
        stats.put("distinctCount", 2L);
    }

    /**
     * 数据质量分析：完整性评分 + 低质量列提示
     */
    private Map<String, Object> analyzeQuality(List<Map<String, Object>> columns) {
        Map<String, Object> quality = new LinkedHashMap<>();

        double avgNullRate = columns.stream()
                .mapToDouble(c -> (double) c.get("nullRate"))
                .average()
                .orElse(0);
        double completeness = 1 - avgNullRate;

        quality.put("completeness", Math.round(completeness * 10000) / 10000.0);
        quality.put("avgNullRate", Math.round(avgNullRate * 10000) / 10000.0);

        // 高空值率列（> 30%）
        List<String> highNullColumns = columns.stream()
                .filter(c -> (double) c.get("nullRate") > 0.3)
                .map(c -> c.get("name").toString())
                .collect(Collectors.toList());
        quality.put("highNullColumns", highNullColumns);

        // 低基数列（distinctCount <= 1，可能为常量列）
        List<String> lowCardinalityColumns = columns.stream()
                .filter(c -> {
                    Object dc = c.get("distinctCount");
                    return dc instanceof Long && (long) dc <= 1;
                })
                .map(c -> c.get("name").toString())
                .collect(Collectors.toList());
        quality.put("lowCardinalityColumns", lowCardinalityColumns);

        return quality;
    }

    /**
     * 异常检测：数值列用 IQR 法检测离群点
     */
    private List<Map<String, Object>> detectAnomalies(SampleData sample, List<Map<String, Object>> columns) {
        List<Map<String, Object>> anomalies = new ArrayList<>();

        for (int i = 0; i < columns.size(); i++) {
            Map<String, Object> col = columns.get(i);
            if (!"NUMERIC".equals(col.get("semanticType"))) continue;

            Object q1Obj = col.get("q1");
            Object q3Obj = col.get("q3");
            if (q1Obj == null || q3Obj == null) continue;

            double q1 = ((Number) q1Obj).doubleValue();
            double q3 = ((Number) q3Obj).doubleValue();
            double iqr = q3 - q1;
            double lowerBound = q1 - IQR_FACTOR * iqr;
            double upperBound = q3 + IQR_FACTOR * iqr;

            int outlierCount = 0;
            for (Object[] row : sample.rows) {
                Double d = toDouble(row[i]);
                if (d != null && (d < lowerBound || d > upperBound)) {
                    outlierCount++;
                }
            }

            if (outlierCount > 0) {
                Map<String, Object> anomaly = new LinkedHashMap<>();
                anomaly.put("column", col.get("name"));
                anomaly.put("type", "OUTLIER_IQR");
                anomaly.put("outlierCount", outlierCount);
                anomaly.put("lowerBound", Math.round(lowerBound * 10000) / 10000.0);
                anomaly.put("upperBound", Math.round(upperBound * 10000) / 10000.0);
                anomaly.put("ratio", Math.round((double) outlierCount / sample.rows.size() * 10000) / 10000.0);
                anomalies.add(anomaly);
            }
        }

        return anomalies;
    }

    /**
     * 生成洞察建议
     */
    private List<String> generateRecommendations(List<Map<String, Object>> columns, int rowCount) {
        List<String> recommendations = new ArrayList<>();

        // 样本量建议
        if (rowCount < 100) {
            recommendations.add("样本量较少（" + rowCount + " 行），统计指标可能不够稳定，建议扩大查询范围");
        }

        // 高空值列建议
        long highNullCount = columns.stream()
                .filter(c -> (double) c.get("nullRate") > 0.3)
                .count();
        if (highNullCount > 0) {
            recommendations.add("发现 " + highNullCount + " 个空值率超过 30% 的列，建议检查数据源或补充默认值");
        }

        // 低基数列建议
        long lowCardCount = columns.stream()
                .filter(c -> {
                    Object dc = c.get("distinctCount");
                    return dc instanceof Long && (long) dc <= 1;
                })
                .count();
        if (lowCardCount > 0) {
            recommendations.add("发现 " + lowCardCount + " 个低基数列（唯一值 ≤ 1），可能为常量列，建议确认是否需要保留");
        }

        // 数值列推荐
        long numericCount = columns.stream()
                .filter(c -> "NUMERIC".equals(c.get("semanticType")))
                .count();
        if (numericCount > 0) {
            recommendations.add("数据集包含 " + numericCount + " 个数值列，适合生成趋势/对比/分布类图表");
        }

        // 时间列推荐
        long temporalCount = columns.stream()
                .filter(c -> "TEMPORAL".equals(c.get("semanticType")))
                .count();
        if (temporalCount > 0) {
            recommendations.add("数据集包含 " + temporalCount + " 个时间字段，适合生成时序趋势分析");
        }

        if (recommendations.isEmpty()) {
            recommendations.add("数据质量良好，无明显异常");
        }

        return recommendations;
    }

    // ========== 工具方法 ==========

    private String wrapSelectWithLimit(String sql, int limit) {
        if (sql.toUpperCase().contains("LIMIT ")) {
            return sql;
        }
        return "SELECT * FROM (" + sql + ") AS _insight_sample LIMIT " + limit;
    }

    private Double toDouble(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.doubleValue();
        if (v instanceof String s) {
            try {
                return Double.parseDouble(s);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private LocalDateTime toLocalDateTime(Object v) {
        if (v == null) return null;
        if (v instanceof LocalDateTime ldt) return ldt;
        if (v instanceof Timestamp ts) return ts.toLocalDateTime();
        if (v instanceof Date d) return d.toLocalDate().atStartOfDay();
        if (v instanceof LocalDate ld) return ld.atStartOfDay();
        if (v instanceof String s) {
            try {
                return LocalDateTime.parse(s.replace(' ', 'T'));
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }

    private boolean isNumericString(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private boolean isTemporalString(String s) {
        return s.matches("\\d{4}-\\d{2}-\\d{2}.*") || s.matches("\\d{4}/\\d{2}/\\d{2}.*");
    }

    /**
     * 样本数据内部载体
     */
    private static class SampleData {
        final List<String> columnNames;
        final List<String> columnTypes;
        final List<Object[]> rows;

        SampleData(List<String> columnNames, List<String> columnTypes, List<Object[]> rows) {
            this.columnNames = columnNames;
            this.columnTypes = columnTypes;
            this.rows = rows;
        }
    }

}
