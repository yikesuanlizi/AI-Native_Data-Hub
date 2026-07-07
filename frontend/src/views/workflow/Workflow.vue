<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">工作流编排</h2>
      <el-button type="primary" :icon="Plus" @click="handleAdd">
        新增工作流
      </el-button>
    </div>

    <div class="card-wrapper">
      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <!-- 工作流定义 -->
        <el-tab-pane label="工作流定义" name="definition">
          <div class="filter-bar">
            <el-input
              v-model="defQuery.keyword"
              placeholder="搜索工作流名称"
              clearable
              :prefix-icon="Search"
              style="width: 240px"
              @keyup.enter="fetchDefinitions"
            />
            <el-select v-model="defQuery.status" placeholder="状态" clearable style="width: 140px">
              <el-option label="草稿" :value="0" />
              <el-option label="已发布" :value="1" />
            </el-select>
            <el-button type="primary" :icon="Search" @click="fetchDefinitions">查询</el-button>
            <el-button :icon="Refresh" @click="resetDefQuery">重置</el-button>
          </div>

          <el-table :data="defList" v-loading="defLoading" stripe>
            <el-table-column prop="wfName" label="工作流名称" min-width="160" />
            <el-table-column prop="wfCode" label="编码" width="140" />
            <el-table-column prop="version" label="版本" width="80" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getDefStatusType(row.status)" size="small">
                  {{ getDefStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="scheduleCron" label="调度 Cron" width="160" />
            <el-table-column prop="updateTime" label="更新时间" width="180" />
            <el-table-column label="操作" width="260" fixed="right">
              <template #default="{ row }">
                <el-button type="success" link size="small" @click="handlePublish(row)">发布</el-button>
                <el-button type="primary" link size="small" @click="handleRun(row)">执行</el-button>
                <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
                <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="defQuery.pageNum"
              v-model:page-size="defQuery.pageSize"
              :total="defTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchDefinitions"
              @current-change="fetchDefinitions"
            />
          </div>
        </el-tab-pane>

        <!-- 执行实例 -->
        <el-tab-pane label="执行实例" name="instance">
          <div class="filter-bar">
            <el-input
              v-model="instQuery.workflowName"
              placeholder="工作流名称"
              clearable
              :prefix-icon="Search"
              style="width: 200px"
              @keyup.enter="fetchInstances"
            />
            <el-select v-model="instQuery.state" placeholder="运行状态" clearable style="width: 140px">
              <el-option label="运行中" value="1" />
              <el-option label="成功" value="2" />
              <el-option label="失败" value="3" />
              <el-option label="暂停" value="4" />
            </el-select>
            <el-button type="primary" :icon="Search" @click="fetchInstances">查询</el-button>
            <el-button :icon="Refresh" @click="resetInstQuery">重置</el-button>
          </div>

          <el-table :data="instList" v-loading="instLoading" stripe>
            <el-table-column prop="instanceName" label="实例名称" min-width="160" />
            <el-table-column prop="workflowName" label="工作流" min-width="140" />
            <el-table-column prop="state" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="getInstStateType(row.state)" size="small">
                  {{ getInstStateLabel(row.state) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="180" />
            <el-table-column prop="endTime" label="结束时间" width="180" />
            <el-table-column prop="duration" label="耗时" width="100" />
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleViewLog(row)">
                  节点日志
                </el-button>
                <el-button
                  v-if="row.state === 1 || row.state === 4"
                  type="warning"
                  link
                  size="small"
                  @click="handleStopInstance(row)"
                >
                  停止
                </el-button>
              </template>
            </el-table-column>
          </el-table>

          <div class="pagination-wrapper">
            <el-pagination
              v-model:current-page="instQuery.pageNum"
              v-model:page-size="instQuery.pageSize"
              :total="instTotal"
              :page-sizes="[10, 20, 50, 100]"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchInstances"
              @current-change="fetchInstances"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>

    <!-- 工作流定义弹窗 -->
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
        <el-form-item label="名称" prop="wfName">
          <el-input v-model="form.wfName" placeholder="请输入工作流名称" />
        </el-form-item>
        <el-form-item label="编码" prop="wfCode">
          <el-input v-model="form.wfCode" placeholder="英文编码，唯一" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
        <el-form-item label="调度 Cron">
          <el-input v-model="form.scheduleCron" placeholder="如: 0 0 2 * * ?" />
        </el-form-item>
        <el-form-item label="节点定义">
          <el-input
            v-model="form.dagJson"
            type="textarea"
            :rows="6"
            placeholder="JSON 格式的节点定义（DAG）"
          />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 节点日志弹窗 -->
    <el-dialog
      v-model="logDialogVisible"
      title="节点执行日志"
      width="800px"
      destroy-on-close
    >
      <el-table :data="nodeLogList" v-loading="nodeLogLoading" stripe>
        <el-table-column prop="nodeName" label="节点名称" min-width="140" />
        <el-table-column prop="nodeType" label="类型" width="100" />
        <el-table-column prop="state" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getInstStateType(row.state)" size="small">
              {{ getInstStateLabel(row.state) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="170" />
        <el-table-column prop="endTime" label="结束时间" width="170" />
        <el-table-column label="日志" width="100">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewNodeLogDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 节点日志详情 -->
    <el-dialog
      v-model="logDetailVisible"
      title="日志详情"
      width="800px"
      destroy-on-close
    >
      <pre class="log-detail">{{ logDetailContent }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  pageWorkflows,
  getWorkflowDetail,
  createWorkflow,
  updateWorkflow,
  deleteWorkflow,
  publishWorkflow,
  runWorkflow,
  pageWorkflowInstances,
  getWorkflowNodeLogs,
  stopWorkflowInstance
} from '@/api/workflow'

const activeTab = ref<'definition' | 'instance'>('definition')

// ============ 工作流定义 ============
const defLoading = ref(false)
const defList = ref<any[]>([])
const defTotal = ref(0)

const defQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  status: '' as number | string
})

async function fetchDefinitions() {
  defLoading.value = true
  try {
    const res: any = await pageWorkflows(defQuery)
    if (res.code === 200 && res.data) {
      defList.value = res.data.records || []
      defTotal.value = res.data.total || 0
    }
  } finally {
    defLoading.value = false
  }
}

function resetDefQuery() {
  defQuery.keyword = ''
  defQuery.status = ''
  defQuery.pageNum = 1
  fetchDefinitions()
}

function getDefStatusLabel(status: number) {
  const map: Record<number, string> = { 0: '草稿', 1: '已发布' }
  return map[status] ?? '未知'
}

function getDefStatusType(status: number) {
  const map: Record<number, string> = { 0: 'info', 1: 'success' }
  return map[status] ?? ''
}

// ============ 执行实例 ============
const instLoading = ref(false)
const instList = ref<any[]>([])
const instTotal = ref(0)

const instQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  workflowName: '',
  state: ''
})

async function fetchInstances() {
  instLoading.value = true
  try {
    const res: any = await pageWorkflowInstances(instQuery)
    if (res.code === 200 && res.data) {
      instList.value = res.data.records || []
      instTotal.value = res.data.total || 0
    }
  } finally {
    instLoading.value = false
  }
}

function resetInstQuery() {
  instQuery.workflowName = ''
  instQuery.state = ''
  instQuery.pageNum = 1
  fetchInstances()
}

function getInstStateLabel(state: number) {
  const map: Record<number, string> = { 1: '运行中', 2: '成功', 3: '失败', 4: '暂停' }
  return map[state] ?? '未知'
}

function getInstStateType(state: number) {
  const map: Record<number, string> = { 1: 'warning', 2: 'success', 3: 'danger', 4: 'info' }
  return map[state] ?? ''
}

function handleTabChange(name: any) {
  if (name === 'instance' && instList.value.length === 0) {
    fetchInstances()
  }
}

// ============ 工作流弹窗 ============
const dialogVisible = ref(false)
const dialogTitle = ref('新增工作流')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const form = reactive({
  id: null as number | null,
  wfName: '',
  wfCode: '',
  description: '',
  scheduleCron: '',
  dagJson: '',
  status: 0
})

const formRules = {
  wfName: [{ required: true, message: '请输入工作流名称', trigger: 'blur' }],
  wfCode: [{ required: true, message: '请输入工作流编码', trigger: 'blur' }]
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增工作流'
  Object.assign(form, {
    id: null,
    wfName: '',
    wfCode: '',
    description: '',
    scheduleCron: '',
    dagJson: '',
    status: 0
  })
  dialogVisible.value = true
}

async function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑工作流'
  try {
    const res: any = await getWorkflowDetail(row.id)
    if (res.code === 200 && res.data) {
      Object.assign(form, {
        id: res.data.id,
        wfName: res.data.wfName,
        wfCode: res.data.wfCode,
        description: res.data.description || '',
        scheduleCron: res.data.scheduleCron || '',
        dagJson: res.data.dagJson ? (typeof res.data.dagJson === 'string' ? res.data.dagJson : JSON.stringify(res.data.dagJson, null, 2)) : '',
        status: res.data.status ?? 0
      })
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
        const res: any = await updateWorkflow(form)
        if (res.code === 200) {
          ElMessage.success('更新成功')
          dialogVisible.value = false
          fetchDefinitions()
        }
      } else {
        const res: any = await createWorkflow(form)
        if (res.code === 200) {
          ElMessage.success('创建成功')
          dialogVisible.value = false
          fetchDefinitions()
        }
      }
    } catch (e) {
      // handled by interceptor
    }
  })
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除工作流 "${row.wfName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res: any = await deleteWorkflow(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchDefinitions()
    }
  } catch {
    // cancelled
  }
}

