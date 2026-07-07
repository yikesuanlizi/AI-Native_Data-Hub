<template>
  <div class="sql-studio">
    <div class="studio-header">
      <div class="header-left">
        <span class="studio-title">SQL Studio</span>
      </div>
      <div class="header-right">
        <el-select
          v-model="selectedDatasourceId"
          placeholder="选择数据源"
          style="width: 220px"
          @change="handleDatasourceChange"
        >
          <el-option
            v-for="item in datasourceList"
            :key="item.id"
            :label="item.sourceName"
            :value="item.id"
          />
        </el-select>
        <el-button type="primary" :icon="VideoPlay" @click="handleExecute">
          执行 (Ctrl+Enter)
        </el-button>
        <el-button :icon="Refresh" @click="handleFormat">格式化</el-button>
        <el-button :icon="Clock" @click="openHistory">历史记录</el-button>
        <el-divider direction="vertical" v-if="aiModeEnabled && appStore.aiEnabled" />
        <el-button
          v-if="aiModeEnabled && appStore.aiEnabled"
          type="success"
          plain
          @click="handleAiSkill('sql-explain')"
          :loading="aiLoading && aiAction === 'sql-explain'"
        >
          AI 解释
        </el-button>
        <el-button
          v-if="aiModeEnabled && appStore.aiEnabled"
          type="warning"
          plain
          @click="handleAiSkill('sql-optimize')"
          :loading="aiLoading && aiAction === 'sql-optimize'"
        >
          AI 优化
        </el-button>
        <el-button
          v-if="aiModeEnabled && appStore.aiEnabled"
          type="info"
          plain
          @click="handleAiSkill('sql-review')"
          :loading="aiLoading && aiAction === 'sql-review'"
        >
          AI 审查
        </el-button>
      </div>
    </div>

    <div class="studio-body">
      <div class="sql-editor-panel">
        <div class="panel-header">
          <span class="panel-title">SQL 编辑器</span>
          <span class="panel-tip">
            {{ aiModeEnabled && appStore.aiEnabled ? 'AI 模式已开启 - 智能助手可用' : (appStore.aiEnabled ? '规则模式 - 可在顶部切换 AI 模式' : 'AI 服务未启用') }}
          </span>
        </div>
        <textarea
          ref="editorRef"
          v-model="sqlContent"
          class="sql-editor"
          placeholder="在此输入 SQL 语句...
