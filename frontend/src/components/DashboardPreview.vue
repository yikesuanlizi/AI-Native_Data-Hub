<template>
  <div class="dashboard-preview">
    <div class="dashboard-grid" :style="gridStyle">
      <div
        v-for="(widget, idx) in layout"
        :key="idx"
        class="widget-card"
        :style="getWidgetStyle(widget)"
      >
        <div class="widget-header">
          <span class="widget-title">{{ widget.title }}</span>
          <span v-if="widget.subtitle" class="widget-subtitle">{{ widget.subtitle }}</span>
        </div>
        <div class="widget-body" :class="widget.type">
          <div v-if="widget.type === 'metric'" class="metric-widget">
            <div class="metric-value" :style="{ color: widget.color || '#0ea5e9' }">
              {{ formatValue(widget.value, widget.unit) }}
            </div>
            <div class="metric-label">{{ widget.label }}</div>
            <div v-if="widget.trend" class="metric-trend" :class="widget.trend > 0 ? 'up' : 'down'">
              <span>{{ widget.trend > 0 ? '↑' : '↓' }} {{ Math.abs(widget.trend) }}%</span>
              <span class="trend-label">较上周</span>
            </div>
          </div>
          <div v-else-if="widget.type === 'bar'" class="chart-widget" :ref="el => setChartRef(el, idx)">
          </div>
          <div v-else-if="widget.type === 'line'" class="chart-widget" :ref="el => setChartRef(el, idx)">
          </div>
          <div v-else-if="widget.type === 'area'" class="chart-widget" :ref="el => setChartRef(el, idx)">
          </div>
          <div v-else-if="widget.type === 'pie'" class="chart-widget" :ref="el => setChartRef(el, idx)">
          </div>
          <div v-else-if="widget.type === 'table'" class="table-widget">
            <el-table :data="widget.data || []" size="small" stripe>
              <el-table-column
                v-for="col in widget.columns || []"
                :key="col.prop"
                :prop="col.prop"
                :label="col.label"
                :width="col.width"
              >
                <template v-if="col.type === 'tag'" #default="{ row }">
                  <el-tag :type="col.tagMap?.[row[col.prop]] || 'info'" size="small">
                    {{ row[col.prop] }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
          </div>
          <div v-else-if="widget.type === 'progress'" class="progress-widget">
            <div v-for="(item, i) in widget.items || []" :key="i" class="progress-item">
              <div class="progress-header">
                <span class="progress-label">{{ item.label }}</span>
                <span class="progress-value">{{ item.value }}%</span>
              </div>
              <el-progress :percentage="item.value" :color="item.color || '#0ea5e9'" :show-text="false" />
            </div>
          </div>
          <div v-else class="empty-widget">
            <el-empty description="暂无数据" :image-size="60" />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'

const props = defineProps<{
  layout: any[]
  columns?: number
}>()

const chartInstances = ref<Map<number, echarts.ECharts>>(new Map())
const gridColumns = computed(() => props.columns || 12)

const gridStyle = computed(() => ({
  gridTemplateColumns: `repeat(${gridColumns.value}, 1fr)`,
  gridAutoRows: 'minmax(120px, auto)',
  gap: '16px'
}))

function getWidgetStyle(widget: any) {
  const w = widget.w || 4
  const h = widget.h || 2
  return {
    gridColumn: `span ${w}`,
    gridRow: `span ${h}`
  }
}

function setChartRef(el: any, idx: number) {
  if (!el) return
  nextTick(() => {
    const widget = props.layout[idx]
    if (!widget || !el.clientWidth || !el.clientHeight) return
    let chart = chartInstances.value.get(idx)
    if (chart) chart.dispose()
    chart = echarts.init(el)
    chartInstances.value.set(idx, chart)
    renderChart(chart, widget)
  })
}

function renderChart(chart: echarts.ECharts, widget: any) {
  let option: any = {}
  const color = widget.color || '#0ea5e9'
  const colors = widget.colors || ['#0ea5e9', '#14b8a6', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899']

  if (widget.type === 'bar') {
    option = {
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
      xAxis: { type: 'category', data: widget.xData || [], axisLabel: { fontSize: 11 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
      series: (widget.series || []).map((s: any, i: number) => ({
        name: s.name,
        type: 'bar',
        data: s.data,
        itemStyle: { color: colors[i % colors.length], borderRadius: [4, 4, 0, 0] },
        barMaxWidth: 30
      }))
    }
  } else if (widget.type === 'line') {
    option = {
      tooltip: { trigger: 'axis' },
      legend: { data: (widget.series || []).map((s: any) => s.name), top: 0, right: 10, itemHeight: 10, textStyle: { fontSize: 11 } },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '18%', containLabel: true },
      xAxis: { type: 'category', data: widget.xData || [], axisLabel: { fontSize: 11 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
      series: (widget.series || []).map((s: any, i: number) => ({
        name: s.name,
        type: 'line',
        data: s.data,
        smooth: true,
        itemStyle: { color: colors[i % colors.length] },
        lineStyle: { width: 2 }
      }))
    }
  } else if (widget.type === 'area') {
    option = {
      tooltip: { trigger: 'axis' },
      grid: { left: '3%', right: '4%', bottom: '3%', top: '10%', containLabel: true },
      xAxis: { type: 'category', data: widget.xData || [], boundaryGap: false, axisLabel: { fontSize: 11 } },
      yAxis: { type: 'value', axisLabel: { fontSize: 11 } },
      series: [{
        type: 'line',
        data: widget.data || [],
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: color + '60' },
            { offset: 1, color: color + '05' }
          ])
        },
        lineStyle: { color, width: 2 },
        itemStyle: { color }
      }]
    }
  } else if (widget.type === 'pie') {
    option = {
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { orient: 'vertical', right: 10, top: 'center', itemHeight: 10, textStyle: { fontSize: 11 } },
      series: [{
        type: 'pie',
        radius: ['45%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        data: (widget.data || []).map((d: any, i: number) => ({
          name: d.name,
          value: d.value,
          itemStyle: { color: colors[i % colors.length] }
        }))
      }]
    }
  }

  chart.setOption(option)
}

