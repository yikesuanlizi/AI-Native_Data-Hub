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
        <el-button
          v-if="aiModeEnabled && appStore.aiEnabled"
          type="success"
          plain
          :icon="MagicStick"
          @click="openAiGenerate"
        >AI 生成仪表盘</el-button>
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

    <div v-if="!viewingDashboard" class="dashboard-grid" v-loading="listLoading">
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

    <!-- AI 生成仪表盘对话框 -->
    <el-dialog
      v-model="aiGenerateVisible"
      title="AI 生成仪表盘"
      width="520px"
      :close-on-click-modal="false"
      append-to-body
    >
      <el-form :model="aiForm" label-width="90px" v-loading="aiGenerateLoading">
        <el-form-item label="数据集" required>
          <el-select
            v-model="aiForm.datasetId"
            placeholder="请选择数据集"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="ds in datasetList"
              :key="ds.id"
              :label="ds.datasetName"
              :value="ds.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="仪表盘名称" required>
          <el-input
            v-model="aiForm.dashboardName"
            placeholder="请输入仪表盘名称"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="aiForm.description"
            type="textarea"
            :rows="4"
            placeholder="描述你想要的仪表盘内容，例如：展示销售额趋势、TOP10 客户、地区分布等"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="aiGenerateVisible = false">取消</el-button>
        <el-button
          type="success"
          plain
          :loading="aiGenerateLoading"
          @click="submitAiGenerate"
        >生成</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  Search, Refresh, Download, ArrowLeft,
  DataAnalysis, TrendCharts, Coin, OfficeBuilding,
  Monitor, Management, User, Clock, MagicStick
} from '@element-plus/icons-vue'
import DashboardPreview from '@/components/DashboardPreview.vue'
import { dashboardLayouts } from '@/mock/dashboardLayouts'
import { pageDashboards, pageDatasets } from '@/api/bi'
import { useAppStore } from '@/stores/app'
import request from '@/api/request'

const appStore = useAppStore()
const aiModeEnabled = computed(() => appStore.aiModeEnabled)

const searchKeyword = ref('')
const activeCategory = ref('sales')
const viewingDashboard = ref(false)
const currentDashboard = ref('')
const loading = ref(false)
const listLoading = ref(false)
const refreshInterval = ref('0')
let refreshTimer: number | null = null

// 仪表盘列表（来自后端 API）
const dashboardList = ref<any[]>([])

// AI 生成仪表盘相关状态
const aiGenerateVisible = ref(false)
const aiGenerateLoading = ref(false)
const datasetList = ref<any[]>([])
const aiForm = reactive({
  datasetId: '' as number | string,
  dashboardName: '',
  description: ''
})

