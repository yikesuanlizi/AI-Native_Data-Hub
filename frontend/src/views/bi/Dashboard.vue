<template>
  <div class="dashboard-page">
    <div class="page-header">
      <h2 class="page-title">数据仪表盘</h2>
      <p class="page-desc">业务数据可视化分析，多维度洞察业务趋势</p>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索仪表盘"
          clearable
          :prefix-icon="Search"
          style="width: 220px"
        />
        <el-select v-model="refreshInterval" style="width: 130px">
          <el-option label="不自动刷新" value="0" />
          <el-option label="每30秒" value="30" />
          <el-option label="每分钟" value="60" />
          <el-option label="每5分钟" value="300" />
        </el-select>
        <el-button :icon="Refresh" @click="refreshCurrent">刷新</el-button>
      </div>
    </div>

    <div class="category-tabs">
      <div
        v-for="cat in categories"
        :key="cat.key"
        class="category-tab"
        :class="{ active: activeCategory === cat.key }"
        @click="activeCategory = cat.key"
      >
        <el-icon><component :is="cat.icon" /></el-icon>
        <span>{{ cat.name }}</span>
        <span class="tab-count">{{ cat.dashboards.length }}</span>
      </div>
    </div>

    <div v-if="!viewingDashboard" class="dashboard-grid">
      <div
        v-for="item in filteredDashboards"
        :key="item.code"
        class="dashboard-card"
        @click="openDashboard(item.code)"
      >
        <div class="card-cover">
          <div class="cover-icon" :style="{ background: getCatColor(item.category) }">
            <el-icon><component :is="getCatIcon(item.category)" /></el-icon>
          </div>
          <div class="cover-stats">
            <span>{{ item.chartCount || 6 }} 图表</span>
            <span>{{ item.viewCount || 0 }} 查看</span>
          </div>
        </div>
        <div class="card-body">
          <h4 class="card-title">{{ item.name }}</h4>
          <p class="card-desc">{{ item.description }}</p>
          <div class="card-meta">
            <span class="meta-item">
              <el-icon><User /></el-icon>
              {{ item.owner || '系统' }}
            </span>
            <span class="meta-item">
              <el-icon><Clock /></el-icon>
              {{ item.updateTime || '2024-01-15' }}
            </span>
          </div>
        </div>
      </div>

      <el-empty v-if="filteredDashboards.length === 0" description="暂无匹配的仪表盘" />
    </div>

    <div v-else class="dashboard-viewer">
      <div class="viewer-header">
        <div class="viewer-back" @click="closeDashboard">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回列表</span>
        </div>
        <div class="viewer-info">
          <h3 class="viewer-title">{{ currentDashboardInfo?.name }}</h3>
          <p class="viewer-desc">{{ currentDashboardInfo?.description }}</p>
        </div>
        <div class="viewer-actions">
          <el-button :icon="Refresh" @click="refreshCurrent">刷新数据</el-button>
          <el-button type="primary" :icon="Download">导出报表</el-button>
        </div>
      </div>
      <div class="viewer-content" v-loading="loading">
        <DashboardPreview
          v-if="currentLayout.length > 0"
          :layout="currentLayout"
          :columns="12"
          :key="currentDashboard"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import {
  Search, Refresh, Download, ArrowLeft,
  DataAnalysis, TrendCharts, Coin, OfficeBuilding,
  Monitor, Management, User, Clock
} from '@element-plus/icons-vue'
import DashboardPreview from '@/components/DashboardPreview.vue'
import { dashboardLayouts } from '@/mock/dashboardLayouts'

const searchKeyword = ref('')
const activeCategory = ref('sales')
const viewingDashboard = ref(false)
const currentDashboard = ref('sales_overview')
const loading = ref(false)
const refreshInterval = ref('0')
let refreshTimer: number | null = null

