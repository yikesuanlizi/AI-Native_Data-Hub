<template>
  <div class="h-full flex flex-col">
    <div class="p-3 border-b flex items-center justify-between gap-3">
      <div class="flex items-center gap-2">
        <el-select v-model="selectedDatasource" placeholder="选择数据源" style="width: 200px" @change="onDatasourceChange">
          <el-option v-for="ds in datasourceList" :key="ds.id" :label="ds.datasourceName" :value="ds.id" />
        </el-select>
        <el-button :icon="Refresh" circle @click="formatSql" />
      </div>
      <div class="flex items-center gap-2">
        <AiModeSwitch />
        <el-button type="primary" @click="handleExecute">执行</el-button>
        <el-button v-if="appStore.aiMode" type="success" @click="handleExplain">AI 解释</el-button>
      </div>
    </div>

    <div class="flex-1 flex">
      <div class="w-1/2 border-r flex flex-col">
        <div class="text-xs text-gray-500 px-3 py-1 bg-gray-50">SQL 编辑器</div>
        <el-input v-model="sql" type="textarea" :autosize="{ minRows: 15, maxRows: 30 }"
          placeholder="输入 SQL 语句..." class="flex-1 !border-0" />
      </div>
      <div class="w-1/2 flex flex-col">
        <div class="text-xs text-gray-500 px-3 py-1 bg-gray-50">结果 / 历史</div>
        <el-tabs v-model="activeTab" class="flex-1">
          <el-tab-pane label="结果" name="result">
            <div v-if="!result" class="p-4 text-gray-400 text-center">执行 SQL 查看结果</div>
            <div v-else class="p-2">
              <div v-if="result.success" class="text-sm text-gray-600 mb-2">
                共 {{ result.rowCount || 0 }} 行，耗时 {{ result.costMs }}ms
              </div>
              <div v-else class="text-red-500 text-sm mb-2">{{ result.error }}</div>
              <el-table v-if="result.success && result.columns" :data="result.rows || []" border size="small" max-height="400">
                <el-table-column v-for="col in result.columns" :key="col" :prop="col" :label="col" min-width="100" />
              </el-table>
            </div>
          </el-tab-pane>
          <el-tab-pane label="历史" name="history">
            <el-table :data="historyList.records" size="small" border>
              <el-table-column prop="sqlText" label="SQL" show-overflow-tooltip />
              <el-table-column prop="sqlType" label="类型" width="80" />
              <el-table-column prop="costMs" label="耗时(ms)" width="80" />
              <el-table-column prop="executedAt" label="时间" width="160" />
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <el-drawer v-model="aiDrawerVisible" title="AI 解释" size="50%">
      <div v-if="aiLoading" class="text-center py-10">
        <el-icon class="animate-spin" :size="32"><Loading /></el-icon>
        <div class="mt-2 text-gray-500">AI 正在分析...</div>
      </div>
      <div v-else class="whitespace-pre-wrap text-gray-700">{{ aiResult }}</div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Loading } from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'
import AiModeSwitch from '@/components/ai/AiModeSwitch.vue'
import { executeSql, getSqlHistory, type SqlExecuteResult } from '@/api/sqlStudio'
import { getDatasourcePage } from '@/api/datasource'
import { explainSql } from '@/api/ai'

const appStore = useAppStore()
const sql = ref('SELECT 1 AS hello;')
const activeTab = ref('result')
const result = ref<SqlExecuteResult | null>(null)
const datasourceList = ref<any[]>([])
const selectedDatasource = ref<number>()
const historyList = ref<{ records: any[]; total: number }>({ records: [], total: 0 })
const aiDrawerVisible = ref(false)
const aiLoading = ref(false)
const aiResult = ref('')

async function fetchDatasources() {
  try {
    const res = await getDatasourcePage(1, 100)
    datasourceList.value = res.records
    if (res.records.length > 0) selectedDatasource.value = res.records[0].id
  } catch (e) { console.warn(e) }
}

async function fetchHistory() {
  if (!selectedDatasource.value) return
  try {
    historyList.value = await getSqlHistory(1, 20, selectedDatasource.value)
  } catch (e) { console.warn(e) }
}

function onDatasourceChange() {
  fetchHistory()
}

async function handleExecute() {
  if (!selectedDatasource.value) { ElMessage.warning('请先选择数据源'); return }
  try {
    result.value = await executeSql({ datasourceId: selectedDatasource.value, sql: sql.value })
    activeTab.value = 'result'
    if (result.value.success) fetchHistory()
  } catch (e: any) {
    ElMessage.error(e?.message || '执行失败')
  }
}

function formatSql() {
  ElMessage.info('SQL 格式化：待接入')
}

async function handleExplain() {
  aiDrawerVisible.value = true
  aiLoading.value = true
  aiResult.value = ''
  try {
    const res = await explainSql(sql.value)
    aiResult.value = res.content || '暂无结果'
  } catch (e: any) {
    aiResult.value = '解释失败: ' + (e?.message || '')
  } finally {
    aiLoading.value = false
  }
}

onMounted(() => {
  fetchDatasources()
})
</script>

<style scoped>
:deep(.el-textarea__inner) {
  font-family: 'Monaco', 'Menlo', monospace;
  border: none;
}
</style>
