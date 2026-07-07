<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">数据质量</h2>
      <el-button type="primary" :icon="Plus" @click="handleAddRule">
        新建规则
      </el-button>
    </div>

    <div class="card-wrapper">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 规则列表 -->
        <el-tab-pane label="质量规则" name="rule">
          <div class="filter-bar">
            <el-input
              v-model="ruleQuery.keyword"
              placeholder="搜索规则名称"
              clearable
              :prefix-icon="Search"
              style="width: 240px"
              @keyup.enter="fetchRules"
            />
            <el-select v-model="ruleQuery.ruleType" placeholder="规则类型" clearable style="width: 160px">
              <el-option label="完整性" value="completeness" />
              <el-option label="唯一性" value="uniqueness" />
              <el-option label="准确性" value="accuracy" />
              <el-option label="一致性" value="consistency" />
              <el-option label="及时性" value="timeliness" />
              <el-option label="有效性" value="validity" />
            </el-select>
            <el-button type="primary" :icon="Search" @click="fetchRules">查询</el-button>
            <el-button :icon="Refresh" @click="resetRuleQuery">重置</el-button>
          </div>

          <el-table :data="ruleList" v-loading="ruleLoading" stripe>
            <el-table-column prop="ruleName" label="规则名称" min-width="160" />
            <el-table-column prop="ruleType" label="类型" width="120">
              <template #default="{ row }">
                <el-tag size="small" :type="getRuleTypeColor(row.ruleType)">
                  {{ getRuleTypeLabel(row.ruleType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="tableName" label="目标表" min-width="140" />
            <el-table-column prop="columnName" label="目标字段" min-width="120" />
            <el-table-column prop="threshold" label="阈值" width="100" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="updateTime" label="更新时间" width="180" />
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button type="success" link size="small" @click="handleExecuteRule(row)">执行</el-button>
                <el-button type="primary" link size="small" @click="handleEditRule(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDeleteRule(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="ruleQuery.pageNum"
              v-model:page-size="ruleQuery.pageSize"
              :total="ruleTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchRules"
              @current-change="fetchRules"
            />
          </div>
        </el-tab-pane>

        <!-- 任务列表 -->
        <el-tab-pane label="执行任务" name="task">
          <div class="filter-bar">
            <el-input
              v-model="taskQuery.ruleName"
              placeholder="规则名称"
              clearable
              :prefix-icon="Search"
              style="width: 200px"
              @keyup.enter="fetchTasks"
            />
            <el-select v-model="taskQuery.result" placeholder="执行结果" clearable style="width: 140px">
              <el-option label="通过" value="1" />
              <el-option label="失败" value="0" />
              <el-option label="告警" value="2" />
            </el-select>
            <el-button type="primary" :icon="Search" @click="fetchTasks">查询</el-button>
            <el-button :icon="Refresh" @click="resetTaskQuery">重置</el-button>
          </div>

          <el-table :data="taskList" v-loading="taskLoading" stripe>
            <el-table-column prop="ruleName" label="规则名称" min-width="160" />
            <el-table-column prop="tableName" label="目标表" min-width="140" />
            <el-table-column prop="result" label="结果" width="100">
              <template #default="{ row }">
                <el-tag :type="getTaskResultType(row.result)" size="small">
                  {{ getTaskResultLabel(row.result) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="actualValue" label="实际值" width="120" />
            <el-table-column prop="threshold" label="阈值" width="100" />
            <el-table-column prop="score" label="质量分" width="100">
              <template #default="{ row }">
                <span :style="{ color: getScoreColor(row.score) }">{{ row.score }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="执行时间" width="180" />
            <el-table-column prop="duration" label="耗时" width="100" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewTaskDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="taskQuery.pageNum"
              v-model:page-size="taskQuery.pageSize"
              :total="taskTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchTasks"
              @current-change="fetchTasks"
            />
          </div>
        </el-tab-pane>

        <!-- 质量报告 -->
        <el-tab-pane label="质量报告" name="report">
          <div class="filter-bar">
            <el-date-picker
              v-model="reportQuery.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 240px"
            />
            <el-button type="primary" :icon="Search" @click="fetchReports">查询</el-button>
            <el-button :icon="Refresh" @click="resetReportQuery">重置</el-button>
          </div>

          <div class="report-summary">
            <el-card shadow="hover">
              <div class="stat-label">总执行次数</div>
              <div class="stat-value">{{ reportSummary.totalCount || 0 }}</div>
            </el-card>
            <el-card shadow="hover">
              <div class="stat-label">通过率</div>
              <div class="stat-value" style="color: var(--el-color-success)">
                {{ reportSummary.passRate ?? 0 }}%
              </div>
            </el-card>
            <el-card shadow="hover">
              <div class="stat-label">平均质量分</div>
              <div class="stat-value" style="color: var(--el-color-primary)">
                {{ reportSummary.avgScore ?? 0 }}
              </div>
            </el-card>
            <el-card shadow="hover">
              <div class="stat-label">告警次数</div>
              <div class="stat-value" style="color: var(--el-color-danger)">
                {{ reportSummary.alertCount || 0 }}
              </div>
            </el-card>
          </div>

          <el-table :data="reportList" v-loading="reportLoading" stripe>
            <el-table-column prop="reportDate" label="日期" width="120" />
            <el-table-column prop="tableName" label="目标表" min-width="160" />
            <el-table-column prop="ruleCount" label="规则数" width="100" />
            <el-table-column prop="passCount" label="通过数" width="100" />
            <el-table-column prop="failCount" label="失败数" width="100" />
            <el-table-column prop="passRate" label="通过率" width="120">
              <template #default="{ row }">
                <el-progress :percentage="row.passRate || 0" :stroke-width="8" />
              </template>
            </el-table-column>
            <el-table-column prop="avgScore" label="平均分" width="100" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewReport(row)">查看</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="reportQuery.pageNum"
              v-model:page-size="reportQuery.pageSize"
              :total="reportTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchReports"
              @current-change="fetchReports"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 规则弹窗 -->
    <el-dialog
      v-model="ruleDialogVisible"
      :title="ruleDialogTitle"
      width="640px"
      destroy-on-close
    >
      <el-form
        ref="ruleFormRef"
        :model="ruleForm"
        :rules="ruleFormRules"
        label-width="100px"
      >
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="ruleForm.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="规则类型" prop="ruleType">
          <el-select v-model="ruleForm.ruleType" placeholder="请选择" style="width: 100%">
            <el-option label="完整性" value="completeness" />
            <el-option label="唯一性" value="uniqueness" />
            <el-option label="准确性" value="accuracy" />
            <el-option label="一致性" value="consistency" />
            <el-option label="及时性" value="timeliness" />
            <el-option label="有效性" value="validity" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标表" prop="tableName">
          <el-input v-model="ruleForm.tableName" placeholder="如: ods_user_log" />
        </el-form-item>
        <el-form-item label="目标字段" prop="columnName">
          <el-input v-model="ruleForm.columnName" placeholder="如: user_id" />
        </el-form-item>
        <el-form-item label="校验表达式">
          <el-input
            v-model="ruleForm.expression"
            type="textarea"
            :rows="3"
            placeholder="如: COUNT(*) = COUNT(DISTINCT user_id)"
          />
        </el-form-item>
        <el-form-item label="阈值" prop="threshold">
          <el-input v-model="ruleForm.threshold" placeholder="如: 0.95 或 100" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="ruleForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="ruleForm.description" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="ruleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitRule">确定</el-button>
      </template>
    </el-dialog>

    <!-- 任务详情 -->
    <el-dialog v-model="taskDetailVisible" title="任务执行详情" width="720px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="规则名称">{{ taskDetail.ruleName }}</el-descriptions-item>
        <el-descriptions-item label="目标表">{{ taskDetail.tableName }}</el-descriptions-item>
        <el-descriptions-item label="目标字段">{{ taskDetail.columnName }}</el-descriptions-item>
        <el-descriptions-item label="阈值">{{ taskDetail.threshold }}</el-descriptions-item>
        <el-descriptions-item label="实际值">{{ taskDetail.actualValue }}</el-descriptions-item>
        <el-descriptions-item label="质量分">{{ taskDetail.score }}</el-descriptions-item>
        <el-descriptions-item label="执行结果">
          <el-tag :type="getTaskResultType(taskDetail.result)" size="small">
            {{ getTaskResultLabel(taskDetail.result) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="耗时">{{ taskDetail.duration }}</el-descriptions-item>
        <el-descriptions-item label="执行时间" :span="2">{{ taskDetail.startTime }}</el-descriptions-item>
        <el-descriptions-item label="错误信息" :span="2">
          <pre class="error-detail">{{ taskDetail.errorMessage || '（无）' }}</pre>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 报告详情 -->
    <el-dialog v-model="reportDetailVisible" title="质量报告详情" width="800px" destroy-on-close>
      <pre class="report-detail">{{ reportDetailContent }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  pageQualityRules,
  getQualityRuleDetail,
  createQualityRule,
  updateQualityRule,
  deleteQualityRule,
  executeQualityRule,
  pageQualityTaskLogs,
  getQualityTaskDetail,
  pageQualityReports,
  getQualityReportDetail,
  getQualitySummary
} from '@/api/quality'

const activeTab = ref<'rule' | 'task' | 'report'>('rule')

// ============ 规则 ============
const ruleLoading = ref(false)
const ruleList = ref<any[]>([])
const ruleTotal = ref(0)

const ruleQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  ruleType: ''
})

async function fetchRules() {
  ruleLoading.value = true
  try {
    const res: any = await pageQualityRules(ruleQuery)
    if (res.code === 200 && res.data) {
      ruleList.value = res.data.records || []
      ruleTotal.value = res.data.total || 0
    }
  } finally {
    ruleLoading.value = false
  }
}

function resetRuleQuery() {
  ruleQuery.keyword = ''
  ruleQuery.ruleType = ''
  ruleQuery.pageNum = 1
  fetchRules()
}

const TYPE_TO_CATEGORY: Record<string, string> = {
  NOT_NULL: 'completeness',
  UNIQUE: 'uniqueness',
  RANGE: 'accuracy',
  NOT_NEGATIVE: 'accuracy',
  FK: 'consistency',
  REGEXP: 'validity',
  ENUM: 'validity'
}

function getRuleCategory(type: string): string {
  if (!type) return ''
  const lower = type.toLowerCase()
  const categoryMap: Record<string, string> = {
    completeness: 'completeness',
    uniqueness: 'uniqueness',
    accuracy: 'accuracy',
    consistency: 'consistency',
    timeliness: 'timeliness',
    validity: 'validity'
  }
  if (categoryMap[lower]) return lower
  return TYPE_TO_CATEGORY[type.toUpperCase()] || ''
}

function getRuleTypeLabel(type: string) {
  const cat = getRuleCategory(type)
  const map: Record<string, string> = {
    completeness: '完整性',
    uniqueness: '唯一性',
    accuracy: '准确性',
    consistency: '一致性',
    timeliness: '及时性',
    validity: '有效性'
  }
  return map[cat] || type
}

function getRuleTypeColor(type: string) {
  const cat = getRuleCategory(type)
  const map: Record<string, string> = {
    completeness: 'primary',
    uniqueness: 'success',
    accuracy: 'warning',
    consistency: 'danger',
    timeliness: 'info',
    validity: ''
  }
  return map[cat] ?? ''
}

// 规则弹窗
const ruleDialogVisible = ref(false)
const ruleDialogTitle = ref('新建规则')
const ruleFormRef = ref<FormInstance>()
const ruleIsEdit = ref(false)

const ruleForm = reactive({
  id: null as number | null,
  ruleName: '',
  ruleType: 'completeness',
  tableName: '',
  columnName: '',
  expression: '',
  threshold: '',
  status: 1,
  description: ''
})

const ruleFormRules = {
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  ruleType: [{ required: true, message: '请选择规则类型', trigger: 'change' }],
  tableName: [{ required: true, message: '请输入目标表', trigger: 'blur' }],
  columnName: [{ required: true, message: '请输入目标字段', trigger: 'blur' }],
  threshold: [{ required: true, message: '请输入阈值', trigger: 'blur' }]
}

function handleAddRule() {
  ruleIsEdit.value = false
  ruleDialogTitle.value = '新建规则'
  Object.assign(ruleForm, {
    id: null,
    ruleName: '',
    ruleType: 'completeness',
    tableName: '',
    columnName: '',
    expression: '',
    threshold: '',
    status: 1,
    description: ''
  })
  ruleDialogVisible.value = true
}

async function handleEditRule(row: any) {
  ruleIsEdit.value = true
  ruleDialogTitle.value = '编辑规则'
  try {
    const res: any = await getQualityRuleDetail(row.id)
    if (res.code === 200 && res.data) {
      Object.assign(ruleForm, res.data)
    }
  } catch (e) {
    Object.assign(ruleForm, row)
  }
  ruleDialogVisible.value = true
}

async function handleSubmitRule() {
  if (!ruleFormRef.value) return
  await ruleFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (ruleIsEdit.value) {
        const res: any = await updateQualityRule(ruleForm)
        if (res.code === 200) {
          ElMessage.success('更新成功')
          ruleDialogVisible.value = false
          fetchRules()
        }
      } else {
        const res: any = await createQualityRule(ruleForm)
        if (res.code === 200) {
          ElMessage.success('创建成功')
          ruleDialogVisible.value = false
          fetchRules()
        }
      }
    } catch (e) {
      // handled by interceptor
    }
  })
}

async function handleDeleteRule(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除规则 "${row.ruleName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res: any = await deleteQualityRule(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchRules()
    }
  } catch {
    // cancelled
  }
}

async function handleExecuteRule(row: any) {
  try {
    await ElMessageBox.confirm(`确定要立即执行规则 "${row.ruleName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '执行',
      cancelButtonText: '取消'
    })
    const res: any = await executeQualityRule(row.id)
    if (res.code === 200) {
      ElMessage.success('已触发执行')
      activeTab.value = 'task'
      fetchTasks()
    }
  } catch {
    // cancelled
  }
}

// ============ 任务 ============
const taskLoading = ref(false)
const taskList = ref<any[]>([])
const taskTotal = ref(0)

const taskQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  ruleName: '',
  result: ''
})

async function fetchTasks() {
  taskLoading.value = true
  try {
    const params: any = {
      pageNum: taskQuery.pageNum,
      pageSize: taskQuery.pageSize,
      ruleName: taskQuery.ruleName
    }
    if (taskQuery.result !== '') {
      params.result = Number(taskQuery.result)
    }
    const res: any = await pageQualityTaskLogs(params)
    if (res.code === 200 && res.data) {
      taskList.value = res.data.records || []
      taskTotal.value = res.data.total || 0
    }
  } finally {
    taskLoading.value = false
  }
}

function resetTaskQuery() {
  taskQuery.ruleName = ''
  taskQuery.result = ''
  taskQuery.pageNum = 1
  fetchTasks()
}

function getTaskResultLabel(result: number) {
  const map: Record<number, string> = { 0: '失败', 1: '通过', 2: '告警' }
  return map[result] ?? '未知'
}

function getTaskResultType(result: number) {
  const map: Record<number, string> = { 0: 'danger', 1: 'success', 2: 'warning' }
  return map[result] ?? ''
}

function getScoreColor(score: number) {
  if (score >= 90) return 'var(--el-color-success)'
  if (score >= 60) return 'var(--el-color-warning)'
  return 'var(--el-color-danger)'
}

const taskDetailVisible = ref(false)
const taskDetail = ref<any>({})

async function handleViewTaskDetail(row: any) {
  try {
    const res: any = await getQualityTaskDetail(row.id)
    if (res.code === 200 && res.data) {
      taskDetail.value = res.data
    } else {
      taskDetail.value = row
    }
  } catch (e) {
    taskDetail.value = row
  }
  taskDetailVisible.value = true
}

// ============ 报告 ============
const reportLoading = ref(false)
const reportList = ref<any[]>([])
const reportTotal = ref(0)
const reportSummary = ref<any>({})

const reportQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  dateRange: [] as string[]
})

async function fetchReports() {
  reportLoading.value = true
  try {
    const params: any = {
      pageNum: reportQuery.pageNum,
      pageSize: reportQuery.pageSize,
      startDate: reportQuery.dateRange?.[0] || '',
      endDate: reportQuery.dateRange?.[1] || ''
    }
    const res: any = await pageQualityReports(params)
    if (res.code === 200 && res.data) {
      reportList.value = res.data.records || []
      reportTotal.value = res.data.total || 0
    }
    const sumRes: any = await getQualitySummary(params)
    if (sumRes.code === 200 && sumRes.data) {
      reportSummary.value = sumRes.data
    }
  } finally {
    reportLoading.value = false
  }
}

function resetReportQuery() {
  reportQuery.dateRange = []
  reportQuery.pageNum = 1
  fetchReports()
}

const reportDetailVisible = ref(false)
const reportDetailContent = ref('')

async function handleViewReport(row: any) {
  try {
    const res: any = await getQualityReportDetail(row.id)
    if (res.code === 200 && res.data) {
      reportDetailContent.value = typeof res.data === 'string' ? res.data : JSON.stringify(res.data, null, 2)
    } else {
      reportDetailContent.value = JSON.stringify(row, null, 2)
    }
  } catch (e) {
    reportDetailContent.value = JSON.stringify(row, null, 2)
  }
  reportDetailVisible.value = true
}

function handleTabChange(name: any) {
  if (name === 'task' && taskList.value.length === 0) {
    fetchTasks()
  } else if (name === 'report' && reportList.value.length === 0) {
    fetchReports()
  }
}

onMounted(() => {
  fetchRules()
})
</script>

<style scoped>
.report-summary {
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
.error-detail,
.report-detail {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
}
.report-detail {
  background: #1e1e1e;
  color: #d4d4d4;
  max-height: 480px;
  overflow: auto;
}
</style>
