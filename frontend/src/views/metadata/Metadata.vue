<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">元数据管理</h2>
      <div class="header-actions">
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
        <el-button type="primary" :icon="Refresh" @click="handleSync">
          同步元数据
        </el-button>
      </div>
    </div>

    <div class="metadata-layout">
      <div class="sidebar card-wrapper">
        <div class="sidebar-header">
          <span>表列表</span>
          <el-input
            v-model="tableSearch"
            placeholder="搜索表名"
            size="small"
            clearable
          />
        </div>
        <div class="table-list" v-loading="tableLoading">
          <div
            v-for="table in filteredTables"
            :key="table.tableName"
            class="table-item"
            :class="{ active: selectedTable?.tableName === table.tableName }"
            @click="selectTable(table)"
          >
            <el-icon><Grid /></el-icon>
            <span class="table-name">{{ table.tableName }}</span>
            <span class="table-comment" v-if="table.tableComment">
              {{ table.tableComment }}
            </span>
          </div>
          <el-empty v-if="filteredTables.length === 0" description="暂无表" />
        </div>
      </div>

      <div class="content card-wrapper">
        <div v-if="!selectedTable" class="empty-tip">
          <el-empty description="请选择一个表查看详情" />
        </div>
        <div v-else>
          <div class="table-header">
            <h3>{{ selectedTable.tableName }}</h3>
            <el-tag>{{ selectedTable.tableComment || '无注释' }}</el-tag>
            <el-button
              v-if="appStore.aiModeEnabled && appStore.aiEnabled"
              type="warning"
              plain
              size="small"
              :icon="Connection"
              :loading="lineageLoading"
              @click="handleLineageParse"
            >
              AI 解析血缘
            </el-button>
          </div>

          <el-tabs v-model="activeTab">
            <el-tab-pane label="列信息" name="columns">
              <el-table :data="selectedTable.columns || []" size="small">
                <el-table-column prop="columnName" label="列名" min-width="140" />
                <el-table-column prop="dataType" label="数据类型" width="120" />
                <el-table-column prop="columnType" label="完整类型" width="160" />
                <el-table-column prop="isNullable" label="可空" width="80">
                  <template #default="{ row }">
                    <el-tag :type="row.isNullable === 'YES' ? 'success' : 'info'" size="small">
                      {{ row.isNullable === 'YES' ? '是' : '否' }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="columnDefault" label="默认值" width="120" />
                <el-table-column prop="columnComment" label="注释" min-width="200" />
                <el-table-column
                  v-if="appStore.aiModeEnabled && appStore.aiEnabled"
                  label="AI 操作"
                  width="140"
                  fixed="right"
                >
                  <template #default="{ row }">
                    <el-button
                      type="primary"
                      link
                      size="small"
                      :loading="describeLoadingMap[row.columnName]"
                      @click="handleFieldDescribe(row)"
                    >
                      AI 生成描述
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="索引信息" name="indexes">
              <el-table :data="selectedTable.indexes || []" size="small">
                <el-table-column prop="indexName" label="索引名" min-width="140" />
                <el-table-column prop="indexType" label="类型" width="100" />
                <el-table-column prop="columnName" label="列名" min-width="140" />
                <el-table-column prop="seqInIndex" label="顺序" width="80" />
                <el-table-column prop="nonUnique" label="非唯一" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.nonUnique ? 'warning' : 'success'" size="small">
                      {{ row.nonUnique ? '是' : '否' }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </el-tab-pane>
            <el-tab-pane label="表信息" name="info">
              <el-descriptions :column="2" border>
                <el-descriptions-item label="表名">{{ selectedTable.tableName }}</el-descriptions-item>
                <el-descriptions-item label="注释">{{ selectedTable.tableComment || '-' }}</el-descriptions-item>
                <el-descriptions-item label="Schema">{{ selectedTable.schemaName || 'public' }}</el-descriptions-item>
                <el-descriptions-item label="引擎">{{ selectedTable.engine || '-' }}</el-descriptions-item>
                <el-descriptions-item label="行数">{{ selectedTable.tableRows || 0 }}</el-descriptions-item>
                <el-descriptions-item label="数据大小">{{ formatSize(selectedTable.dataLength) }}</el-descriptions-item>
                <el-descriptions-item label="创建时间" :span="2">
                  {{ selectedTable.createTime || '-' }}
                </el-descriptions-item>
              </el-descriptions>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </div>

    <!-- AI 血缘解析结果抽屉 -->
    <el-drawer
      v-model="lineageDrawerVisible"
      title="AI 血缘解析结果"
      direction="rtl"
      size="520px"
    >
      <div class="lineage-content" v-loading="lineageLoading">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="目标表">
            {{ lineageResult?.tableName || selectedTable?.tableName }}
          </el-descriptions-item>
          <el-descriptions-item label="解析模型">
            {{ lineageResult?.model || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="耗时(ms)">
            {{ lineageResult?.latencyMs ?? '-' }}
          </el-descriptions-item>
        </el-descriptions>
        <div class="lineage-section-title">血缘关系</div>
        <pre class="lineage-text">{{ lineageResult?.content || '暂无血缘信息' }}</pre>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Grid, Connection } from '@element-plus/icons-vue'
import { getDatasourceList } from '@/api/datasource'
import { useAppStore } from '@/stores/app'
import { callAiSkill } from '@/api/ai'

const appStore = useAppStore()

const selectedDatasourceId = ref<number | null>(null)
const datasourceList = ref<any[]>([])
const tableSearch = ref('')
const tableLoading = ref(false)
const selectedTable = ref<any>(null)
const activeTab = ref('columns')

// AI 字段描述生成：每个字段一个 loading 状态
const describeLoadingMap = ref<Record<string, boolean>>({})

// AI 血缘解析
const lineageLoading = ref(false)
const lineageDrawerVisible = ref(false)
const lineageResult = ref<any>(null)

const mockTables = [
  {
    tableName: 'sys_user',
    tableComment: '系统用户表',
    schemaName: 'public',
    tableRows: 1024,
    dataLength: 1048576,
    createTime: '2024-01-01 00:00:00',
    columns: [
      { columnName: 'id', dataType: 'bigint', columnType: 'bigint', isNullable: 'NO', columnDefault: '', columnComment: '主键ID' },
      { columnName: 'username', dataType: 'varchar', columnType: 'varchar(50)', isNullable: 'NO', columnDefault: '', columnComment: '用户名' },
      { columnName: 'password', dataType: 'varchar', columnType: 'varchar(100)', isNullable: 'NO', columnDefault: '', columnComment: '密码' },
      { columnName: 'tenant_id', dataType: 'bigint', columnType: 'bigint', isNullable: 'NO', columnDefault: '', columnComment: '租户ID' },
      { columnName: 'status', dataType: 'tinyint', columnType: 'tinyint', isNullable: 'NO', columnDefault: '1', columnComment: '状态' },
      { columnName: 'create_time', dataType: 'datetime', columnType: 'datetime', isNullable: 'NO', columnDefault: '', columnComment: '创建时间' }
    ],
    indexes: [
      { indexName: 'PRIMARY', indexType: 'BTREE', columnName: 'id', seqInIndex: 1, nonUnique: false },
      { indexName: 'uk_username', indexType: 'BTREE', columnName: 'username', seqInIndex: 1, nonUnique: false }
    ]
  },
  {
    tableName: 'data_source',
    tableComment: '数据源表',
    schemaName: 'public',
    tableRows: 50,
    dataLength: 65536,
    createTime: '2024-01-02 00:00:00',
    columns: [
      { columnName: 'id', dataType: 'bigint', columnType: 'bigint', isNullable: 'NO', columnDefault: '', columnComment: '主键ID' },
      { columnName: 'source_name', dataType: 'varchar', columnType: 'varchar(100)', isNullable: 'NO', columnDefault: '', columnComment: '数据源名称' },
      { columnName: 'source_type', dataType: 'varchar', columnType: 'varchar(20)', isNullable: 'NO', columnDefault: '', columnComment: '数据源类型' }
    ],
    indexes: [
      { indexName: 'PRIMARY', indexType: 'BTREE', columnName: 'id', seqInIndex: 1, nonUnique: false }
    ]
  },
  {
    tableName: 'sql_history',
    tableComment: 'SQL执行历史',
    schemaName: 'public',
    tableRows: 5000,
    dataLength: 5242880,
    createTime: '2024-01-03 00:00:00',
    columns: [
      { columnName: 'id', dataType: 'bigint', columnType: 'bigint', isNullable: 'NO', columnDefault: '', columnComment: '主键ID' },
      { columnName: 'datasource_id', dataType: 'bigint', columnType: 'bigint', isNullable: 'NO', columnDefault: '', columnComment: '数据源ID' },
      { columnName: 'sql_text', dataType: 'text', columnType: 'text', isNullable: 'NO', columnDefault: '', columnComment: 'SQL语句' }
    ],
    indexes: [
      { indexName: 'PRIMARY', indexType: 'BTREE', columnName: 'id', seqInIndex: 1, nonUnique: false }
    ]
  }
]

const tableList = ref<any[]>(mockTables)

const filteredTables = computed(() => {
  if (!tableSearch.value) return tableList.value
  const kw = tableSearch.value.toLowerCase()
  return tableList.value.filter(t =>
    t.tableName.toLowerCase().includes(kw) ||
    (t.tableComment && t.tableComment.includes(kw))
  )
})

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
    datasourceList.value = []
  }
}

function handleDatasourceChange() {
  tableLoading.value = true
  setTimeout(() => {
    tableList.value = mockTables
    selectedTable.value = null
    tableLoading.value = false
  }, 500)
}

function selectTable(table: any) {
  selectedTable.value = table
  activeTab.value = 'columns'
}

function handleSync() {
  if (!selectedDatasourceId.value) {
    ElMessage.warning('请先选择数据源')
    return
  }
  ElMessage.success('元数据同步任务已启动')
}

function formatSize(bytes: number) {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1048576) return (bytes / 1024).toFixed(2) + ' KB'
  if (bytes < 1073741824) return (bytes / 1048576).toFixed(2) + ' MB'
  return (bytes / 1073741824).toFixed(2) + ' GB'
}