const categories = [
  {
    key: 'sales',
    name: '销售分析',
    icon: 'DataAnalysis',
    color: '#0ea5e9',
    dashboards: [
      { code: 'sales_overview', name: '销售数据总览', description: '全面展示销售核心指标与趋势', chartCount: 8, viewCount: 1256, owner: '张三', updateTime: '2024-01-15' },
      { code: 'sales_channel', name: '销售渠道分析', description: '各渠道销售表现对比分析', chartCount: 6, viewCount: 892, owner: '李四', updateTime: '2024-01-14' },
      { code: 'sales_region', name: '区域销售分析', description: '各区域销售数据分布与对比', chartCount: 7, viewCount: 756, owner: '王五', updateTime: '2024-01-13' }
    ]
  },
  {
    key: 'operation',
    name: '运营分析',
    icon: 'TrendCharts',
    color: '#14b8a6',
    dashboards: [
      { code: 'operation_user', name: '用户运营分析', description: '用户增长、活跃与留存分析', chartCount: 9, viewCount: 2341, owner: '赵六', updateTime: '2024-01-15' },
      { code: 'operation_traffic', name: '流量运营分析', description: '网站流量来源与转化分析', chartCount: 7, viewCount: 1567, owner: '钱七', updateTime: '2024-01-14' },
      { code: 'operation_activity', name: '活动运营分析', description: '营销活动效果追踪分析', chartCount: 6, viewCount: 987, owner: '孙八', updateTime: '2024-01-12' }
    ]
  },
  {
    key: 'finance',
    name: '财务分析',
    icon: 'Coin',
    color: '#f59e0b',
    dashboards: [
      { code: 'finance_revenue', name: '营收分析', description: '收入构成与增长趋势分析', chartCount: 7, viewCount: 1823, owner: '周九', updateTime: '2024-01-15' },
      { code: 'finance_cost', name: '成本分析', description: '成本结构与控制分析', chartCount: 6, viewCount: 1234, owner: '吴十', updateTime: '2024-01-14' },
      { code: 'finance_profit', name: '利润分析', description: '利润构成与利润率分析', chartCount: 8, viewCount: 1567, owner: '郑一', updateTime: '2024-01-13' }
    ]
  },
  {
    key: 'data_governance',
    name: '数据治理',
    icon: 'Management',
    color: '#8b5cf6',
    dashboards: [
      { code: 'quality_overview', name: '数据质量总览', description: '数据质量监控与问题分析', chartCount: 8, viewCount: 2134, owner: '王二', updateTime: '2024-01-15' },
      { code: 'quality_rule', name: '质量规则分析', description: '质量规则执行情况统计', chartCount: 6, viewCount: 876, owner: '李三', updateTime: '2024-01-14' },
      { code: 'quality_trend', name: '质量趋势分析', description: '数据质量变化趋势追踪', chartCount: 5, viewCount: 654, owner: '张四', updateTime: '2024-01-13' }
    ]
  },
  {
    key: 'platform',
    name: '平台监控',
    icon: 'Monitor',
    color: '#ef4444',
    dashboards: [
      { code: 'platform_overview', name: '平台运行总览', description: '数据平台整体运行状态', chartCount: 9, viewCount: 3456, owner: '赵五', updateTime: '2024-01-15' },
      { code: 'etl_monitor', name: 'ETL任务监控', description: 'ETL任务执行情况监控', chartCount: 7, viewCount: 2345, owner: '钱六', updateTime: '2024-01-14' },
      { code: 'resource_usage', name: '资源使用分析', description: '计算存储资源使用情况', chartCount: 6, viewCount: 1234, owner: '孙七', updateTime: '2024-01-13' }
    ]
  },
  {
    key: 'asset',
    name: '资产分析',
    icon: 'OfficeBuilding',
    color: '#ec4899',
    dashboards: [
      { code: 'asset_overview', name: '数据资产总览', description: '数据资产整体规模与分布', chartCount: 8, viewCount: 1876, owner: '周八', updateTime: '2024-01-15' },
      { code: 'asset_category', name: '资产分类分析', description: '按业务域分类的资产统计', chartCount: 6, viewCount: 987, owner: '吴九', updateTime: '2024-01-14' },
      { code: 'asset_usage', name: '资产使用分析', description: '数据资产访问与使用情况', chartCount: 7, viewCount: 765, owner: '郑十', updateTime: '2024-01-13' }
    ]
  }
]

const iconMap: Record<string, any> = {
  DataAnalysis,
  TrendCharts,
  Coin,
  OfficeBuilding,
  Monitor,
  Management,
  User,
  Clock
}

