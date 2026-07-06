<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">日志中心</h2>
      <div class="header-actions">
        <el-button type="warning" :icon="Refresh" :loading="reindexLoading" @click="handleReindex">
          重建 ES 索引
        </el-button>
        <el-button type="success" :icon="Download" :loading="exportLoading" @click="handleExport">
          导出 Excel
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stat-cards">
      <el-card shadow="hover">
        <div class="stat-label">总记录数</div>
        <div class="stat-value">{{ statistics.totalCount || 0 }}</div>
      </el-card>
      <el-card shadow="hover">
        <div class="stat-label">今日</div>
        <div class="stat-value" style="color: var(--el-color-primary)">
          {{ statistics.todayCount || 0 }}
        </div>
      </el-card>
      <el-card shadow="hover">
        <div class="stat-label">错误数</div>
        <div class="stat-value" style="color: var(--el-color-danger)">
          {{ statistics.errorCount || 0 }}
        </div>
      </el-card>
      <el-card shadow="hover">
        <div class="stat-label">平均耗时</div>
        <div class="stat-value" style="color: var(--el-color-success)">
          {{ statistics.avgDuration || 0 }} ms
        </div>
      </el-card>
    </div>

    <!-- ES 状态提示 -->
    <el-alert
      v-if="esStatus"
      :title="`ES 索引状态: ${esStatus.indexName || '-'} | 文档数: ${esStatus.docCount ?? '-'} | 状态: ${esStatus.health || '-'}`"
      :type="esStatus.health === 'green' ? 'success' : 'warning'"
      :closable="false"
      style="margin-bottom: 12px"
    />

    <div class="card-wrapper">
      <!-- 查询条件 -->
      <div class="filter-bar">
        <el-input
          v-model="query.keyword"
          placeholder="关键词搜索"
          clearable
          :prefix-icon="Search"
          style="width: 200px"
          @keyup.enter="fetchLogs"
        />
        <el-select v-model="query.logType" placeholder="日志类型" clearable style="width: 140px">
          <el-option label="操作日志" value="operation" />
          <el-option label="登录日志" value="login" />
          <el-option label="系统日志" value="system" />
          <el-option label="错误日志" value="error" />
          <el-option label="接口日志" value="api" />
        </el-select>
        <el-input
          v-model="query.module"
          placeholder="模块名"
          clearable
          style="width: 160px"
          @keyup.enter="fetchLogs"
        />
        <el-input
          v-model="query.username"
          placeholder="用户名"
          clearable
          style="width: 140px"
          @keyup.enter="fetchLogs"
        />
        <el-date-picker
          v-model="query.timeRange"
          type="datetimerange"
          range-separator="至"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          value-format="YYYY-MM-DD HH:mm:ss"
          style="width: 360px"
        />
        <el-button type="primary" :icon="Search" @click="fetchLogs">搜索</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
      </div>

      <!-- 日志表格 -->
      <el-table
        :data="logList"
        v-loading="logLoading"
        stripe
        row-key="id"
        @row-click="handleRowClick"
      >
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="log-detail-expand">
              <el-descriptions :column="2" border size="small">
                <el-descriptions-item label="请求参数" :span="2">
                  <pre class="json-content">{{ formatJson(row.requestParams) }}</pre>
                </el-descriptions-item>
                <el-descriptions-item label="响应数据" :span="2">
                  <pre class="json-content">{{ formatJson(row.responseData) }}</pre>
                </el-descriptions-item>
                <el-descriptions-item label="错误信息" :span="2" v-if="row.errorMessage">
                  <pre class="json-content error">{{ row.errorMessage }}</pre>
                </el-descriptions-item>
                <el-descriptions-item label="User-Agent" :span="2">
                  {{ row.userAgent || '—' }}
                </el-descriptions-item>
                <el-descriptions-item label="请求 ID">{{ row.traceId || '—' }}</el-descriptions-item>
                <el-descriptions-item label="租户">{{ row.tenantName || '—' }}</el-descriptions-item>
              </el-descriptions>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="logType" label="日志类型" width="110">
          <template #default="{ row }">
            <el-tag :type="getLogTypeColor(row.logType)" size="small">
              {{ getLogTypeLabel(row.logType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="operation" label="操作" min-width="160" show-overflow-tooltip />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="requestMethod" label="方法" width="80">
          <template #default="{ row }">
            <el-tag :type="getMethodColor(row.requestMethod)" size="small" effect="plain">
              {{ row.requestMethod || '—' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestUrl" label="URL" min-width="220" show-overflow-tooltip />
        <el-table-column prop="statusCode" label="状态码" width="90">
          <template #default="{ row }">
            <el-tag
              :type="getStatusCodeColor(row.statusCode)"
              size="small"
              effect="plain"
            >
              {{ row.statusCode || '—' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="duration" label="耗时" width="100">
          <template #default="{ row }">
            <span :style="{ color: getDurationColor(row.duration) }">
              {{ row.duration || 0 }} ms
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP" width="130" />
        <el-table-column prop="createTime" label="时间" width="180" />
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="query.pageNum"
          v-model:page-size="query.pageSize"
          :total="total"
          :page-sizes="[20, 50, 100, 200]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchLogs"
          @current-change="fetchLogs"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import {
  searchLogs,
  exportLogs,
  reindexEs,
  getLogStatistics,
  getLogStatus
} from '@/api/log'

const logLoading = ref(false)
const logList = ref<any[]>([])
const total = ref(0)
const exportLoading = ref(false)
const reindexLoading = ref(false)
const statistics = ref<any>({})
const esStatus = ref<any>(null)

const query = reactive({
  pageNum: 1,
  pageSize: 20,
  keyword: '',
  logType: '',
  module: '',
  username: '',
  timeRange: [] as string[]
})

async function fetchLogs() {
  logLoading.value = true
  try {
    const params: any = {
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      keyword: query.keyword,
      logType: query.logType,
      module: query.module,
      username: query.username,
      startTime: query.timeRange?.[0] || '',
      endTime: query.timeRange?.[1] || ''
    }
    const res: any = await searchLogs(params)
    if (res.code === 200 && res.data) {
      logList.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally {
    logLoading.value = false
  }
}

function resetQuery() {
  query.keyword = ''
  query.logType = ''
  query.module = ''
  query.username = ''
  query.timeRange = []
  query.pageNum = 1
  fetchLogs()
}

async function fetchStatistics() {
  try {
    const res: any = await getLogStatistics()
    if (res.code === 200 && res.data) {
      statistics.value = res.data
    }
  } catch (e) {
    // handled by interceptor
  }
}

async function fetchEsStatus() {
  try {
    const res: any = await getLogStatus()
    if (res.code === 200 && res.data) {
      esStatus.value = res.data
    }
  } catch (e) {
    // handled by interceptor
  }
}

async function handleExport() {
  try {
    exportLoading.value = true
    const params: any = {
      keyword: query.keyword,
      logType: query.logType,
      module: query.module,
      username: query.username,
      startTime: query.timeRange?.[0] || '',
      endTime: query.timeRange?.[1] || ''
    }
    const res: any = await exportLogs(params)
    if (res.code === 200 && res.data) {
      // 后端返回导出文件 URL 或 base64
      const url = res.data.url || res.data
      if (typeof url === 'string' && url.startsWith('http')) {
        window.open(url, '_blank')
      } else {
        ElMessage.success('导出任务已创建，请稍后下载')
      }
    } else if (res instanceof Blob) {
      // 直接二进制下载
      downloadBlob(res)
    }
  } catch (e) {
    // handled by interceptor
  } finally {
    exportLoading.value = false
  }
}

function downloadBlob(blob: Blob) {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `logs_${Date.now()}.xlsx`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}

async function handleReindex() {
  try {
    await ElMessageBox.confirm(
      '重建 ES 索引会消耗一定时间，期间日志查询可能受到影响。确定继续吗？',
      '重建 ES 索引',
      {
        type: 'warning',
        confirmButtonText: '重建',
        cancelButtonText: '取消'
      }
    )
    reindexLoading.value = true
    const res: any = await reindexEs()
    if (res.code === 200) {
      ElMessage.success('索引重建任务已提交')
      fetchEsStatus()
      fetchStatistics()
    }
  } catch {
    // cancelled
  } finally {
    reindexLoading.value = false
  }
}

function handleRowClick(row: any, _column: any, event: Event) {
  // 行点击展开：通过 ref 调用 toggleRowExpansion，简单实现是依赖 type=expand 即可点击展开图标
  // 这里仅作为占位，type=expand 已自带展开图标
}

function getLogTypeLabel(type: string) {
  const map: Record<string, string> = {
    operation: '操作',
    login: '登录',
    system: '系统',
    error: '错误',
    api: '接口'
  }
  return map[type] || type
}

function getLogTypeColor(type: string) {
  const map: Record<string, string> = {
    operation: 'primary',
    login: 'success',
    system: 'info',
    error: 'danger',
    api: 'warning'
  }
  return map[type] || ''
}

function getMethodColor(method: string) {
  const map: Record<string, string> = {
    GET: 'info',
    POST: 'success',
    PUT: 'warning',
    DELETE: 'danger',
    PATCH: 'primary'
  }
  return map[method] || ''
}

function getStatusCodeColor(code: number) {
  if (!code) return 'info'
  if (code >= 200 && code < 300) return 'success'
  if (code >= 300 && code < 400) return 'info'
  if (code >= 400 && code < 500) return 'warning'
  if (code >= 500) return 'danger'
  return ''
}

function getDurationColor(duration: number) {
  if (!duration) return ''
  if (duration < 200) return 'var(--el-color-success)'
  if (duration < 1000) return 'var(--el-color-primary)'
  if (duration < 3000) return 'var(--el-color-warning)'
  return 'var(--el-color-danger)'
}

function formatJson(value: any) {
  if (!value) return '—'
  if (typeof value === 'string') {
    try {
      return JSON.stringify(JSON.parse(value), null, 2)
    } catch (e) {
      return value
    }
  }
  try {
    return JSON.stringify(value, null, 2)
  } catch (e) {
    return String(value)
  }
}

onMounted(() => {
  fetchLogs()
  fetchStatistics()
  fetchEsStatus()
})
</script>

<style scoped>
.header-actions {
  display: flex;
  gap: 8px;
}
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
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}
.log-detail-expand {
  padding: 12px 24px;
  background: #fafafa;
}
.json-content {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 8px 12px;
  border-radius: 4px;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
  max-height: 240px;
  overflow: auto;
}
.json-content.error {
  color: #ff6b6b;
}
</style>
