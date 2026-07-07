<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">调度中心</h2>
      <el-button type="primary" :icon="Plus" @click="handleAdd">
        新增 Job
      </el-button>
    </div>

    <div class="card-wrapper">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- Job 列表 -->
        <el-tab-pane label="Job 列表" name="job">
          <div class="filter-bar">
            <el-input
              v-model="jobQuery.keyword"
              placeholder="搜索 Job 名称"
              clearable
              :prefix-icon="Search"
              style="width: 240px"
              @keyup.enter="fetchJobs"
            />
            <el-select v-model="jobQuery.status" placeholder="状态" clearable style="width: 140px">
              <el-option label="运行中" :value="1" />
              <el-option label="已暂停" :value="0" />
            </el-select>
            <el-button type="primary" :icon="Search" @click="fetchJobs">查询</el-button>
            <el-button :icon="Refresh" @click="resetJobQuery">重置</el-button>
          </div>

          <el-table :data="jobList" v-loading="jobLoading" stripe>
            <el-table-column prop="jobName" label="Job 名称" min-width="160" />
            <el-table-column prop="jobGroup" label="分组" width="120" />
            <el-table-column prop="cronExpression" label="Cron 表达式" width="160" />
            <el-table-column prop="invokeTarget" label="调用目标" min-width="200" show-overflow-tooltip />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '运行中' : '已暂停' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="nextTime" label="下次执行" width="180" />
            <el-table-column prop="updateTime" label="更新时间" width="180" />
            <el-table-column label="操作" width="280" fixed="right">
              <template #default="{ row }">
                <el-button
                  v-if="row.status === 0"
                  type="success"
                  link
                  size="small"
                  @click="handleResume(row)"
                >
                  恢复
                </el-button>
                <el-button
                  v-else
                  type="warning"
                  link
                  size="small"
                  @click="handlePause(row)"
                >
                  暂停
                </el-button>
                <el-button type="primary" link size="small" @click="handleRunOnce(row)">
                  立即执行
                </el-button>
                <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="jobQuery.pageNum"
              v-model:page-size="jobQuery.pageSize"
              :total="jobTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchJobs"
              @current-change="fetchJobs"
            />
          </div>
        </el-tab-pane>

        <!-- 日志列表 -->
        <el-tab-pane label="执行日志" name="log">
          <div class="filter-bar">
            <el-input
              v-model="logQuery.jobName"
              placeholder="Job 名称"
              clearable
              :prefix-icon="Search"
              style="width: 200px"
              @keyup.enter="fetchLogs"
            />
            <el-select v-model="logQuery.status" placeholder="执行状态" clearable style="width: 140px">
              <el-option label="成功" value="SUCCESS" />
              <el-option label="失败" value="FAILED" />
              <el-option label="运行中" value="RUNNING" />
              <el-option label="超时" value="TIMEOUT" />
            </el-select>
            <el-date-picker
              v-model="logQuery.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              style="width: 240px"
            />
            <el-button type="primary" :icon="Search" @click="fetchLogs">查询</el-button>
            <el-button :icon="Refresh" @click="resetLogQuery">重置</el-button>
          </div>

          <el-table :data="logList" v-loading="logLoading" stripe>
            <el-table-column prop="jobName" label="Job 名称" min-width="160" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getLogStatusType(row.status)" size="small">
                  {{ getLogStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="180" />
            <el-table-column prop="endTime" label="结束时间" width="180" />
            <el-table-column label="耗时" width="100">
              <template #default="{ row }">
                {{ formatDuration(row.costMs) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewLog(row)">查看日志</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="logQuery.pageNum"
              v-model:page-size="logQuery.pageSize"
              :total="logTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchLogs"
              @current-change="fetchLogs"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- Job 弹窗 -->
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
        <el-form-item label="Job 名称" prop="jobName">
          <el-input v-model="form.jobName" placeholder="请输入 Job 名称" />
        </el-form-item>
        <el-form-item label="分组" prop="jobGroup">
          <el-input v-model="form.jobGroup" placeholder="如: DEFAULT" />
        </el-form-item>
        <el-form-item label="Cron" prop="cronExpression">
          <el-input v-model="form.cronExpression" placeholder="如: 0 0 2 * * ?" />
        </el-form-item>
        <el-form-item label="调用目标" prop="invokeTarget">
          <el-input
            v-model="form.invokeTarget"
            type="textarea"
            :rows="3"
            placeholder="如: etlPipelineRunner.run(1)"
          />
        </el-form-item>
        <el-form-item label="策略">
          <el-radio-group v-model="form.misfirePolicy">
            <el-radio :value="0">默认</el-radio>
            <el-radio :value="1">立即触发</el-radio>
            <el-radio :value="2">执行一次</el-radio>
            <el-radio :value="3">放弃</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="并发">
          <el-switch v-model="form.concurrent" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 日志详情 -->
    <el-dialog v-model="logDialogVisible" title="执行日志详情" width="800px" destroy-on-close>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="Job 名称">{{ logDetail.jobName }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getLogStatusType(logDetail.status)" size="small">
            {{ getLogStatusLabel(logDetail.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ logDetail.startTime }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ logDetail.endTime }}</el-descriptions-item>
        <el-descriptions-item label="耗时" :span="2">{{ formatDuration(logDetail.costMs) }}</el-descriptions-item>
      </el-descriptions>
      <div class="log-section-title">日志内容</div>
      <pre class="log-content">{{ logDetail.logContent || '（无日志）' }}</pre>
      <div v-if="logDetail.errorMessage" class="log-section-title">错误信息</div>
      <pre v-if="logDetail.errorMessage" class="log-content error">{{ logDetail.errorMessage }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  pageSchedulerJobs,
  getSchedulerJobDetail,
  createSchedulerJob,
  updateSchedulerJob,
  deleteSchedulerJob,
  pauseSchedulerJob,
  resumeSchedulerJob,
  runSchedulerJobOnce,
  pageSchedulerLogs,
  getSchedulerLogDetail
} from '@/api/scheduler'

const activeTab = ref<'job' | 'log'>('job')

// ============ Job 列表 ============
const jobLoading = ref(false)
const jobList = ref<any[]>([])
const jobTotal = ref(0)

const jobQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: '' as number | string
})

async function fetchJobs() {
  jobLoading.value = true
  try {
    const res: any = await pageSchedulerJobs(jobQuery)
    if (res.code === 200 && res.data) {
      jobList.value = res.data.records || []
      jobTotal.value = res.data.total || 0
    }
  } finally {
    jobLoading.value = false
  }
}

function resetJobQuery() {
  jobQuery.keyword = ''
  jobQuery.status = ''
  jobQuery.pageNum = 1
  fetchJobs()
}

// Job 弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增 Job')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const form = reactive({
  id: null as number | null,
  jobName: '',
  jobGroup: 'DEFAULT',
  cronExpression: '',
  invokeTarget: '',
  misfirePolicy: 0,
  concurrent: 0,
  status: 1,
  remark: ''
})

const formRules = {
  jobName: [{ required: true, message: '请输入 Job 名称', trigger: 'blur' }],
  jobGroup: [{ required: true, message: '请输入分组', trigger: 'blur' }],
  cronExpression: [{ required: true, message: '请输入 Cron 表达式', trigger: 'blur' }],
  invokeTarget: [{ required: true, message: '请输入调用目标', trigger: 'blur' }]
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增 Job'
  Object.assign(form, {
    id: null,
    jobName: '',
    jobGroup: 'DEFAULT',
    cronExpression: '',
    invokeTarget: '',
    misfirePolicy: 0,
    concurrent: 0,
    status: 1,
    remark: ''
  })
  dialogVisible.value = true
}

async function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑 Job'
  try {
    const res: any = await getSchedulerJobDetail(row.id)
    if (res.code === 200 && res.data) {
      Object.assign(form, res.data)
    }
  } catch (e) {
    Object.assign(form, row)
  }
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        const res: any = await updateSchedulerJob(form)
        if (res.code === 200) {
          ElMessage.success('更新成功')
          dialogVisible.value = false
          fetchJobs()
        }
      } else {
        const res: any = await createSchedulerJob(form)
        if (res.code === 200) {
          ElMessage.success('创建成功')
          dialogVisible.value = false
          fetchJobs()
        }
      }
    } catch (e) {
      // handled by interceptor
    }
  })
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除 Job "${row.jobName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res: any = await deleteSchedulerJob(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchJobs()
    }
  } catch {
    // cancelled
  }
}

