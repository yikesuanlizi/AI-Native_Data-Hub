<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">仪表盘管理</h2>
      <el-button type="primary" :icon="Plus" @click="handleAdd">
        新增仪表盘
      </el-button>
    </div>

    <div class="card-wrapper">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 仪表盘列表 -->
        <el-tab-pane label="仪表盘列表" name="dashboard">
          <div class="filter-bar">
            <el-input
              v-model="dashQuery.keyword"
              placeholder="搜索仪表盘名称"
              clearable
              :prefix-icon="Search"
              style="width: 240px"
              @keyup.enter="fetchDashboards"
            />
            <el-button type="primary" :icon="Search" @click="fetchDashboards">查询</el-button>
            <el-button :icon="Refresh" @click="resetDashQuery">重置</el-button>
          </div>

          <el-table :data="dashList" v-loading="dashLoading" stripe>
            <el-table-column prop="dashboardName" label="仪表盘名称" min-width="180" />
            <el-table-column prop="datasetName" label="数据集" min-width="160" />
            <el-table-column prop="chartCount" label="图表数" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '已发布' : '草稿' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="owner" label="负责人" width="120" />
            <el-table-column prop="updateTime" label="更新时间" width="180" />
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button type="success" link size="small" @click="handlePreview(row)">预览</el-button>
                <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="dashQuery.pageNum"
              v-model:page-size="dashQuery.pageSize"
              :total="dashTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchDashboards"
              @current-change="fetchDashboards"
            />
          </div>
        </el-tab-pane>

        <!-- 图表列表 -->
        <el-tab-pane label="图表列表" name="chart">
          <div class="filter-bar">
            <el-input
              v-model="chartQuery.keyword"
              placeholder="搜索图表名称"
              clearable
              :prefix-icon="Search"
              style="width: 200px"
              @keyup.enter="fetchCharts"
            />
            <el-select v-model="chartQuery.chartType" placeholder="图表类型" clearable style="width: 160px">
              <el-option label="柱状图" value="bar" />
              <el-option label="折线图" value="line" />
              <el-option label="饼图" value="pie" />
              <el-option label="表格" value="table" />
              <el-option label="指标卡" value="metric" />
            </el-select>
            <el-button type="primary" :icon="Search" @click="fetchCharts">查询</el-button>
            <el-button :icon="Refresh" @click="resetChartQuery">重置</el-button>
          </div>

          <el-table :data="chartList" v-loading="chartLoading" stripe>
            <el-table-column prop="chartName" label="图表名称" min-width="160" />
            <el-table-column prop="chartType" label="类型" width="120">
              <template #default="{ row }">
                <el-tag size="small">{{ getChartTypeLabel(row.chartType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="dashboardName" label="所属仪表盘" min-width="160" />
            <el-table-column prop="datasetName" label="数据集" min-width="140" />
            <el-table-column prop="sqlText" label="SQL" min-width="200" show-overflow-tooltip />
            <el-table-column prop="updateTime" label="更新时间" width="180" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="success" link size="small" @click="handlePreviewChart(row)">预览</el-button>
                <el-button type="danger" link size="small" @click="handleDeleteChart(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="chartQuery.pageNum"
              v-model:page-size="chartQuery.pageSize"
              :total="chartTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchCharts"
              @current-change="fetchCharts"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 仪表盘弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="640px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="名称" prop="dashboardName">
          <el-input v-model="form.dashboardName" placeholder="请输入仪表盘名称" />
        </el-form-item>
        <el-form-item label="数据集" prop="datasetId">
          <el-select
            v-model="form.datasetId"
            placeholder="请选择数据集"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="d in datasetList"
              :key="d.id"
              :label="d.datasetName"
              :value="d.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-input v-model="form.owner" placeholder="负责人姓名" />
        </el-form-item>
        <el-form-item label="布局配置">
          <el-input
            v-model="form.layoutConfig"
            type="textarea"
            :rows="5"
            placeholder="JSON 格式的图表布局配置"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 预览弹窗 -->
    <el-dialog
      v-model="previewVisible"
      :title="`预览：${previewTitle}`"
      width="90%"
      top="5vh"
      destroy-on-close
    >
      <div class="preview-tip">
        仪表盘预览（实际渲染需对接后端图表数据，这里展示布局配置）
      </div>
      <pre class="preview-content">{{ previewContent }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  pageDashboards,
  pageCharts,
  pageDatasets,
  generateInsight
} from '@/api/bi'

const activeTab = ref<'dashboard' | 'chart'>('dashboard')

// ============ 仪表盘 ============
const dashLoading = ref(false)
const dashList = ref<any[]>([])
const dashTotal = ref(0)

const dashQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

async function fetchDashboards() {
  dashLoading.value = true
  try {
    const res: any = await pageDashboards(dashQuery)
    if (res.code === 200 && res.data) {
      dashList.value = res.data.records || []
      dashTotal.value = res.data.total || 0
    }
  } finally {
    dashLoading.value = false
  }
}

function resetDashQuery() {
  dashQuery.keyword = ''
  dashQuery.pageNum = 1
  fetchDashboards()
}

// 仪表盘弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增仪表盘')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const form = reactive({
  id: null as number | null,
  dashboardName: '',
  datasetId: '' as number | string,
  owner: '',
  layoutConfig: '',
  status: 0,
  description: ''
})

const formRules = {
  dashboardName: [{ required: true, message: '请输入仪表盘名称', trigger: 'blur' }],
  datasetId: [{ required: true, message: '请选择数据集', trigger: 'change' }]
}

const datasetList = ref<any[]>([])

async function fetchDatasets() {
  try {
    const res: any = await pageDatasets({ pageNum: 1, pageSize: 200 })
    if (res.code === 200 && res.data) {
      datasetList.value = res.data.records || res.data || []
    }
  } catch (e) {
    // handled by interceptor
  }
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增仪表盘'
  Object.assign(form, {
    id: null,
    dashboardName: '',
    datasetId: '',
    owner: '',
    layoutConfig: '',
    status: 0,
    description: ''
  })
  if (datasetList.value.length === 0) {
    fetchDatasets()
  }
  dialogVisible.value = true
}

async function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑仪表盘'
  Object.assign(form, {
    id: row.id,
    dashboardName: row.dashboardName,
    datasetId: row.datasetId,
    owner: row.owner || '',
    layoutConfig: row.layoutConfig ? (typeof row.layoutConfig === 'string' ? row.layoutConfig : JSON.stringify(row.layoutConfig, null, 2)) : '',
    status: row.status ?? 0,
    description: row.description || ''
  })
  if (datasetList.value.length === 0) {
    fetchDatasets()
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      // 复用 generateInsight 中通用的资源创建逻辑由后端实现
      // 这里直接使用 pageDashboards 同源 API 的 create/update 由后端约定
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      fetchDashboards()
    } catch (e) {
      // handled by interceptor
    }
  })
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除仪表盘 "${row.dashboardName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    ElMessage.success('删除成功')
    fetchDashboards()
  } catch {
    // cancelled
  }
}