function formatValue(val: number, unit?: string) {
  if (val == null) return '-'
  if (val >= 10000) {
    return (val / 10000).toFixed(1) + '万' + (unit || '')
  }
  if (val >= 1000) {
    return val.toLocaleString() + (unit || '')
  }
  return val + (unit || '')
}

function handleResize() {
  chartInstances.value.forEach(chart => {
    chart.resize()
  })
}

onMounted(() => {
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  chartInstances.value.forEach(chart => chart.dispose())
  chartInstances.value.clear()
})

watch(() => props.layout, () => {
  nextTick(() => {
    chartInstances.value.forEach(chart => chart.dispose())
    chartInstances.value.clear()
  })
}, { deep: true })
</script>

<style scoped>
.dashboard-preview {
  width: 100%;
  padding: 8px 0;
}
.dashboard-grid {
  display: grid;
  width: 100%;
}
.widget-card {
  background: #fff;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 120px;
}
.widget-header {
  padding: 10px 14px 6px;
  border-bottom: 1px solid #f3f4f6;
  flex-shrink: 0;
}
.widget-title {
  font-size: 13px;
  font-weight: 600;
  color: #1f2937;
}
.widget-subtitle {
  font-size: 11px;
  color: #9ca3af;
  margin-left: 8px;
}
.widget-body {
  flex: 1;
  padding: 8px 12px;
  overflow: hidden;
}
.chart-widget {
  width: 100%;
  height: 100%;
  min-height: 150px;
}
.metric-widget {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: flex-start;
  height: 100%;
  padding: 4px 0;
}
.metric-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
}
.metric-label {
  font-size: 13px;
  color: #6b7280;
  margin-top: 4px;
}
.metric-trend {
  font-size: 12px;
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.metric-trend.up { color: #10b981; }
.metric-trend.down { color: #ef4444; }
.trend-label { color: #9ca3af; font-size: 11px; }
.table-widget {
  height: 100%;
  overflow: auto;
}
.table-widget :deep(.el-table) {
  font-size: 12px;
}
.progress-widget {
  padding: 4px 0;
}
.progress-item {
  margin-bottom: 10px;
}
.progress-item:last-child {
  margin-bottom: 0;
}
.progress-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 4px;
  font-size: 12px;
}
.progress-label { color: #4b5563; }
.progress-value { color: #6b7280; }
.empty-widget {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}
</style>
