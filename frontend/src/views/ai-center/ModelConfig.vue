<template>
  <div class="p-6">
    <div class="flex items-center justify-between mb-4">
      <h2 class="text-xl font-bold">模型管理</h2>
      <div class="flex gap-2">
        <el-select v-model="filterType" placeholder="按类型过滤" clearable style="width: 130px" @change="fetchList">
          <el-option label="对话模型" value="chat" />
          <el-option label="嵌入模型" value="embedding" />
        </el-select>
        <el-select v-model="filterProvider" placeholder="按供应商过滤" clearable style="width: 130px" @change="fetchList">
          <el-option v-for="p in providers" :key="p.id" :label="p.providerName" :value="p.providerCode" />
        </el-select>
        <el-button type="primary" @click="openDialog(null)">新增模型</el-button>
      </div>
    </div>

    <el-table :data="tableData.records" v-loading="loading" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="provider" label="供应商" width="110">
        <template #default="{ row }">
          <el-tag>{{ row.provider }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="modelName" label="模型名" min-width="160" />
      <el-table-column prop="modelType" label="类型" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="row.modelType === 'chat' ? 'primary' : 'success'">
            {{ row.modelType === 'chat' ? '对话' : '嵌入' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="baseUrl" label="Base URL" min-width="180" show-overflow-tooltip />
      <el-table-column prop="temperature" label="温度" width="80" />
      <el-table-column label="默认" width="70">
        <template #default="{ row }">
          <el-tag v-if="row.isDefault" type="danger" size="small">默认</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastTestAt" label="最后测试" width="170" />
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="testById(row.id)">测试</el-button>
          <el-button v-if="!row.isDefault" size="small" type="success" @click="setDefault(row.id)">设为默认</el-button>
          <el-button size="small" type="primary" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="mt-4 flex justify-end">
      <el-pagination v-model:current-page="pageNum" v-model:page-size="pageSize"
        :total="tableData.total" layout="total, prev, pager, next, sizes"
        :page-sizes="[10, 20, 50]" @current-change="fetchList" @size-change="fetchList" />
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑模型配置' : '新增模型配置'" width="600px">
      <el-form :model="form" :rules="formRules" ref="formRef" label-width="110px">
        <el-form-item label="供应商" prop="provider">
          <el-select v-model="form.provider" placeholder="请选择" style="width: 100%" @change="onProviderChange">
            <el-option v-for="p in providers" :key="p.id" :label="p.providerName" :value="p.providerCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="模型名" prop="modelName">
          <el-input v-model="form.modelName" placeholder="如 deepseek-chat / gpt-4o / qwen-plus" />
        </el-form-item>
        <el-form-item label="类型" prop="modelType">
          <el-radio-group v-model="form.modelType">
            <el-radio value="chat">对话模型</el-radio>
            <el-radio value="embedding">嵌入模型</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="Base URL" prop="baseUrl">
          <el-input v-model="form.baseUrl" placeholder="https://api.deepseek.com" />
        </el-form-item>
        <el-form-item label="API Key" prop="apiKey">
          <el-input v-model="form.apiKey" type="password" show-password placeholder="API Key" />
          <div class="text-xs text-gray-400 mt-1">编辑时如不修改则留空</div>
        </el-form-item>
        <el-form-item label="Temperature">
          <el-input-number v-model="form.temperature" :min="0" :max="2" :step="0.1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="最大Token">
          <el-input-number v-model="form.maxTokens" :min="100" :max="128000" style="width: 100%" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button @click="testForm">测试连接</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  listProviders, getModelPage, createModel, updateModel, deleteModel,
  setDefaultModel, testModel, testModelById,
  type AiModelConfig, type AiModelProvider
} from '@/api/aiModel'

const loading = ref(false)
const pageNum = ref(1)
const pageSize = ref(10)
const filterType = ref('')
const filterProvider = ref('')
const tableData = ref<{ records: AiModelConfig[]; total: number }>({ records: [], total: 0 })
const providers = ref<AiModelProvider[]>([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<AiModelConfig>({
  provider: '', modelName: '', modelType: 'chat', baseUrl: '', apiKey: '',
  temperature: 0.7, maxTokens: 4096, isDefault: 0, status: 1
})

const formRules: FormRules = {
  provider: [{ required: true, message: '请选择供应商', trigger: 'change' }],
  modelName: [{ required: true, message: '请输入模型名', trigger: 'blur' }],
  baseUrl: [{ required: true, message: '请输入 Base URL', trigger: 'blur' }]
}

async function fetchProviders() {
  try {
    providers.value = await listProviders()
  } catch (e) { console.warn(e) }
}

async function fetchList() {
  loading.value = true
  try {
    tableData.value = await getModelPage(pageNum.value, pageSize.value, filterType.value, filterProvider.value)
  } finally {
    loading.value = false
  }
}

function onProviderChange(code: string) {
  const p = providers.value.find(x => x.providerCode === code)
  if (p && p.defaultBaseUrl && !form.baseUrl) {
    form.baseUrl = p.defaultBaseUrl
  }
}

function openDialog(row: AiModelConfig | null) {
  isEdit.value = !!row?.id
  if (row) {
    Object.assign(form, row)
    form.apiKey = ''
  } else {
    Object.assign(form, {
      provider: '', modelName: '', modelType: 'chat', baseUrl: '', apiKey: '',
      temperature: 0.7, maxTokens: 4096, isDefault: 0, status: 1
    })
  }
  dialogVisible.value = true
}

async function handleSave() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateModel(form)
        ElMessage.success('更新成功')
      } else {
        await createModel(form)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      fetchList()
    } catch (e: any) {
      ElMessage.error(e?.message || '操作失败')
    }
  })
}

async function handleDelete(id: number) {
  await ElMessageBox.confirm('确定删除该模型配置吗？', '提示', { type: 'warning' })
  await deleteModel(id)
  ElMessage.success('删除成功')
  fetchList()
}

async function setDefault(id: number) {
  await setDefaultModel(id)
  ElMessage.success('已设为默认')
  fetchList()
}

async function testById(id: number) {
  try {
    const res = await testModelById(id)
    ElMessage[res.success ? 'success' : 'error'](res.message)
  } catch (e: any) {
    ElMessage.error(e?.message || '测试失败')
  }
}

async function testForm() {
  if (!form.apiKey) { ElMessage.warning('请输入 API Key'); return }
  try {
    const res = await testModel({
      provider: form.provider, apiKey: form.apiKey,
      baseUrl: form.baseUrl, modelName: form.modelName
    })
    ElMessage[res.success ? 'success' : 'error'](res.message)
  } catch (e: any) {
    ElMessage.error(e?.message || '测试失败')
  }
}

onMounted(() => {
  fetchProviders()
  fetchList()
})
</script>
