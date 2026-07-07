<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">ETL 工程</h2>
      <el-button type="primary" :icon="Plus" @click="handleAddPipeline">
        新增 Pipeline
      </el-button>
    </div>

    <div class="etl-layout">
      <!-- 左侧 Pipeline 列表 -->
      <div class="pipeline-panel card-wrapper">
        <div class="filter-bar">
          <el-input
            v-model="pipelineQuery.keyword"
            placeholder="搜索 Pipeline 名称"
            clearable
            :prefix-icon="Search"
            style="width: 200px"
            @keyup.enter="fetchPipelines"
          />
          <el-button type="primary" :icon="Search" @click="fetchPipelines">查询</el-button>
          <el-button :icon="Refresh" @click="resetPipelineQuery">重置</el-button>
        </div>

        <el-table
          :data="pipelineList"
          v-loading="pipelineLoading"
          stripe
          highlight-current-row
          @current-change="handlePipelineSelect"
          style="width: 100%"
        >
          <el-table-column prop="pipelineName" label="Pipeline 名称" min-width="140" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getPipelineStatusType(row.status)" size="small">
                {{ getPipelineStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateTime" label="更新时间" width="160" />
          <el-table-column label="操作" width="180" fixed="right">
            <template #default="{ row }">
              <el-button type="success" link size="small" @click.stop="handleExecute(row)">
                执行
              </el-button>
              <el-button type="primary" link size="small" @click.stop="handleEditPipeline(row)">
                编辑
              </el-button>
              <el-button type="danger" link size="small" @click.stop="handleDeletePipeline(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="pipelineQuery.pageNum"
            v-model:page-size="pipelineQuery.pageSize"
            :total="pipelineTotal"
            :page-sizes="[10, 20, 50]"
            layout="total, prev, pager, next"
            @size-change="fetchPipelines"
            @current-change="fetchPipelines"
          />
        </div>
      </div>

      <!-- 右侧节点列表 -->
      <div class="node-panel card-wrapper">
        <div class="panel-title">
          <span>节点列表</span>
          <span v-if="currentPipeline" class="current-name">
            当前：{{ currentPipeline.pipelineName }}
          </span>
        </div>

        <el-empty v-if="!currentPipeline" description="请选择左侧 Pipeline 查看节点" />

        <template v-else>
          <div class="filter-bar">
            <el-button type="primary" :icon="Plus" @click="handleAddNode">新增节点</el-button>
            <el-button :icon="Refresh" @click="fetchNodes">刷新</el-button>
          </div>

          <el-table :data="nodeList" v-loading="nodeLoading" stripe>
            <el-table-column prop="nodeName" label="节点名称" min-width="140" />
            <el-table-column prop="nodeType" label="类型" width="120">
              <template #default="{ row }">
                <el-tag size="small">{{ row.nodeType }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="dataSource" label="数据源" min-width="120" />
            <el-table-column prop="sqlText" label="SQL/脚本" min-width="200" show-overflow-tooltip />
            <el-table-column prop="orderNum" label="顺序" width="80" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="160" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleEditNode(row)">
                  编辑
                </el-button>
                <el-button type="danger" link size="small" @click="handleDeleteNode(row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </template>
      </div>
    </div>

    <!-- Pipeline 弹窗 -->
    <el-dialog
      v-model="pipelineDialogVisible"
      :title="pipelineDialogTitle"
      width="600px"
      destroy-on-close
    >
      <el-form
        ref="pipelineFormRef"
        :model="pipelineForm"
        :rules="pipelineFormRules"
        label-width="100px"
      >
        <el-form-item label="名称" prop="pipelineName">
          <el-input v-model="pipelineForm.pipelineName" placeholder="请输入 Pipeline 名称" />
        </el-form-item>
        <el-form-item label="编码" prop="pipelineCode">
          <el-input v-model="pipelineForm.pipelineCode" placeholder="英文编码，唯一" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="pipelineForm.description" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
        <el-form-item label="源数据源 ID">
          <el-input-number v-model="pipelineForm.datasourceId" :min="1" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="目标数据源 ID">
          <el-input-number v-model="pipelineForm.targetDatasourceId" :min="1" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="调度 Cron">
          <el-input v-model="pipelineForm.scheduleCron" placeholder="如: 0 0 2 * * ?" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="pipelineForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pipelineDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitPipeline">确定</el-button>
      </template>
    </el-dialog>

    <!-- 节点弹窗 -->
    <el-dialog
      v-model="nodeDialogVisible"
      :title="nodeDialogTitle"
      width="680px"
      destroy-on-close
    >
      <el-form
        ref="nodeFormRef"
        :model="nodeForm"
        :rules="nodeFormRules"
        label-width="100px"
      >
        <el-form-item label="节点名称" prop="nodeName">
          <el-input v-model="nodeForm.nodeName" placeholder="请输入节点名称" />
        </el-form-item>
        <el-form-item label="节点类型" prop="nodeType">
          <el-select v-model="nodeForm.nodeType" placeholder="请选择" style="width: 100%">
            <el-option label="SQL" value="sql" />
            <el-option label="Shell" value="shell" />
            <el-option label="Python" value="python" />
            <el-option label="数据同步" value="sync" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据源">
          <el-input v-model="nodeForm.dataSource" placeholder="选填，数据源名称" />
        </el-form-item>
        <el-form-item label="SQL/脚本" prop="sqlText">
          <el-input
            v-model="nodeForm.sqlText"
            type="textarea"
            :rows="6"
            placeholder="请输入 SQL 或脚本内容"
          />
        </el-form-item>
        <el-form-item label="顺序" prop="orderNum">
          <el-input-number v-model="nodeForm.orderNum" :min="1" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="nodeForm.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="nodeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitNode">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  pageEtlPipelines,
  getEtlPipelineDetail,
  createEtlPipeline,
  updateEtlPipeline,
  deleteEtlPipeline,
  executeEtlPipeline
} from '@/api/etl'

// ============ Pipeline 列表 ============
const pipelineLoading = ref(false)
const pipelineList = ref<any[]>([])
const pipelineTotal = ref(0)
const currentPipeline = ref<any>(null)

const pipelineQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

async function fetchPipelines() {
  pipelineLoading.value = true
  try {
    const res: any = await pageEtlPipelines(pipelineQuery)
    if (res.code === 200 && res.data) {
      pipelineList.value = res.data.records || []
      pipelineTotal.value = res.data.total || 0
      if (pipelineList.value.length > 0 && !currentPipeline.value) {
        handlePipelineSelect(pipelineList.value[0])
      }
    }
  } finally {
    pipelineLoading.value = false
  }
}

function resetPipelineQuery() {
  pipelineQuery.keyword = ''
  pipelineQuery.pageNum = 1
  fetchPipelines()
}

function handlePipelineSelect(row: any) {
  if (!row) return
  currentPipeline.value = row
  fetchNodes()
}

function getPipelineStatusLabel(status: number) {
  const map: Record<number, string> = { 0: '草稿', 1: '已发布', 2: '运行中', 3: '已停止' }
  return map[status] ?? '未知'
}

function getPipelineStatusType(status: number) {
  const map: Record<number, string> = { 0: 'info', 1: 'success', 2: 'warning', 3: 'danger' }
  return map[status] ?? ''
}

// ============ 节点列表 ============
const nodeLoading = ref(false)
const nodeList = ref<any[]>([])

async function fetchNodes() {
  if (!currentPipeline.value) return
  nodeLoading.value = true
  try {
    const res: any = await getEtlPipelineDetail(currentPipeline.value.id)
    if (res.code === 200 && res.data) {
      nodeList.value = res.data.nodes || []
    }
  } finally {
    nodeLoading.value = false
  }
}

// ============ Pipeline 弹窗 ============
const pipelineDialogVisible = ref(false)
const pipelineDialogTitle = ref('新增 Pipeline')
const pipelineFormRef = ref<FormInstance>()
const pipelineIsEdit = ref(false)

const pipelineForm = reactive({
  id: null as number | null,
  pipelineName: '',
  pipelineCode: '',
  description: '',
  datasourceId: null as number | null,
  targetDatasourceId: null as number | null,
  scheduleCron: '',
  status: 1
})

const pipelineFormRules = {
  pipelineName: [{ required: true, message: '请输入 Pipeline 名称', trigger: 'blur' }],
  pipelineCode: [{ required: true, message: '请输入 Pipeline 编码', trigger: 'blur' }]
}

function handleAddPipeline() {
  pipelineIsEdit.value = false
  pipelineDialogTitle.value = '新增 Pipeline'
  Object.assign(pipelineForm, {
    id: null,
    pipelineName: '',
    pipelineCode: '',
    description: '',
    datasourceId: null,
    targetDatasourceId: null,
    scheduleCron: '',
    status: 1
  })
  pipelineDialogVisible.value = true
}

async function handleEditPipeline(row: any) {
  pipelineIsEdit.value = true
  pipelineDialogTitle.value = '编辑 Pipeline'
  try {
    const res: any = await getEtlPipelineDetail(row.id)
    if (res.code === 200 && res.data) {
      Object.assign(pipelineForm, {
        id: res.data.id,
        pipelineName: res.data.pipelineName,
        pipelineCode: res.data.pipelineCode || '',
        description: res.data.description || '',
        datasourceId: res.data.datasourceId ?? null,
        targetDatasourceId: res.data.targetDatasourceId ?? null,
        scheduleCron: res.data.scheduleCron || '',
        status: res.data.status ?? 1
      })
    }
  } catch (e) {
    Object.assign(pipelineForm, row)
  }
  pipelineDialogVisible.value = true
}

async function handleSubmitPipeline() {
  if (!pipelineFormRef.value) return
  await pipelineFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (pipelineIsEdit.value) {
        const res: any = await updateEtlPipeline(pipelineForm)
        if (res.code === 200) {
          ElMessage.success('更新成功')
          pipelineDialogVisible.value = false
          fetchPipelines()
        }
      } else {
        const res: any = await createEtlPipeline(pipelineForm)
        if (res.code === 200) {
          ElMessage.success('创建成功')
          pipelineDialogVisible.value = false
          fetchPipelines()
        }
      }
    } catch (e) {
      // handled by interceptor
    }
  })
}