async function handlePublish(row: any) {
  try {
    await ElMessageBox.confirm(`确定要发布工作流 "${row.wfName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '发布',
      cancelButtonText: '取消'
    })
    const res: any = await publishWorkflow(row.id)
    if (res.code === 200) {
      ElMessage.success('发布成功')
      fetchDefinitions()
    }
  } catch {
    // cancelled
  }
}

async function handleRun(row: any) {
  try {
    await ElMessageBox.confirm(`确定要立即执行工作流 "${row.wfName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '执行',
      cancelButtonText: '取消'
    })
    const res: any = await runWorkflow(row.id)
    if (res.code === 200) {
      ElMessage.success('已触发执行')
      activeTab.value = 'instance'
      fetchInstances()
    }
  } catch {
    // cancelled
  }
}

async function handleStopInstance(row: any) {
  try {
    await ElMessageBox.confirm(`确定要停止实例 "${row.instanceName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '停止',
      cancelButtonText: '取消'
    })
    const res: any = await stopWorkflowInstance(row.id)
    if (res.code === 200) {
      ElMessage.success('已发送停止指令')
      fetchInstances()
    }
  } catch {
    // cancelled
  }
}

// ============ 节点日志 ============
const logDialogVisible = ref(false)
const nodeLogLoading = ref(false)
const nodeLogList = ref<any[]>([])
const logDetailVisible = ref(false)
const logDetailContent = ref('')

async function handleViewLog(row: any) {
  logDialogVisible.value = true
  nodeLogLoading.value = true
  try {
    const res: any = await getWorkflowNodeLogs(row.id)
    if (res.code === 200 && res.data) {
      nodeLogList.value = res.data || []
    }
  } finally {
    nodeLogLoading.value = false
  }
}

function handleViewNodeLogDetail(row: any) {
  logDetailContent.value = row.logContent || row.logText || '（无日志内容）'
  logDetailVisible.value = true
}

onMounted(() => {
  fetchDefinitions()
})
</script>

<style scoped>
.log-detail {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 12px;
  border-radius: 4px;
  max-height: 480px;
  overflow: auto;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