/**
 * AI 生成字段描述
 * 调用 field-describe 技能，将返回的描述填入字段注释
 */
async function handleFieldDescribe(row: any) {
  if (!row?.columnName) {
    ElMessage.warning('字段名缺失，无法生成描述')
    return
  }
  describeLoadingMap.value[row.columnName] = true
  try {
    const res: any = await callAiSkill('field-describe', row.columnName)
    const data = res?.data
    const desc = data?.content || data?.structured || ''
    if (desc) {
      row.columnComment = desc
      ElMessage.success(`字段 ${row.columnName} 的描述已生成`)
    } else {
      ElMessage.warning('AI 未返回有效描述')
    }
  } catch (e: any) {
    ElMessage.error('AI 生成描述失败：' + (e?.message || '未知错误'))
  } finally {
    describeLoadingMap.value[row.columnName] = false
  }
}

/**
 * AI 解析表血缘
 * 调用 lineage-parse 技能，在抽屉中展示血缘关系
 */
async function handleLineageParse() {
  if (!selectedTable.value?.tableName) {
    ElMessage.warning('请先选择一个表')
    return
  }
  lineageLoading.value = true
  lineageDrawerVisible.value = true
  lineageResult.value = null
  try {
    const res: any = await callAiSkill('lineage-parse', selectedTable.value.tableName)
    const data = res?.data || {}
    lineageResult.value = {
      tableName: selectedTable.value.tableName,
      content: data.content || data.structured || '',
      model: data.model ?? null,
      latencyMs: data.latencyMs ?? null
    }
    if (data.success === false) {
      ElMessage.warning('AI 血缘解析返回降级结果')
    } else {
      ElMessage.success('血缘解析完成')
    }
  } catch (e: any) {
    ElMessage.error('AI 血缘解析失败：' + (e?.message || '未知错误'))
    lineageResult.value = { tableName: selectedTable.value.tableName, content: '解析失败，请稍后重试' }
  } finally {
    lineageLoading.value = false
  }
}

