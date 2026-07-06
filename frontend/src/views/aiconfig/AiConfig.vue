<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">AI 配置中心</h2>
      <el-button type="primary" :icon="Plus" @click="handleAdd">
        新增模型配置
      </el-button>
    </div>

    <el-row :gutter="20" class="config-row">
      <el-col :lg="16" :md="24" :sm="24" :xs="24">
        <div class="card-wrapper">
          <div class="card-header">
            <h3>模型配置列表</h3>
            <div class="ai-mode-switch">
              <span class="label">AI 模式</span>
              <el-switch
                v-model="aiModeEnabled"
                active-text="开"
                inactive-text="关"
                inline-prompt
                @change="handleAiModeChange"
              />
            </div>
          </div>

          <el-table :data="modelList" v-loading="loading" stripe>
            <el-table-column prop="providerName" label="服务商" width="120" />
            <el-table-column prop="modelName" label="模型名称" min-width="140" />
            <el-table-column prop="baseUrl" label="Base URL" min-width="200" show-overflow-tooltip />
            <el-table-column prop="modelType" label="类型" width="100">
              <template #default="{ row }">
                <el-tag size="small" :type="row.modelType === 'llm' ? 'primary' : 'success'">
                  {{ row.modelType === 'llm' ? '大模型' : '嵌入模型' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="isDefault" label="默认" width="80">
              <template #default="{ row }">
                <el-tag v-if="row.isDefault === 1" type="warning" size="small">默认</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="80">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                  {{ row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="240" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link size="small" @click="handleTest(row)">
                  测试
                </el-button>
                <el-button type="primary" link size="small" @click="handleSetDefault(row)" v-if="row.isDefault !== 1">
                  设为默认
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
        </div>
      </el-col>

      <el-col :lg="8" :md="24" :sm="24" :xs="24">
        <div class="card-wrapper">
          <div class="card-header">
            <h3>AI 策略配置</h3>
          </div>
          <div class="strategy-config">
            <div class="strategy-item">
              <div class="strategy-info">
                <div class="strategy-name">缓存层</div>
                <div class="strategy-desc">优先使用本地缓存，0成本</div>
              </div>
              <el-switch v-model="strategyConfig.cacheEnabled" />
            </div>
            <div class="strategy-item">
              <div class="strategy-info">
                <div class="strategy-name">规则引擎</div>
                <div class="strategy-desc">预定义规则匹配，无AI成本</div>
              </div>
              <el-switch v-model="strategyConfig.ruleEnabled" />
            </div>
            <div class="strategy-item">
              <div class="strategy-info">
                <div class="strategy-name">小模型</div>
                <div class="strategy-desc">轻量模型处理简单任务</div>
              </div>
              <el-switch v-model="strategyConfig.smallModelEnabled" />
            </div>
            <div class="strategy-item">
              <div class="strategy-info">
                <div class="strategy-name">大模型</div>
                <div class="strategy-desc">复杂任务使用大模型</div>
              </div>
              <el-switch v-model="strategyConfig.llmEnabled" />
            </div>

            <el-divider />

            <div class="cost-control">
              <div class="cost-title">成本控制</div>
              <div class="cost-item">
                <span>每日调用上限</span>
                <el-input-number v-model="strategyConfig.dailyLimit" :min="0" :max="100000" size="small" />
              </div>
              <div class="cost-item">
                <span>单请求超时(s)</span>
                <el-input-number v-model="strategyConfig.timeout" :min="1" :max="300" size="small" />
              </div>
              <div class="cost-item">
                <span>最大Token数</span>
                <el-input-number v-model="strategyConfig.maxTokens" :min="100" :max="32000" step="100" size="small" />
              </div>
            </div>

            <el-button type="primary" style="width: 100%; margin-top: 16px" @click="saveStrategy">
              保存策略配置
            </el-button>
          </div>
        </div>
      </el-col>
    </el-row>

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
        <el-form-item label="服务商" prop="providerName">
          <el-select v-model="form.providerName" placeholder="请选择服务商" style="width: 100%">
            <el-option label="OpenAI" value="OpenAI" />
            <el-option label="Azure OpenAI" value="Azure" />
            <el-option label="智谱AI" value="ZhipuAI" />
            <el-option label="通义千问" value="Qwen" />
            <el-option label="文心一言" value="Ernie" />
            <el-option label="DeepSeek" value="DeepSeek" />
            <el-option label="Ollama" value="Ollama" />
            <el-option label="其他" value="Other" />
          </el-select>
        </el-form-item>
        <el-form-item label="模型名称" prop="modelName">
          <el-input v-model="form.modelName" placeholder="如: gpt-3.5-turbo" />
        </el-form-item>
        <el-form-item label="模型类型" prop="modelType">
          <el-radio-group v-model="form.modelType">
            <el-radio value="llm">大模型</el-radio>
            <el-radio value="embedding">嵌入模型</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="Base URL" prop="baseUrl">
          <el-input v-model="form.baseUrl" placeholder="https://api.openai.com/v1" />
        </el-form-item>
        <el-form-item label="API Key" prop="plainApiKey">
          <el-input v-model="form.plainApiKey" type="password" show-password placeholder="请输入 API Key" />
        </el-form-item>
        <el-form-item label="模型描述">
          <el-input v-model="form.modelDesc" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'

const appStore = useAppStore()
const aiModeEnabled = computed({
  get: () => appStore.aiModeEnabled,
  set: (val: boolean) => appStore.setAiModeEnabled(val)
})

const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('新增模型配置')
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const modelList = ref<any[]>([
  {
    id: 1,
    providerName: 'OpenAI',
    modelName: 'gpt-3.5-turbo',
    baseUrl: 'https://api.openai.com/v1',
    modelType: 'llm',
    isDefault: 1,
    status: 1
  },
  {
    id: 2,
    providerName: 'ZhipuAI',
    modelName: 'glm-4',
    baseUrl: 'https://open.bigmodel.cn/api/paas/v4',
    modelType: 'llm',
    isDefault: 0,
    status: 1
  },
  {
    id: 3,
    providerName: 'Ollama',
    modelName: 'bge-m3',
    baseUrl: 'http://localhost:11434',
    modelType: 'embedding',
    isDefault: 0,
    status: 0
  }
])

const strategyConfig = reactive({
  cacheEnabled: true,
  ruleEnabled: true,
  smallModelEnabled: false,
  llmEnabled: true,
  dailyLimit: 1000,
  timeout: 30,
  maxTokens: 4096
})

const form = reactive({
  id: null as number | null,
  providerName: 'OpenAI',
  modelName: '',
  modelType: 'llm',
  baseUrl: 'https://api.openai.com/v1',
  plainApiKey: '',
  modelDesc: '',
  status: 1
})

const formRules = {
  providerName: [{ required: true, message: '请选择服务商', trigger: 'change' }],
  modelName: [{ required: true, message: '请输入模型名称', trigger: 'blur' }],
  modelType: [{ required: true, message: '请选择模型类型', trigger: 'change' }],
  baseUrl: [{ required: true, message: '请输入 Base URL', trigger: 'blur' }],
  plainApiKey: [{ required: true, message: '请输入 API Key', trigger: 'blur' }]
}

function handleAiModeChange(val: boolean) {
  ElMessage.success(`AI 模式已${val ? '开启' : '关闭'}`)
}

function handleAdd() {
  isEdit.value = false
  dialogTitle.value = '新增模型配置'
  Object.assign(form, {
    id: null,
    providerName: 'OpenAI',
    modelName: '',
    modelType: 'llm',
    baseUrl: 'https://api.openai.com/v1',
    plainApiKey: '',
    modelDesc: '',
    status: 1
  })
  dialogVisible.value = true
}

function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑模型配置'
  Object.assign(form, {
    ...row,
    plainApiKey: ''
  })
  dialogVisible.value = true
}

async function handleTest(row: any) {
  ElMessage.info('测试连接...')
  setTimeout(() => {
    ElMessage.success('连接测试成功')
  }, 1000)
}

async function handleTestConnection() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      ElMessage.info('测试连接...')
      setTimeout(() => {
        ElMessage.success('连接测试成功')
      }, 1000)
    }
  })
}

