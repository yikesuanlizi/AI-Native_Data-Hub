package com.dataphub.ai.skills;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.dataphub.ai.strategy.AiRouter;
import com.dataphub.bi.entity.BiChart;
import com.dataphub.bi.entity.BiDashboard;
import com.dataphub.bi.entity.BiDashboardChart;
import com.dataphub.bi.service.BiChartService;
import com.dataphub.bi.service.BiDashboardChartService;
import com.dataphub.bi.service.BiDashboardService;
import com.dataphub.bi.service.BiDatasetService;
import com.dataphub.common.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 仪表盘生成与入库服务
 * <p>
 * Phase 5.1 实现：调用 {@link DashboardGenSkill} 生成仪表盘配置 JSON，
 * 解析后持久化到 bi_dashboard / bi_chart / bi_dashboard_chart 三张表。
 * <p>
 * 流程：
 * <ol>
 *   <li>根据 datasetId 查询数据集信息（名称 + schema_json）</li>
 *   <li>调用 AiRouter 路由到 dashboard-gen Skill 生成配置</li>
 *   <li>从 AI 返回内容中提取 JSON 块（```json ... ```）</li>
 *   <li>解析 JSON，创建 BiDashboard（草稿状态）</li>
 *   <li>逐个创建 BiChart，并建立 BiDashboardChart 关联（自动布局）</li>
 * </ol>
 *
 * @author DataHub
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardGenService {

    /** 默认网格布局参数 */
    private static final int GRID_COLS = 12;
    private static final int CHART_WIDTH = 6;
    private static final int CHART_HEIGHT = 4;
    private static final int CHARTS_PER_ROW = 2;

    /** JSON 代码块正则 */
    private static final Pattern JSON_BLOCK_PATTERN =
            Pattern.compile("```json\\s*([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);

    private final AiRouter aiRouter;
    private final BiDatasetService biDatasetService;
    private final BiDashboardService biDashboardService;
    private final BiChartService biChartService;
    private final BiDashboardChartService biDashboardChartService;

    /**
     * 根据数据集 ID 生成仪表盘并入库
     *
     * @param datasetId    数据集 ID
     * @param dashboardName 仪表盘名称（为空时使用数据集名称）
     * @return 创建的仪表盘对象（含 ID）
     */
    @Transactional(rollbackFor = Exception.class)
    public BiDashboard generateAndSave(Long datasetId, String dashboardName) {
        // 1. 查询数据集信息
        var dataset = biDatasetService.getById(datasetId);
        String schemaJson = dataset.getSchemaJson();
        String datasetInfo = buildDatasetInfo(dataset.getDatasetName(), schemaJson);

        // 2. 调用 AI 生成仪表盘配置
        SkillInput input = SkillInput.builder()
                .content(datasetInfo)
                .contextJson("{\"datasetId\": " + datasetId + ", \"datasetName\": \"" + dataset.getDatasetName() + "\"}")
                .build();
        SkillOutput output = aiRouter.route("dashboard-gen", input);

        if (!Boolean.TRUE.equals(output.getSuccess())) {
            throw new BusinessException("AI 生成仪表盘配置失败: " + output.getContent());
        }

        // 3. 从返回内容中提取 JSON
        String configJson = extractJsonBlock(output.getContent());
        if (configJson == null) {
            throw new BusinessException("AI 返回内容中未找到合法 JSON 配置块");
        }

        // 4. 解析 JSON 并入库
        return parseAndPersist(configJson, datasetId, dashboardName, dataset.getDatasetName());
    }

    /**
     * 构建数据集信息描述（供 AI 理解字段结构）
     */
    private String buildDatasetInfo(String datasetName, String schemaJson) {
        StringBuilder sb = new StringBuilder();
        sb.append("数据集名称：").append(datasetName).append("\n");
        if (StringUtils.hasText(schemaJson)) {
            sb.append("字段 Schema：\n").append(schemaJson);
        } else {
            sb.append("字段 Schema：未提供（请根据数据集名称推断可能的字段）");
        }
        return sb.toString();
    }

    /**
     * 从 AI 返回内容中提取 ```json ... ``` 代码块
     *
     * @return JSON 字符串，未找到返回 null
     */
    private String extractJsonBlock(String content) {
        if (content == null || content.isBlank()) {
            return null;
        }
        Matcher matcher = JSON_BLOCK_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        // 如果没有代码块包裹，尝试直接解析整段为 JSON
        String trimmed = content.trim();
        if (JSONUtil.isTypeJSON(trimmed)) {
            return trimmed;
        }
        return null;
    }

    /**
     * 解析配置 JSON 并持久化到数据库
     * <p>
     * 期望 JSON 结构：
     * <pre>
     * {
     *   "dashboard": {
     *     "name": "销售分析仪表盘",
     *     "description": "..."
     *   },
     *   "charts": [
     *     {
     *       "title": "月度销售趋势",
     *       "type": "LINE",
     *       "xAxis": "month",
     *       "yAxis": ["amount"],
     *       "series": [],
     *       "filters": []
     *     }
     *   ]
     * }
     * </pre>
     */
    private BiDashboard parseAndPersist(String configJson, Long datasetId,
                                        String dashboardName, String datasetName) {
        JSONObject config = JSONUtil.parseObj(configJson);

        // 1. 创建 BiDashboard
        JSONObject dashboardCfg = config.getJSONObject("dashboard");
        BiDashboard dashboard = new BiDashboard();
        String name = dashboardName;
        if (dashboardCfg != null && StringUtils.hasText(dashboardCfg.getStr("name"))) {
            name = dashboardCfg.getStr("name");
        }
        if (!StringUtils.hasText(name)) {
            name = datasetName + " - 仪表盘";
        }
        dashboard.setDashboardName(name);
        dashboard.setDashboardCode("DSH_" + System.currentTimeMillis());
        if (dashboardCfg != null && StringUtils.hasText(dashboardCfg.getStr("description"))) {
            dashboard.setDescription(dashboardCfg.getStr("description"));
        }
        dashboard.setStatus(0); // 草稿状态
        dashboard.setLayoutJson(configJson); // 保存完整配置作为布局参考
        biDashboardService.create(dashboard);

        // 2. 解析 charts 数组并逐个创建
        JSONArray chartsArr = config.getJSONArray("charts");
        if (chartsArr == null || chartsArr.isEmpty()) {
            log.warn("AI 生成的仪表盘配置中没有图表: dashboardId={}", dashboard.getId());
            return dashboard;
        }

        List<BiDashboardChart> relations = new ArrayList<>();
        for (int i = 0; i < chartsArr.size(); i++) {
            JSONObject chartCfg = chartsArr.getJSONObject(i);
            BiChart chart = buildChart(chartCfg, datasetId, i);
            biChartService.create(chart);

            // 自动网格布局
            BiDashboardChart relation = buildLayout(dashboard.getId(), chart.getId(), i);
            relations.add(relation);
        }

        // 3. 批量保存图表关联
        if (!relations.isEmpty()) {
            biDashboardChartService.saveLayout(dashboard.getId(), relations);
        }

        log.info("仪表盘生成并入库成功: dashboardId={}, chartCount={}", dashboard.getId(), relations.size());
        return dashboard;
    }

    /**
     * 根据单个图表配置创建 BiChart
     */
    private BiChart buildChart(JSONObject chartCfg, Long datasetId, int index) {
        BiChart chart = new BiChart();
        String title = chartCfg.getStr("title");
        chart.setChartName(StringUtils.hasText(title) ? title : "图表 " + (index + 1));
        chart.setChartCode("CHT_" + System.currentTimeMillis() + "_" + index);
        chart.setDatasetId(datasetId);

        String type = chartCfg.getStr("type");
        if (!StringUtils.hasText(type)) {
            type = "LINE";
        }
        chart.setChartType(type.toUpperCase());

        // configJson 包含 xAxis/yAxis/series/filters 等配置
        chart.setConfigJson(chartCfg.toString());

        // styleJson 默认配置
        JSONObject style = new JSONObject();
        style.set("titleVisible", true);
        style.set("legendVisible", true);
        style.set("tooltipVisible", true);
        chart.setStyleJson(style.toString());

        return chart;
    }

    /**
     * 根据图表索引自动生成网格布局
     * <p>
     * 每行 CHARTS_PER_ROW 个图表，每个图表宽 CHART_WIDTH 高 CHART_HEIGHT
     */
    private BiDashboardChart buildLayout(Long dashboardId, Long chartId, int index) {
        BiDashboardChart relation = new BiDashboardChart();
        relation.setDashboardId(dashboardId);
        relation.setChartId(chartId);

        int row = index / CHARTS_PER_ROW;
        int col = index % CHARTS_PER_ROW;
        relation.setPositionX(col * CHART_WIDTH);
        relation.setPositionY(row * CHART_HEIGHT);
        relation.setWidth(CHART_WIDTH);
        relation.setHeight(CHART_HEIGHT);
        return relation;
    }

}