const currentCategory = computed(() => {
  return categories.find(c => c.key === activeCategory.value)
})

const filteredDashboards = computed(() => {
  const cat = currentCategory.value
  if (!cat) return []
  const list = cat.dashboards.map(d => ({ ...d, category: cat.key }))
  if (!searchKeyword.value) return list
  const kw = searchKeyword.value.toLowerCase()
  return list.filter(d =>
    d.name.toLowerCase().includes(kw) ||
    d.description.toLowerCase().includes(kw)
  )
})

const currentDashboardInfo = computed(() => {
  for (const cat of categories) {
    const found = cat.dashboards.find(d => d.code === currentDashboard.value)
    if (found) return found
  }
  return null
})

const currentLayout = computed(() => {
  return dashboardLayouts[currentDashboard.value] || []
})

function getCatColor(category: string) {
  const cat = categories.find(c => c.key === category)
  return cat?.color || '#0ea5e9'
}

function getCatIcon(category: string) {
  const cat = categories.find(c => c.key === category)
  return cat?.icon || 'DataAnalysis'
}

function openDashboard(code: string) {
  currentDashboard.value = code
  viewingDashboard.value = true
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 400)
}

function closeDashboard() {
  viewingDashboard.value = false
}

function refreshCurrent() {
  loading.value = true
  setTimeout(() => {
    loading.value = false
  }, 500)
}

function setupRefreshTimer() {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
  const interval = parseInt(refreshInterval.value)
  if (interval > 0 && viewingDashboard.value) {
    refreshTimer = window.setInterval(() => {
      refreshCurrent()
    }, interval * 1000)
  }
}

onMounted(() => {
  setupRefreshTimer()
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style scoped>
.dashboard-page {
  padding: 20px 24px;
  background: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.page-header {
  margin-bottom: 16px;
}

.page-title {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
  color: #1f2937;
}

.page-desc {
  margin: 4px 0 12px;
  font-size: 13px;
  color: #6b7280;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.category-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  background: #fff;
  padding: 10px 12px;
  border-radius: 10px;
  border: 1px solid #e4e7ed;
  overflow-x: auto;
}

.category-tab {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
  font-size: 14px;
  color: #4b5563;
}

.category-tab:hover {
  background: #f3f4f6;
}

.category-tab.active {
  background: #e0f2fe;
  color: #0284c7;
  font-weight: 500;
}

.category-tab .el-icon {
  font-size: 16px;
}

.tab-count {
  background: rgba(0, 0, 0, 0.06);
  padding: 1px 8px;
  border-radius: 10px;
  font-size: 11px;
  margin-left: 2px;
}

.category-tab.active .tab-count {
  background: rgba(14, 165, 233, 0.15);
  color: #0284c7;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.dashboard-card {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
}

.dashboard-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px -8px rgba(0, 0, 0, 0.15);
  border-color: #0ea5e9;
}

.card-cover {
  height: 120px;
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  padding: 16px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  position: relative;
}

.cover-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
}

.cover-stats {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #6b7280;
}

.card-body {
  padding: 16px;
}

.card-title {
  margin: 0 0 6px;
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
}

.card-desc {
  margin: 0 0 12px;
  font-size: 13px;
  color: #6b7280;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  min-height: 39px;
}

.card-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #9ca3af;
  padding-top: 12px;
  border-top: 1px solid #f3f4f6;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.dashboard-viewer {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  overflow: hidden;
}

.viewer-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px 20px;
  border-bottom: 1px solid #f0f2f5;
}

.viewer-back {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #6b7280;
  cursor: pointer;
  font-size: 14px;
  padding: 6px 12px;
  border-radius: 6px;
  transition: all 0.2s;
}

.viewer-back:hover {
  background: #f3f4f6;
  color: #1f2937;
}

.viewer-info {
  flex: 1;
}

.viewer-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #1f2937;
}

.viewer-desc {
  margin: 2px 0 0;
  font-size: 12px;
  color: #9ca3af;
}

.viewer-actions {
  display: flex;
  gap: 8px;
}

.viewer-content {
  padding: 20px;
  min-height: 500px;
}
</style>