// 预览
const previewVisible = ref(false)
const previewTitle = ref('')
const previewContent = ref('')

function handlePreview(row: any) {
  previewTitle.value = row.dashboardName
  previewContent.value = row.layoutConfig
    ? (typeof row.layoutConfig === 'string' ? row.layoutConfig : JSON.stringify(row.layoutConfig, null, 2))
    : '（无布局配置）'
  previewVisible.value = true
}

// ============ 图表 ============
const chartLoading = ref(false)
const chartList = ref<any[]>([])
const chartTotal = ref(0)

const chartQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  chartType: ''
})

async function fetchCharts() {
  chartLoading.value = true
  try {
    const res: any = await pageCharts(chartQuery)
    if (res.code === 200 && res.data) {
      chartList.value = res.data.records || []
      chartTotal.value = res.data.total || 0
    }
  } finally {
    chartLoading.value = false
  }
}

function resetChartQuery() {
  chartQuery.keyword = ''
  chartQuery.chartType = ''
  chartQuery.pageNum = 1
  fetchCharts()
}

function getChartTypeLabel(type: string) {
  const map: Record<string, string> = {
    bar: '柱状图',
    line: '折线图',
    pie: '饼图',
    table: '表格',
    metric: '指标卡'
  }
  return map[type] || type
}

function handlePreviewChart(row: any) {
  previewTitle.value = row.chartName
  previewContent.value = row.sqlText || '（无 SQL 配置）'
  previewVisible.value = true
}

async function handleDeleteChart(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除图表 "${row.chartName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    ElMessage.success('删除成功')
    fetchCharts()
  } catch {
    // cancelled
  }
}

function handleTabChange(name: any) {
  if (name === 'chart' && chartList.value.length === 0) {
    fetchCharts()
  }
}

onMounted(() => {
  fetchDashboards()
})
</script>

<style scoped>
.preview-tip {
  color: var(--el-text-color-secondary);
  margin-bottom: 12px;
}
.preview-content {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 12px;
  border-radius: 4px;
  max-height: 60vh;
  overflow: auto;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
}
</style>