async function handleDeletePipeline(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除 Pipeline "${row.pipelineName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res: any = await deleteEtlPipeline(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      if (currentPipeline.value && currentPipeline.value.id === row.id) {
        currentPipeline.value = null
        nodeList.value = []
      }
      fetchPipelines()
    }
  } catch {
    // cancelled
  }
}

async function handleExecute(row: any) {
  try {
    await ElMessageBox.confirm(`确定要立即执行 Pipeline "${row.pipelineName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '执行',
      cancelButtonText: '取消'
    })
    const res: any = await executeEtlPipeline(row.id)
    if (res.code === 200) {
      ElMessage.success('已触发执行，请到任务记录查看进度')
    }
  } catch {
    // cancelled
  }
}

// ============ 节点弹窗 ============
const nodeDialogVisible = ref(false)
const nodeDialogTitle = ref('新增节点')
const nodeFormRef = ref<FormInstance>()
const nodeIsEdit = ref(false)

const nodeForm = reactive({
  id: null as number | null,
  pipelineId: null as number | null,
  nodeName: '',
  nodeType: 'sql',
  dataSource: '',
  sqlText: '',
  orderNum: 1,
  status: 1
})

const nodeFormRules = {
  nodeName: [{ required: true, message: '请输入节点名称', trigger: 'blur' }],
  nodeType: [{ required: true, message: '请选择节点类型', trigger: 'change' }],
  sqlText: [{ required: true, message: '请输入 SQL 或脚本内容', trigger: 'blur' }]
}

function handleAddNode() {
  if (!currentPipeline.value) {
    ElMessage.warning('请先选择 Pipeline')
    return
  }
  nodeIsEdit.value = false
  nodeDialogTitle.value = '新增节点'
  Object.assign(nodeForm, {
    id: null,
    pipelineId: currentPipeline.value.id,
    nodeName: '',
    nodeType: 'sql',
    dataSource: '',
    sqlText: '',
    orderNum: nodeList.value.length + 1,
    status: 1
  })
  nodeDialogVisible.value = true
}

function handleEditNode(row: any) {
  nodeIsEdit.value = true
  nodeDialogTitle.value = '编辑节点'
  Object.assign(nodeForm, {
    ...row,
    pipelineId: currentPipeline.value?.id
  })
  nodeDialogVisible.value = true
}

async function handleSubmitNode() {
  if (!nodeFormRef.value) return
  await nodeFormRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      const payload = { ...nodeForm, pipelineId: currentPipeline.value?.id }
      let res: any
      if (nodeIsEdit.value) {
        res = await updateEtlPipeline({ node: payload })
      } else {
        res = await createEtlPipeline({ node: payload })
      }
      if (res.code === 200) {
        ElMessage.success(nodeIsEdit.value ? '更新成功' : '创建成功')
        nodeDialogVisible.value = false
        fetchNodes()
      }
    } catch (e) {
      // handled by interceptor
    }
  })
}

async function handleDeleteNode(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除节点 "${row.nodeName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res: any = await deleteEtlPipeline(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchNodes()
    }
  } catch {
    // cancelled
  }
}

onMounted(() => {
  fetchPipelines()
})
</script>

<style scoped>
.etl-layout {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}
.pipeline-panel {
  flex: 0 0 50%;
  max-width: 50%;
}
.node-panel {
  flex: 1;
  min-width: 0;
}
.panel-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
}
.current-name {
  font-size: 13px;
  color: var(--el-color-primary);
  font-weight: normal;
}
</style>