// 分类静态配置
const categoryConfig = [
  { key: 'sales', name: '销售分析', icon: 'DataAnalysis', color: '#0ea5e9' },
  { key: 'operation', name: '运营分析', icon: 'TrendCharts', color: '#14b8a6' },
  { key: 'finance', name: '财务分析', icon: 'Coin', color: '#f59e0b' },
  { key: 'data_governance', name: '数据治理', icon: 'Management', color: '#8b5cf6' },
  { key: 'platform', name: '平台监控', icon: 'Monitor', color: '#ef4444' },
  { key: 'asset', name: '资产分析', icon: 'OfficeBuilding', color: '#ec4899' }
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

// 根据 dashboard_code 推断分类（DB 无 category 字段，前端按编码关键字归类）
function inferCategory(code: string): string {
  const c = (code || '').toLowerCase()
  if (c.includes('sale') || c.includes('customer') || c.includes('revenue')) return 'sales'
  if (c.includes('finance') || c.includes('cost') || c.includes('profit')) return 'finance'
  if (c.includes('quality') || c.includes('governance')) return 'data_governance'
  if (c.includes('platform') || c.includes('etl') || c.includes('resource') || c.includes('ops') || c.includes('sys')) return 'platform'
  if (c.includes('asset') || c.includes('supply') || c.includes('inventory')) return 'asset'
  return 'operation'
}

// 解析 layout_json 中的图表数量
function parseLayoutChartCount(layoutJson: string | null | undefined): number {
  if (!layoutJson) return 0
  try {
    const arr = JSON.parse(layoutJson)
    return Array.isArray(arr) ? arr.length : 0
  } catch {
    return 0
  }
}

// 格式化时间
function formatTime(t: any): string {
  if (!t) return ''
  return String(t).replace('T', ' ').substring(0, 19)
}

// 分类（带仪表盘列表，数据来自后端）
const categories = computed(() => {
  return categoryConfig.map(cfg => ({
    ...cfg,
    dashboards: dashboardList.value
      .filter(d => inferCategory(d.dashboardCode) === cfg.key)
      .map(d => ({
        id: d.id,
        code: d.dashboardCode,
        name: d.dashboardName,
        description: d.description || '',
        chartCount: parseLayoutChartCount(d.layoutJson),
        viewCount: 0,
        owner: '系统',
        updateTime: formatTime(d.updateTime),
        layoutJson: d.layoutJson,
        status: d.status
      }))
  }))
})

const currentCategory = computed(() => {
  return categories.value.find(c => c.key === activeCategory.value)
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
  for (const cat of categories.value) {
    const found = cat.dashboards.find(d => d.code === currentDashboard.value)
    if (found) return found
  }
  return null
})

const currentLayout = computed(() => {
  const info = currentDashboardInfo.value
  // 优先使用后端 layout_json
  if (info && info.layoutJson) {
    try {
      const layout = JSON.parse(info.layoutJson)
      if (Array.isArray(layout) && layout.length > 0) return layout
    } catch {
      // 解析失败，fallback 到 mock
    }
  }
  // fallback 到前端 mock
  return dashboardLayouts[currentDashboard.value] || []
})

function getCatColor(category: string) {
  const cat = categoryConfig.find(c => c.key === category)
  return cat?.color || '#0ea5e9'
}

function getCatIcon(category: string) {
  const cat = categoryConfig.find(c => c.key === category)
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

async function loadDashboards() {
  listLoading.value = true
  try {
    const res: any = await pageDashboards({ pageNum: 1, pageSize: 100, status: 1 })
    dashboardList.value = res?.data?.records || []
  } catch (e) {
    dashboardList.value = []
  } finally {
    listLoading.value = false
  }
}

// 打开 AI 生成对话框
async function openAiGenerate() {
  aiForm.datasetId = ''
  aiForm.dashboardName = ''
  aiForm.description = ''
  aiGenerateVisible.value = true
  // 加载数据集列表
  try {
    const res: any = await pageDatasets({ pageNum: 1, pageSize: 200 })
    datasetList.value = res?.data?.records || res?.data || []
  } catch (e) {
    datasetList.value = []
  }
}

// 提交 AI 生成仪表盘
async function submitAiGenerate() {
  if (!aiForm.datasetId) {
    ElMessage.warning('请选择数据集')
    return
  }
  if (!aiForm.dashboardName.trim()) {
    ElMessage.warning('请输入仪表盘名称')
    return
  }
  aiGenerateLoading.value = true
  try {
    await request.post('/api/ai/dashboard/generate', {
      datasetId: aiForm.datasetId,
      dashboardName: aiForm.dashboardName.trim()
    })
    ElMessage.success('AI 仪表盘生成成功')
    aiGenerateVisible.value = false
    await loadDashboards()
  } catch (e) {
    // 错误已由请求拦截器统一提示
  } finally {
    aiGenerateLoading.value = false
  }
}

async function refreshCurrent() {
  if (viewingDashboard.value) {
    loading.value = true
    await loadDashboards()
    loading.value = false
  } else {
    await loadDashboards()
  }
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
  loadDashboards()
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