async function handleSetDefault(row: any) {
  try {
    await ElMessageBox.confirm(`确定将 "${row.modelName}" 设为默认模型吗？`, '提示', {
      type: 'warning'
    })
    modelList.value.forEach(m => m.isDefault = 0)
    row.isDefault = 1
    ElMessage.success('设置成功')
  } catch {
    // cancelled
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (isEdit.value) {
        const idx = modelList.value.findIndex(m => m.id === form.id)
        if (idx > -1) {
          Object.assign(modelList.value[idx], form)
        }
        ElMessage.success('更新成功')
      } else {
        modelList.value.unshift({
          ...form,
          id: Date.now(),
          isDefault: 0
        })
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
    }
  })
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(`确定删除模型 "${row.modelName}" 吗？`, '提示', {
      type: 'warning'
    })
    const idx = modelList.value.findIndex(m => m.id === row.id)
    if (idx > -1) {
      modelList.value.splice(idx, 1)
    }
    ElMessage.success('删除成功')
  } catch {
    // cancelled
  }
}

function saveStrategy() {
  ElMessage.success('策略配置已保存')
}

onMounted(() => {
  // fetch data
})
</script>

<style scoped>
.config-row {
  display: flex;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.ai-mode-switch {
  display: flex;
  align-items: center;
  gap: 10px;
}

.ai-mode-switch .label {
  font-size: 14px;
  color: #606266;
}

.strategy-config {
  padding: 8px 0;
}

.strategy-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f2f5;
}

.strategy-item:last-child {
  border-bottom: none;
}

.strategy-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.strategy-desc {
  font-size: 12px;
  color: #909399;
}

.cost-control {
  margin-top: 8px;
}

.cost-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.cost-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-size: 14px;
  color: #606266;
}

@media (max-width: 1200px) {
  .config-row {
    flex-direction: column;
  }
}
</style>
