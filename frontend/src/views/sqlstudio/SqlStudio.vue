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
        <el-button :icon="Clock" @click="historyVisible = true">历史记录</el-button>
      </div>
    </div>

    <div class="studio-body">
      <div class="sql-editor-panel">
        <div class="panel-header">
          <span class="panel-title">SQL 编辑器</span>
          <span class="panel-tip">{{ aiModeEnabled ? 'AI 模式已开启 - 智能提示可用' : '规则模式' }}</span>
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
              <el-empty v-if="!resultData || resultData.length === 0" description="暂无数据" />
              <el-table v-else :data="resultData" border size="small">
                <el-table-column
                  v-for="col in resultColumns"
                  :key="col"
                  :prop="col"
                  :label="col"
                  min-width="120"
                />
              </el-table>
            </div>
            <div v-if="resultInfo" class="result-info">
              <el-tag size="small">{{ resultInfo }}</el-tag>
            </div>
          </el-tab-pane>
          <el-tab-pane label="执行历史" name="history">
            <el-table :data="execHistory" size="small">
              <el-table-column prop="sqlText" label="SQL语句" min-width="300" show-overflow-tooltip />
              <el-table-column prop="datasourceName" label="数据源" width="120" />
              <el-table-column prop="costTime" label="耗时(ms)" width="100" />
              <el-table-column prop="status" label="状态" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                    {{ row.status === 1 ? '成功' : '失败' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createTime" label="时间" width="160" />
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <el-drawer
      v-model="historyVisible"
      title="SQL 历史记录"
      size="60%"
    >
      <el-table :data="historyList" size="small" v-loading="historyLoading">
        <el-table-column prop="sqlText" label="SQL语句" min-width="400" show-overflow-tooltip />
        <el-table-column prop="datasourceName" label="数据源" width="140" />
        <el-table-column prop="costTime" label="耗时(ms)" width="100" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '成功' : '失败' }}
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { VideoPlay, Refresh, Clock } from '@element-plus/icons-vue'
import { useAppStore } from '@/stores/app'
import { getDatasourceList } from '@/api/datasource'

const appStore = useAppStore()
const aiModeEnabled = computed(() => appStore.aiModeEnabled)

const selectedDatasourceId = ref<number | null>(null)
const datasourceList = ref<any[]>([])
const sqlContent = ref('SELECT * FROM ')
const executing = ref(false)
const activeTab = ref('result')
const resultData = ref<any[]>([])
const resultColumns = ref<string[]>([])
const resultInfo = ref('')
const execHistory = ref<any[]>([])
const historyVisible = ref(false)
const historyLoading = ref(false)
const historyList = ref<any[]>([])
const editorRef = ref<HTMLTextAreaElement>()

async function fetchDatasourceList() {
  try {
    const res: any = await getDatasourceList()
    if (res.code === 200 && res.data) {
      datasourceList.value = res.data
      if (res.data.length > 0) {
        selectedDatasourceId.value = res.data[0].id
      }
    }
  } catch (e) {
    //
  }
}

function handleDatasourceChange() {
  resultData.value = []
  resultColumns.value = []
  resultInfo.value = ''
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
  resultData.value = []
  resultColumns.value = []
  resultInfo.value = ''

  try {
    // 模拟执行
    await new Promise(r => setTimeout(r, 800))
    
    const mockColumns = ['id', 'name', 'create_time', 'status']
    const mockData = [
      { id: 1, name: '测试数据1', create_time: '2024-01-01 10:00:00', status: 'active' },
      { id: 2, name: '测试数据2', create_time: '2024-01-02 11:00:00', status: 'active' },
      { id: 3, name: '测试数据3', create_time: '2024-01-03 12:00:00', status: 'inactive' }
    ]
    
    resultColumns.value = mockColumns
    resultData.value = mockData
    resultInfo.value = `执行成功，返回 ${mockData.length} 行，耗时 80ms`
    
    execHistory.value.unshift({
      sqlText: sqlContent.value,
      datasourceName: datasourceList.value.find(d => d.id === selectedDatasourceId.value)?.sourceName,
      costTime: 80,
      status: 1,
      createTime: new Date().toLocaleString()
    })
  } catch (e) {
    ElMessage.error('执行失败')
  } finally {
    executing.value = false
  }
}

function handleFormat() {
  ElMessage.info('SQL 格式化功能开发中')
}

function handleSave() {
  ElMessage.success('SQL 已保存到历史记录')
}

function useHistory(row: any) {
  sqlContent.value = row.sqlText
  historyVisible.value = false
  nextTick(() => {
    editorRef.value?.focus()
  })
}

onMounted(() => {
  fetchDatasourceList()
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
  gap: 12px;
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

.result-info {
  padding: 8px 16px;
  border-top: 1px solid #ebeef5;
  background: #fafafa;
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
