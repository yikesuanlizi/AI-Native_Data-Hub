<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">AI 监控</h2>
      <el-button :icon="Refresh" @click="handleRefresh">刷新</el-button>
    </div>

    <!-- 顶部统计卡片 -->
    <div class="stat-cards">
      <el-card shadow="hover">
        <div class="stat-label">总调用次数</div>
        <div class="stat-value">{{ statistics.totalCalls || 0 }}</div>
        <div class="stat-sub">今日 {{ statistics.todayCalls || 0 }} 次</div>
      </el-card>
      <el-card shadow="hover">
        <div class="stat-label">总 Token 数</div>
        <div class="stat-value" style="color: var(--el-color-primary)">
          {{ formatNumber(statistics.totalTokens) }}
        </div>
        <div class="stat-sub">
          Prompt: {{ formatNumber(statistics.promptTokens) }} / Completion: {{ formatNumber(statistics.completionTokens) }}
        </div>
      </el-card>
      <el-card shadow="hover">
        <div class="stat-label">总费用</div>
        <div class="stat-value" style="color: var(--el-color-warning)">
          ¥ {{ formatMoney(statistics.totalCost) }}
        </div>
        <div class="stat-sub">今日 ¥ {{ formatMoney(statistics.todayCost) }}</div>
      </el-card>
      <el-card shadow="hover">
        <div class="stat-label">失败率</div>
        <div class="stat-value" :style="{ color: getFailRateColor(statistics.failRate) }">
          {{ statistics.failRate ?? 0 }}%
        </div>
        <div class="stat-sub">失败 {{ statistics.failCount || 0 }} 次</div>
      </el-card>
    </div>

    <div class="card-wrapper">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 调用记录 -->
        <el-tab-pane label="调用记录" name="call">
          <div class="filter-bar">
            <el-input
              v-model="callQuery.keyword"
              placeholder="搜索 Skill / 用户"
              clearable
              :prefix-icon="Search"
              style="width: 200px"
              @keyup.enter="fetchCalls"
            />
            <el-select v-model="callQuery.model" placeholder="模型" clearable style="width: 160px">
              <el-option label="GPT-4" value="gpt-4" />
              <el-option label="GPT-3.5" value="gpt-3.5-turbo" />
              <el-option label="Claude" value="claude-3-opus" />
              <el-option label="GLM" value="glm-4" />
              <el-option label="通义千问" value="qwen-max" />
            </el-select>
            <el-select v-model="callQuery.status" placeholder="状态" clearable style="width: 120px">
              <el-option label="成功" :value="1" />
              <el-option label="失败" :value="0" />
            </el-select>
            <el-date-picker
              v-model="callQuery.dateRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              style="width: 360px"
            />
            <el-button type="primary" :icon="Search" @click="fetchCalls">查询</el-button>
            <el-button :icon="Refresh" @click="resetCallQuery">重置</el-button>
          </div>

          <el-table :data="callList" v-loading="callLoading" stripe>
            <el-table-column prop="createTime" label="时间" width="180" />
            <el-table-column prop="model" label="模型" width="160">
              <template #default="{ row }">
                <el-tag size="small" effect="plain">{{ row.model }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="skillName" label="Skill" min-width="160" show-overflow-tooltip />
            <el-table-column prop="username" label="用户" width="120" />
            <el-table-column prop="promptTokens" label="Prompt Tokens" width="130" />
            <el-table-column prop="completionTokens" label="Completion Tokens" width="140" />
            <el-table-column prop="totalTokens" label="总 Tokens" width="110">
              <template #default="{ row }">
                <span style="font-weight: 600">{{ row.totalTokens || 0 }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="cost" label="费用" width="100">
              <template #default="{ row }">
                ¥ {{ formatMoney(row.cost) }}
              </template>
            </el-table-column>
            <el-table-column prop="duration" label="耗时" width="100">
              <template #default="{ row }">
                <span :style="{ color: getDurationColor(row.duration) }">
                  {{ row.duration || 0 }} ms
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                  {{ row.status === 1 ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="callQuery.pageNum"
              v-model:page-size="callQuery.pageSize"
              :total="callTotal"
              :page-sizes="[20, 50, 100, 200]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchCalls"
              @current-change="fetchCalls"
            />
          </div>
        </el-tab-pane>

        <!-- 成本报表 -->
        <el-tab-pane label="成本报表" name="cost">
          <div class="filter-bar">
            <el-select v-model="costQuery.dimension" placeholder="统计维度" style="width: 160px">
              <el-option label="按天" value="day" />
              <el-option label="按模型" value="model" />
              <el-option label="按 Skill" value="skill" />
              <el-option label="按用户" value="user" />
            </el-select>
            <el-date-picker
              v-model="costQuery.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 240px"
            />
            <el-button type="primary" :icon="Search" @click="fetchCostReport">查询</el-button>
          </div>

          <el-table :data="costList" v-loading="costLoading" stripe>
            <el-table-column prop="dimension" label="维度" min-width="160" />
            <el-table-column prop="callCount" label="调用次数" width="120" />
            <el-table-column prop="totalTokens" label="总 Tokens" width="140">
              <template #default="{ row }">
                {{ formatNumber(row.totalTokens) }}
              </template>
            </el-table-column>
            <el-table-column prop="promptTokens" label="Prompt Tokens" width="140">
              <template #default="{ row }">
                {{ formatNumber(row.promptTokens) }}
              </template>
            </el-table-column>
            <el-table-column prop="completionTokens" label="Completion Tokens" width="160">
              <template #default="{ row }">
                {{ formatNumber(row.completionTokens) }}
              </template>
            </el-table-column>
            <el-table-column prop="totalCost" label="总费用" width="140">
              <template #default="{ row }">
                <span style="color: var(--el-color-warning); font-weight: 600">
                  ¥ {{ formatMoney(row.totalCost) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="avgCost" label="平均单次费用" width="140">
              <template #default="{ row }">
                ¥ {{ formatMoney(row.avgCost) }}
              </template>
            </el-table-column>
            <el-table-column prop="avgDuration" label="平均耗时" width="120">
              <template #default="{ row }">
                {{ row.avgDuration || 0 }} ms
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 调用详情 -->
    <el-dialog v-model="detailVisible" title="调用详情" width="800px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="调用 ID">{{ callDetail.id }}</el-descriptions-item>
        <el-descriptions-item label="时间">{{ callDetail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="模型">{{ callDetail.model }}</el-descriptions-item>
        <el-descriptions-item label="Skill">{{ callDetail.skillName }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ callDetail.username }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="callDetail.status === 1 ? 'success' : 'danger'" size="small">
            {{ callDetail.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="Prompt Tokens">{{ callDetail.promptTokens }}</el-descriptions-item>
        <el-descriptions-item label="Completion Tokens">{{ callDetail.completionTokens }}</el-descriptions-item>
        <el-descriptions-item label="总 Tokens">{{ callDetail.totalTokens }}</el-descriptions-item>
        <el-descriptions-item label="费用">¥ {{ formatMoney(callDetail.cost) }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ callDetail.duration }} ms</el-descriptions-item>
        <el-descriptions-item label="IP">{{ callDetail.ip || '—' }}</el-descriptions-item>
      </el-descriptions>
      <div class="detail-section-title">请求内容</div>
      <pre class="detail-content">{{ callDetail.prompt || callDetail.request || '（无）' }}</pre>
      <div v-if="callDetail.response" class="detail-section-title">响应内容</div>
      <pre v-if="callDetail.response" class="detail-content">{{ callDetail.response }}</pre>
      <div v-if="callDetail.errorMessage" class="detail-section-title">错误信息</div>
      <pre v-if="callDetail.errorMessage" class="detail-content error">{{ callDetail.errorMessage }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { pageAiCalls, getCostStatistics } from '@/api/monitor'

const activeTab = ref<'call' | 'cost'>('call')

// ============ 统计 ============
const statistics = ref<any>({})

async function fetchStatistics() {
  try {
    const res: any = await getCostStatistics({ dimension: 'summary' })
    if (res.code === 200 && res.data) {
      statistics.value = res.data
    }
  } catch (e) {
    // handled by interceptor
  }
}

function handleRefresh() {
  fetchStatistics()
  if (activeTab.value === 'call') {
    fetchCalls()
  } else {
    fetchCostReport()
  }
  ElMessage.success('已刷新')
}

// ============ 调用记录 ============
const callLoading = ref(false)
const callList = ref<any[]>([])
const callTotal = ref(0)

const callQuery = reactive({
  pageNum: 1,
  pageSize: 20,
  keyword: '',
  model: '',
  status: '' as number | string,
  dateRange: [] as string[]
})

async function fetchCalls() {
  callLoading.value = true
  try {
    const params: any = {
      pageNum: callQuery.pageNum,
      pageSize: callQuery.pageSize,
      keyword: callQuery.keyword,
      model: callQuery.model,
      status: callQuery.status,
      startTime: callQuery.dateRange?.[0] || '',
      endTime: callQuery.dateRange?.[1] || ''
    }
    const res: any = await pageAiCalls(params)
    if (res.code === 200 && res.data) {
      callList.value = res.data.records || []
      callTotal.value = res.data.total || 0
    }
  } finally {
    callLoading.value = false
  }
}

function resetCallQuery() {
  callQuery.keyword = ''
  callQuery.model = ''
  callQuery.status = ''
  callQuery.dateRange = []
  callQuery.pageNum = 1
  fetchCalls()
}

// 详情
const detailVisible = ref(false)
const callDetail = ref<any>({})

function handleViewDetail(row: any) {
  callDetail.value = row
  detailVisible.value = true
}

// ============ 成本报表 ============
const costLoading = ref(false)
const costList = ref<any[]>([])

const costQuery = reactive({
  dimension: 'day',
  dateRange: [] as string[]
})

async function fetchCostReport() {
  costLoading.value = true
  try {
    const params: any = {
      dimension: costQuery.dimension,
      startDate: costQuery.dateRange?.[0] || '',
      endDate: costQuery.dateRange?.[1] || ''
    }
    const res: any = await getCostStatistics(params)
    if (res.code === 200 && res.data) {
      const data = res.data
      costList.value = Array.isArray(data) ? data : (data.records || data.list || [])
    }
  } finally {
    costLoading.value = false
  }
}

function handleTabChange(name: any) {
  if (name === 'cost' && costList.value.length === 0) {
    fetchCostReport()
  }
}

// 工具函数
function formatNumber(n: number) {
  if (n === null || n === undefined) return '0'
  return Number(n).toLocaleString('en-US')
}

function formatMoney(n: number) {
  if (n === null || n === undefined) return '0.0000'
  return Number(n).toFixed(4)
}

function getFailRateColor(rate: number) {
  if (!rate) return 'var(--el-color-success)'
  if (rate < 1) return 'var(--el-color-success)'
  if (rate < 5) return 'var(--el-color-warning)'
  return 'var(--el-color-danger)'
}

function getDurationColor(duration: number) {
  if (!duration) return ''
  if (duration < 1000) return 'var(--el-color-success)'
  if (duration < 5000) return 'var(--el-color-primary)'
  if (duration < 10000) return 'var(--el-color-warning)'
  return 'var(--el-color-danger)'
}

onMounted(() => {
  fetchStatistics()
  fetchCalls()
})
</script>

<style scoped>
.stat-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}
.stat-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-bottom: 8px;
}
.stat-value {
  font-size: 26px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}
.stat-sub {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}
.detail-section-title {
  font-size: 14px;
  font-weight: 600;
  margin: 16px 0 8px;
}
.detail-content {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 12px;
  border-radius: 4px;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
  max-height: 240px;
  overflow: auto;
}
.detail-content.error {
  color: #ff6b6b;
}
</style>