async function handlePause(row: any) {
  try {
    await ElMessageBox.confirm(`确定要暂停 Job "${row.jobName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '暂停',
      cancelButtonText: '取消'
    })
    const res: any = await pauseSchedulerJob(row.id)
    if (res.code === 200) {
      ElMessage.success('已暂停')
      fetchJobs()
    }
  } catch {
    // cancelled
  }
}

async function handleResume(row: any) {
  try {
    await ElMessageBox.confirm(`确定要恢复 Job "${row.jobName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '恢复',
      cancelButtonText: '取消'
    })
    const res: any = await resumeSchedulerJob(row.id)
    if (res.code === 200) {
      ElMessage.success('已恢复')
      fetchJobs()
    }
  } catch {
    // cancelled
  }
}

async function handleRunOnce(row: any) {
  try {
    await ElMessageBox.confirm(`确定要立即执行 Job "${row.jobName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '执行',
      cancelButtonText: '取消'
    })
    const res: any = await runSchedulerJobOnce(row.id)
    if (res.code === 200) {
      ElMessage.success('已触发执行')
    }
  } catch {
    // cancelled
  }
}

// ============ 日志列表 ============
const logLoading = ref(false)
const logList = ref<any[]>([])
const logTotal = ref(0)

const logQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  jobName: '',
  status: '' as number | string,
  dateRange: [] as string[]
})

async function fetchLogs() {
  logLoading.value = true
  try {
    const params: any = {
      pageNum: logQuery.pageNum,
      pageSize: logQuery.pageSize,
      jobName: logQuery.jobName,
      status: logQuery.status,
      startDate: logQuery.dateRange?.[0] || '',
      endDate: logQuery.dateRange?.[1] || ''
    }
    const res: any = await pageSchedulerLogs(params)
    if (res.code === 200 && res.data) {
      logList.value = res.data.records || []
      logTotal.value = res.data.total || 0
    }
  } finally {
    logLoading.value = false
  }
}

function resetLogQuery() {
  logQuery.jobName = ''
  logQuery.status = ''
  logQuery.dateRange = []
  logQuery.pageNum = 1
  fetchLogs()
}

function getLogStatusLabel(status: string) {
  const map: Record<string, string> = {
    SUCCESS: '成功',
    FAILED: '失败',
    RUNNING: '运行中',
    TIMEOUT: '超时',
    PENDING: '等待中'
  }
  return map[status] || status || '未知'
}

function getLogStatusType(status: string) {
  const map: Record<string, string> = {
    SUCCESS: 'success',
    FAILED: 'danger',
    RUNNING: 'primary',
    TIMEOUT: 'warning',
    PENDING: 'info'
  }
  return map[status] || 'info'
}

function formatDuration(costMs: number) {
  if (!costMs) return '-'
  if (costMs < 1000) return costMs + 'ms'
  const seconds = Math.floor(costMs / 1000)
  const ms = costMs % 1000
  if (seconds < 60) return seconds + '.' + Math.floor(ms / 100) + 's'
  const minutes = Math.floor(seconds / 60)
  const secs = seconds % 60
  return minutes + 'm' + secs + 's'
}

const logDialogVisible = ref(false)
const logDetail = ref<any>({})

async function handleViewLog(row: any) {
  try {
    const res: any = await getSchedulerLogDetail(row.id)
    if (res.code === 200 && res.data) {
      logDetail.value = res.data
    } else {
      logDetail.value = row
    }
  } catch (e) {
    logDetail.value = row
  }
  logDialogVisible.value = true
}

function handleTabChange(name: any) {
  if (name === 'log' && logList.value.length === 0) {
    fetchLogs()
  }
}

onMounted(() => {
  fetchJobs()
})
</script>

<style scoped>
.log-section-title {
  font-size: 14px;
  font-weight: 600;
  margin: 16px 0 8px;
}
.log-content {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 12px;
  border-radius: 4px;
  max-height: 320px;
  overflow: auto;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
}
.log-content.error {
  color: #ff6b6b;
}
</style>
