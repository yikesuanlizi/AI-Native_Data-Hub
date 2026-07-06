<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">数仓建模</h2>
      <el-button type="primary" :icon="Plus" @click="handleAdd">
        新增模型
      </el-button>
    </div>

    <div class="card-wrapper">
      <el-tabs v-model="activeLayer" @tab-change="handleLayerChange">
        <el-tab-pane label="ODS 原始层" name="ods" />
        <el-tab-pane label="DWD 明细层" name="dwd" />
        <el-tab-pane label="DWS 汇总层" name="dws" />
        <el-tab-pane label="ADS 应用层" name="ads" />
        <el-tab-pane label="DDL 历史" name="ddl" />
      </el-tabs>

      <!-- 模型列表 -->
      <template v-if="activeLayer !== 'ddl'">
        <div class="filter-bar">
          <el-input
            v-model="modelQuery.keyword"
            placeholder="搜索模型名称 / 表名"
            clearable
            :prefix-icon="Search"
            style="width: 240px"
            @keyup.enter="fetchModels"
          />
          <el-select v-model="modelQuery.status" placeholder="状态" clearable style="width: 140px">
            <el-option label="草稿" :value="0" />
            <el-option label="已发布" :value="1" />
            <el-option label="已下线" :value="2" />
          </el-select>
          <el-button type="primary" :icon="Search" @click="fetchModels">查询</el-button>
          <el-button :icon="Refresh" @click="resetModelQuery">重置</el-button>
        </div>

        <el-table :data="modelList" v-loading="modelLoading" stripe>
          <el-table-column prop="modelName" label="模型名称" min-width="160" />
          <el-table-column prop="tableName" label="物理表名" min-width="160" />
          <el-table-column prop="layer" label="分层" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="getLayerType(row.layer)">
                {{ getLayerLabel(row.layer) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="domain" label="业务域" width="120" />
          <el-table-column prop="owner" label="负责人" width="120" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getModelStatusType(row.status)" size="small">
                {{ getModelStatusLabel(row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="updateTime" label="更新时间" width="180" />
          <el-table-column label="操作" width="240" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleGenDdl(row)">生成 DDL</el-button>
              <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
              <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="modelQuery.pageNum"
            v-model:page-size="modelQuery.pageSize"
            :total="modelTotal"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchModels"
            @current-change="fetchModels"
          />
        </div>
      </template>

      <!-- DDL 历史 -->
      <template v-else>
        <div class="filter-bar">
          <el-input
            v-model="ddlQuery.tableName"
            placeholder="表名搜索"
            clearable
            :prefix-icon="Search"
            style="width: 240px"
            @keyup.enter="fetchDdlHistory"
          />
          <el-button type="primary" :icon="Search" @click="fetchDdlHistory">查询</el-button>
          <el-button :icon="Refresh" @click="resetDdlQuery">重置</el-button>
        </div>

        <el-table :data="ddlList" v-loading="ddlLoading" stripe>
          <el-table-column prop="tableName" label="表名" min-width="160" />
          <el-table-column prop="layer" label="分层" width="100">
            <template #default="{ row }">
              <el-tag size="small" :type="getLayerType(row.layer)">
                {{ getLayerLabel(row.layer) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="version" label="版本" width="100" />
          <el-table-column prop="operator" label="操作人" width="120" />
          <el-table-column prop="operateType" label="操作类型" width="120">
            <template #default="{ row }">
              <el-tag :type="row.operateType === 'CREATE' ? 'success' : 'warning'" size="small">
                {{ row.operateType }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="执行时间" width="180" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="handleViewDdl(row)">查看 DDL</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="ddlQuery.pageNum"
            v-model:page-size="ddlQuery.pageSize"
            :total="ddlTotal"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="fetchDdlHistory"
            @current-change="fetchDdlHistory"
          />
        </div>
      </template>
    </div>

    <!-- 模型弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="720px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="模型名称" prop="modelName">
              <el-input v-model="form.modelName" placeholder="请输入模型名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="物理表名" prop="tableName">
              <el-input v-model="form.tableName" placeholder="如: dwd_user_log" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="分层" prop="layer">
              <el-select v-model="form.layer" placeholder="请选择分层" style="width: 100%">
                <el-option label="ODS 原始层" value="ods" />
                <el-option label="DWD 明细层" value="dwd" />
                <el-option label="DWS 汇总层" value="dws" />
                <el-option label="ADS 应用层" value="ads" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="业务域">
              <el-input v-model="form.domain" placeholder="如: 用户域" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="12">
            <el-form-item label="负责人">
              <el-input v-model="form.owner" placeholder="负责人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option label="草稿" :value="0" />
                <el-option label="已发布" :value="1" />
                <el-option label="已下线" :value="2" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="字段定义">
          <el-input
            v-model="form.fieldConfig"
            type="textarea"
            :rows="5"
            placeholder="JSON 格式字段定义"
          />
        </el-form-item>
        <el-form-item label="DDL 语句">
          <el-input
            v-model="form.ddl"
            type="textarea"
            :rows="6"
            placeholder="CREATE TABLE ... DDL 语句"
          />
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

    <!-- DDL 详情 -->
    <el-dialog v-model="ddlDialogVisible" title="DDL 详情" width="800px" destroy-on-close>
      <pre class="ddl-detail">{{ ddlDialogContent }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  pageWarehouses,
  getWarehouseDetail,
  createWarehouse,
  updateWarehouse,
  deleteWarehouse,
  generateDdl,
  pageWarehouseDdlHistory
} from '@/api/warehouse'

const activeLayer = ref<string>('ods')

// ============ 模型列表 ============
const modelLoading = ref(false)
const modelList = ref<any[]>([])
const modelTotal = ref(0)

const modelQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  layer: 'ods',
  status: '' as number | string
})

async function fetchModels() {
  modelLoading.value = true
  try {
    const params = { ...modelQuery, layer: activeLayer.value !== 'ddl' ? activeLayer.value : 'ods' }
    const res: any = await pageWarehouses(params)
    if (res.code === 200 && res.data) {
      modelList.value = res.data.records || []
      modelTotal.value = res.data.total || 0
    }
  } finally {
    modelLoading.value = false
  }
}

function resetModelQuery() {
  modelQuery.keyword = ''
  modelQuery.status = ''
  modelQuery.pageNum = 1
  fetchModels()
}

function handleLayerChange(name: any) {
  if (name === 'ddl') {
    fetchDdlHistory()
  } else {
    modelQuery.layer = name
    modelQuery.pageNum = 1
    fetchModels()
  }
}

function getLayerLabel(layer: string) {
  const map: Record<string, string> = { ods: 'ODS', dwd: 'DWD', dws: 'DWS', ads: 'ADS' }
  return map[layer] || layer?.toUpperCase()
}

function getLayerType(layer: string) {
  const map: Record<string, string> = { ods: 'info', dwd: 'primary', dws: 'warning', ads: 'success' }
  return map[layer] || ''
}

function getModelStatusLabel(status: number) {
  const map: Record<number, string> = { 0: '草稿', 1: '已发布', 2: '已下线' }
  return map[status] ?? '未知'
}

function getModelStatusType(status: number) {
  const map: Record<number, string> = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[status] ?? ''
}

// ============ 模型弹窗 ============
const dialogVisible = ref(false)
const dialogTitle = ref('新增模型')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const form = reactive({
  id: null as number | null,
  modelName: '',
  tableName: '',
  layer: 'ods',
  domain: '',
  owner: '',
  status: 0,
  fieldConfig: '',
  ddl: '',
  description: ''
})

const formRules = {
  modelName: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  tableName: [{ required: true, message: '请输入物理表名', trigger: 'blur' }],
  layer: [{ required: true, message: '请选择分层', trigger: 'change' }]
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增模型'
  Object.assign(form, {
    id: null,
    modelName: '',
    tableName: '',
    layer: activeLayer.value === 'ddl' ? 'ods' : activeLayer.value,
    domain: '',
    owner: '',
    status: 0,
    fieldConfig: '',
    ddl: '',
    description: ''
  })
  dialogVisible.value = true
}

async function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑模型'
  try {
    const res: any = await getWarehouseDetail(row.id)
    if (res.code === 200 && res.data) {
      Object.assign(form, {
        id: res.data.id,
        modelName: res.data.modelName,
        tableName: res.data.tableName,
        layer: res.data.layer,
        domain: res.data.domain || '',
        owner: res.data.owner || '',
        status: res.data.status ?? 0,
        fieldConfig: res.data.fieldConfig ? JSON.stringify(res.data.fieldConfig, null, 2) : '',
        ddl: res.data.ddl || '',
        description: res.data.description || ''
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
        const res: any = await updateWarehouse(form)
        if (res.code === 200) {
          ElMessage.success('更新成功')
          dialogVisible.value = false
          fetchModels()
        }
      } else {
        const res: any = await createWarehouse(form)
        if (res.code === 200) {
          ElMessage.success('创建成功')
          dialogVisible.value = false
          fetchModels()
        }
      }
    } catch (e) {
      // handled by interceptor
    }
  })
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除模型 "${row.modelName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res: any = await deleteWarehouse(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchModels()
    }
  } catch {
    // cancelled
  }
}

async function handleGenDdl(row: any) {
  try {
    const res: any = await generateDdl(row.id)
    if (res.code === 200 && res.data) {
      ElMessage.success('DDL 已生成')
      ddlDialogContent.value = res.data.ddl || res.data
      ddlDialogVisible.value = true
    }
  } catch (e) {
    // handled by interceptor
  }
}

// ============ DDL 历史 ============
const ddlLoading = ref(false)
const ddlList = ref<any[]>([])
const ddlTotal = ref(0)

const ddlQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  tableName: ''
})

async function fetchDdlHistory() {
  ddlLoading.value = true
  try {
    const res: any = await pageWarehouseDdlHistory(ddlQuery)
    if (res.code === 200 && res.data) {
      ddlList.value = res.data.records || []
      ddlTotal.value = res.data.total || 0
    }
  } finally {
    ddlLoading.value = false
  }
}

function resetDdlQuery() {
  ddlQuery.tableName = ''
  ddlQuery.pageNum = 1
  fetchDdlHistory()
}

const ddlDialogVisible = ref(false)
const ddlDialogContent = ref('')

function handleViewDdl(row: any) {
  ddlDialogContent.value = row.ddl || row.ddlContent || '（无 DDL 内容）'
  ddlDialogVisible.value = true
}

onMounted(() => {
  fetchModels()
})
</script>

<style scoped>
.ddl-detail {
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