onMounted(() => {
  fetchDatasourceList()
})
</script>

<style scoped>
.metadata-layout {
  display: flex;
  gap: 16px;
  height: calc(100vh - 200px);
}

.sidebar {
  width: 300px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 12px 16px;
  border-bottom: 1px solid #ebeef5;
  display: flex;
  flex-direction: column;
  gap: 10px;
  font-weight: 600;
  color: #303133;
}

.table-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.table-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
  margin-bottom: 4px;
}

.table-item:hover {
  background: #f5f7fa;
}

.table-item.active {
  background: #f0f9ff;
  color: #0284c7;
}

.table-name {
  flex: 1;
  font-size: 14px;
  font-family: 'Consolas', 'Monaco', monospace;
}

.table-comment {
  font-size: 12px;
  color: #909399;
}

.content {
  flex: 1;
  overflow: auto;
}

.empty-tip {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.table-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #ebeef5;
}

.table-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.lineage-content {
  padding: 0 8px;
}

.lineage-section-title {
  margin: 16px 0 8px;
  font-weight: 600;
  color: #303133;
  font-size: 14px;
}

.lineage-text {
  margin: 0;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  color: #303133;
  white-space: pre-wrap;
  word-break: break-all;
  max-height: 60vh;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .metadata-layout {
    flex-direction: column;
  }
  .sidebar {
    width: 100%;
    max-height: 300px;
  }
}
</style>
