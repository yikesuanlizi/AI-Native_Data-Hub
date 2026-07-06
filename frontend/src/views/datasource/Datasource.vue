<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">数据源管理</h2>
      <el-button type="primary" :icon="Plus" @click="handleAdd">
        新增数据源
      </el-button>
    </div>

    <div class="card-wrapper">
      <div class="filter-bar">
        <el-input
          v-model="queryForm.keyword"
          placeholder="搜索数据源名称"
          clearable
          :prefix-icon="Search"
          style="width: 240px"
          @keyup.enter="fetchList"
        />
        <el-select
          v-model="queryForm.sourceType"
          placeholder="数据源类型"
          clearable
          style="width: 160px"
        >
          <el-option label="PostgreSQL" value="postgresql" />
          <el-option label="MySQL" value="mysql" />
          <el-option label="Oracle" value="oracle" />
          <el-option label="ClickHouse" value="clickhouse" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="fetchList">查询</el-button>
        <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
      </div>

      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="sourceName" label="数据源名称" min-width="160" />
        <el-table-column prop="sourceType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getTypeColor(row.sourceType)">
              {{ getTypeLabel(row.sourceType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="host" label="主机" min-width="140" />
        <el-table-column prop="port" label="端口" width="80" />
        <el-table-column prop="databaseName" label="数据库" min-width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleTest(row)">
              测试连接
            </el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryForm.pageNum"
          v-model:page-size="queryForm.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchList"
          @current-change="fetchList"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="数据源名称" prop="sourceName">
          <el-input v-model="form.sourceName" placeholder="请输入数据源名称" />
        </el-form-item>
        <el-form-item label="数据源类型" prop="sourceType">
          <el-select v-model="form.sourceType" placeholder="请选择数据源类型" style="width: 100%">
            <el-option label="PostgreSQL" value="postgresql" />
            <el-option label="MySQL" value="mysql" />
            <el-option label="Oracle" value="oracle" />
            <el-option label="ClickHouse" value="clickhouse" />
          </el-select>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="16">
            <el-form-item label="主机" prop="host">
              <el-input v-model="form.host" placeholder="如: localhost" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="端口" prop="port">
              <el-input-number v-model="form.port" :min="1" :max="65535" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="数据库名" prop="databaseName">
          <el-input v-model="form.databaseName" placeholder="请输入数据库名称" />
        </el-form-item>
        <el-form-item label="Schema" prop="schemaName">
          <el-input v-model="form.schemaName" placeholder="选填，默认 public" />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入数据库用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="plainPassword">
          <el-input v-model="form.plainPassword" type="password" show-password placeholder="请输入密码" />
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
        <el-button type="info" @click="handleTestConnection">测试连接</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus, Search, Refresh } from '@element-plus/icons-vue'
import {
  getDatasourcePage,
  createDatasource,
  updateDatasource,
  deleteDatasource,
  testDatasource,
  getDatasourceDetail
} from '@/api/datasource'

const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('新增数据源')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  sourceType: ''
})

const form = reactive({
  id: null as number | null,
  sourceName: '',
  sourceType: 'postgresql',
  host: 'localhost',
  port: 5432,
  databaseName: '',
  schemaName: 'public',
  username: '',
  plainPassword: '',
  status: 1,
  remark: ''
})

const formRules = {
  sourceName: [{ required: true, message: '请输入数据源名称', trigger: 'blur' }],
  sourceType: [{ required: true, message: '请选择数据源类型', trigger: 'change' }],
  host: [{ required: true, message: '请输入主机地址', trigger: 'blur' }],
  port: [{ required: true, message: '请输入端口', trigger: 'blur' }],
  databaseName: [{ required: true, message: '请输入数据库名称', trigger: 'blur' }],
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }]
}

function getTypeLabel(type: string) {
  const map: Record<string, string> = {
    postgresql: 'PostgreSQL',
    mysql: 'MySQL',
    oracle: 'Oracle',
    clickhouse: 'ClickHouse'
  }
  return map[type] || type
}

function getTypeColor(type: string) {
  const map: Record<string, string> = {
    postgresql: 'primary',
    mysql: 'success',
    oracle: 'warning',
    clickhouse: 'info'
  }
  return map[type] || ''
}

async function fetchList() {
  loading.value = true
  try {
    const res: any = await getDatasourcePage(queryForm)
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } finally {
    loading.value = false
  }
}

function resetQuery() {
  queryForm.keyword = ''
  queryForm.sourceType = ''
  queryForm.pageNum = 1
  fetchList()
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增数据源'
  Object.assign(form, {
    id: null,
    sourceName: '',
    sourceType: 'postgresql',
    host: 'localhost',
    port: 5432,
    databaseName: '',
    schemaName: 'public',
    username: '',
    plainPassword: '',
    status: 1,
    remark: ''
  })
  dialogVisible.value = true
}

async function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑数据源'
  try {
    const res: any = await getDatasourceDetail(row.id)
    if (res.code === 200 && res.data) {
      Object.assign(form, {
        ...res.data,
        plainPassword: res.data.plainApiKey || ''
      })
    }
  } catch (e) {
    Object.assign(form, row)
  }
  dialogVisible.value = true
}

async function handleTest(row: any) {
  try {
    const res: any = await testDatasource(row)
    if (res.code === 200) {
      ElMessage.success('连接测试成功')
    }
  } catch (e) {
    // error handled by interceptor
  }
}

async function handleTestConnection() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const res: any = await testDatasource(form)
        if (res.code === 200) {
          ElMessage.success('连接测试成功')
        }
      } catch (e) {
        // error handled by interceptor
      }
    }
  })
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          const res: any = await updateDatasource(form)
          if (res.code === 200) {
            ElMessage.success('更新成功')
            dialogVisible.value = false
            fetchList()
          }
        } else {
          const res: any = await createDatasource(form)
          if (res.code === 200) {
            ElMessage.success('创建成功')
            dialogVisible.value = false
            fetchList()
          }
        }
      } catch (e) {
        // error handled by interceptor
      }
    }
  })
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定要删除数据源 "${row.sourceName}" 吗？`, '提示', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    const res: any = await deleteDatasource(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    }
  } catch {
    // cancelled
  }
}

onMounted(() => {
  fetchList()
})
</script>

<style scoped>
</style>