支持快捷键:
- Ctrl+Enter: 执行 SQL
- Ctrl+S: 保存"
          @keydown.ctrl.enter.prevent="handleExecute"
          @keydown.ctrl.s.prevent="handleSave"
        />
      </div>

      <div class="result-panel">
        <el-tabs v-model="activeTab" class="result-tabs">
          <el-tab-pane label="查询结果" name="result">
            <div class="result-content" v-loading="executing">
              <div v-if="execResult" class="result-summary">
                <el-tag :type="execResult.success ? 'success' : 'danger'" size="small">
                  {{ execResult.success ? '成功' : '失败' }}
                </el-tag>
                <el-tag v-if="execResult.sqlType" size="small" type="info">{{ execResult.sqlType }}</el-tag>
                <span v-if="execResult.success" class="result-meta">
                  {{ execResult.message }} | 耗时 {{ execResult.executeTime }}ms
                </span>
                <span v-else class="result-error">{{ execResult.errorMessage }}</span>
              </div>
              <el-empty v-if="!execResult || !execResult.success || !execResult.rows || execResult.rows.length === 0" description="暂无数据" />
              <el-table v-else :data="execResult.rows" border size="small" max-height="400">
                <el-table-column
                  v-for="col in execResult.columns"
                  :key="col"
                  :prop="col"
                  :label="col"
                  min-width="120"
                  show-overflow-tooltip
                />
              </el-table>
            </div>
          </el-tab-pane>
          <el-tab-pane label="执行历史" name="history">
            <div class="result-content" v-loading="historyLoading">
              <el-empty v-if="historyList.length === 0" description="暂无历史记录" />
              <el-table v-else :data="historyList" size="small">
                <el-table-column prop="sqlContent" label="SQL语句" min-width="300" show-overflow-tooltip />
                <el-table-column prop="sqlType" label="类型" width="80" />
                <el-table-column prop="executeTime" label="耗时(ms)" width="100" />
                <el-table-column prop="executeStatus" label="状态" width="80">
                  <template #default="{ row }">
                    <el-tag :type="row.executeStatus === 1 ? 'success' : 'danger'" size="small">
                      {{ row.executeStatus === 1 ? '成功' : '失败' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="时间" width="160" />
              </el-table>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- SQL 历史抽屉 -->
    <el-drawer
      v-model="historyVisible"
      title="SQL 历史记录"
      size="60%"
    >
      <el-table :data="historyList" size="small" v-loading="historyLoading">
        <el-table-column prop="sqlContent" label="SQL语句" min-width="400" show-overflow-tooltip />
        <el-table-column prop="sqlType" label="类型" width="80" />
        <el-table-column prop="executeTime" label="耗时(ms)" width="100" />
        <el-table-column prop="executeStatus" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.executeStatus === 1 ? 'success' : 'danger'" size="small">
              {{ row.executeStatus === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="180" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="useHistory(row)">
              使用
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-drawer>

    <!-- AI 结果抽屉 -->
    <el-drawer
      v-model="aiDrawerVisible"
      :title="aiDrawerTitle"
      size="50%"
    >
      <div v-if="aiLoading" class="ai-loading">
        <el-icon class="is-loading" :size="32"><Loading /></el-icon>
        <div class="ai-loading-text">AI 正在分析...</div>
      </div>
      <div v-else class="ai-result">
        <div class="ai-result-meta" v-if="aiResult">
          <el-tag size="small" type="info">{{ aiResult.strategyLevel || 'UNKNOWN' }}</el-tag>
          <el-tag size="small" v-if="aiResult.model">{{ aiResult.model }}</el-tag>
          <el-tag size="small" type="warning" v-if="aiResult.latencyMs">{{ aiResult.latencyMs }}ms</el-tag>
        </div>
        <pre class="ai-content">{{ aiResult?.content || '暂无结果' }}</pre>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { VideoPlay, Refresh, Clock, Loading } from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'
import { getDatasourceList } from '@/api/datasource'
import {
  executeSql,
  getSqlHistory,
  type SqlExecuteResult,
  type SqlHistory,
  type SkillOutput,
  callAiSkill
} from '@/api/sqlstudio'

const appStore = useAppStore()
const aiModeEnabled = computed(() => appStore.aiModeEnabled)

const selectedDatasourceId = ref<number | null>(null)
const datasourceList = ref<any[]>([])
const sqlContent = ref('SELECT * FROM ')
const executing = ref(false)
const activeTab = ref('result')
const execResult = ref<SqlExecuteResult | null>(null)
const historyVisible = ref(false)
const historyLoading = ref(false)
const historyList = ref<SqlHistory[]>([])
const editorRef = ref<HTMLTextAreaElement>()

// AI 相关状态
const aiDrawerVisible = ref(false)
const aiLoading = ref(false)
const aiAction = ref('')
const aiResult = ref<SkillOutput | null>(null)

const aiDrawerTitle = computed(() => {
  const map: Record<string, string> = {
    'sql-explain': 'AI SQL 解释',
    'sql-optimize': 'AI SQL 优化',
    'sql-review': 'AI SQL 审查'
  }
  return map[aiAction.value] || 'AI 分析结果'
})

async function fetchDatasourceList() {
  try {
    const res: any = await getDatasourceList()
    if (res.code === 200 && res.data) {
      datasourceList.value = res.data
      if (res.data.length > 0) {
        selectedDatasourceId.value = res.data[0].id
        fetchHistory()
      }
    }
  } catch {
    //
  }
}

function handleDatasourceChange() {
  execResult.value = null
  fetchHistory()
}

async function handleExecute() {
  if (!selectedDatasourceId.value) {
    ElMessage.warning('请先选择数据源')
    return
  }
  if (!sqlContent.value.trim()) {
    ElMessage.warning('请输入 SQL 语句')
    return
  }

  executing.value = true
  execResult.value = null
  activeTab.value = 'result'

  try {
    const result = await executeSql(selectedDatasourceId.value, sqlContent.value.trim())
    execResult.value = result
    if (result.success) {
      ElMessage.success(result.message || '执行成功')
    } else {
      ElMessage.error(result.errorMessage || '执行失败')
    }
  } catch (e: any) {
    ElMessage.error(e?.message || '执行失败')
  } finally {
    executing.value = false
  }
}

async function fetchHistory() {
  if (!selectedDatasourceId.value) return
  historyLoading.value = true
  try {
    const data = await getSqlHistory(1, 50, selectedDatasourceId.value)
    historyList.value = data.records || []
  } catch {
    //
  } finally {
    historyLoading.value = false
  }
}

function openHistory() {
  historyVisible.value = true
  fetchHistory()
}

async function handleAiSkill(skillName: string) {
  if (!sqlContent.value.trim()) {
    ElMessage.warning('请先输入 SQL 语句')
    return
  }

  aiAction.value = skillName
  aiDrawerVisible.value = true
  aiLoading.value = true
  aiResult.value = null

  try {
    const result = await callAiSkill(skillName, sqlContent.value.trim())
    aiResult.value = result
    if (!result.success) {
      ElMessage.warning(result.content || 'AI 分析失败')
    }
  } catch (e: any) {
    aiResult.value = {
      content: 'AI 调用失败: ' + (e?.message || '未知错误'),
      success: false,
      structured: null,
      fallback: null,
      inputTokens: 0,
      outputTokens: 0,
      model: null,
      strategyLevel: 'ERROR',
      latencyMs: null
    }
  } finally {
    aiLoading.value = false
  }
}

function handleFormat() {
  ElMessage.info('SQL 格式化功能开发中')
}

function handleSave() {
  ElMessage.success('SQL 已保存到历史记录')
}

function useHistory(row: SqlHistory) {
  sqlContent.value = row.sqlContent
  historyVisible.value = false
  nextTick(() => {
    editorRef.value?.focus()
  })
}

onMounted(() => {
  fetchDatasourceList()
  appStore.fetchAiStatus()
})
</script>

<style scoped>
.sql-studio {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 120px);
  background: #f5f7fa;
}

.studio-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}

.studio-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.studio-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 16px;
  gap: 16px;
  overflow: hidden;
}

.sql-editor-panel,
.result-panel {
  background: #fff;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.sql-editor-panel {
  flex: 0 0 45%;
}

.result-panel {
  flex: 1;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #ebeef5;
}

.panel-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.panel-tip {
  font-size: 12px;
  color: #909399;
}

.sql-editor {
  flex: 1;
  width: 100%;
  padding: 16px;
  border: none;
  outline: none;
  resize: none;
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 14px;
  line-height: 1.6;
  color: #303133;
  background: #fafafa;
}

.sql-editor:focus {
  background: #fff;
}

.result-tabs {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.result-tabs :deep(.el-tabs__content) {
  flex: 1;
  overflow: auto;
}

.result-content {
  padding: 16px;
  min-height: 200px;
}

.result-summary {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 13px;
}

.result-meta {
  color: #606266;
}

.result-error {
  color: #f56c6c;
}

.ai-loading {
  text-align: center;
  padding: 60px 0;
  color: #909399;
}

.ai-loading-text {
  margin-top: 12px;
  font-size: 14px;
}

.ai-result {
  padding: 0 8px;
}

.ai-result-meta {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.ai-content {
  white-space: pre-wrap;
  word-break: break-word;
  font-size: 14px;
  line-height: 1.8;
  color: #303133;
  background: #f9f9f9;
  padding: 16px;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}

@media (max-width: 768px) {
  .studio-body {
    flex-direction: column;
  }
  .sql-editor-panel {
    flex: 0 0 300px;
  }
}
</style>
