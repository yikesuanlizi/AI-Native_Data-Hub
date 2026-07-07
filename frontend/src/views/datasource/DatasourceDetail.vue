<template>
  <div class="page-container detail-page">
    <!-- 顶部信息 -->
    <div class="detail-header card-wrapper">
      <div class="header-left">
        <el-button :icon="ArrowLeft" plain size="default" @click="goBack">返回</el-button>
        <el-divider direction="vertical" />
        <el-icon class="header-icon" :style="{ background: typeColor }">
          <component :is="headerIcon" />
        </el-icon>
        <div class="header-meta">
          <div class="header-title-row">
            <span class="header-title">{{ detail.sourceName || '加载中…' }}</span>
            <el-tag
              v-if="detail.sourceType"
              size="small"
              :style="{ backgroundColor: typeColor, borderColor: typeColor, color: '#fff' }"
              effect="dark"
            >
              {{ typeLabel }}
            </el-tag>
            <el-tag
              :type="detail.status === 1 ? 'success' : 'info'"
              size="small"
              effect="plain"
            >
              {{ detail.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </div>
          <div class="header-sub">
            <span>{{ categoryLabel }}</span>
            <el-divider direction="vertical" />
            <span v-if="detail.host">{{ detail.host }}{{ detail.port ? ':' + detail.port : '' }}</span>
            <span v-else-if="detail.endpoint">{{ detail.endpoint }}</span>
            <span v-else-if="detail.url">{{ detail.url }}</span>
            <span v-else-if="detail.broker">{{ detail.broker }}{{ detail.port ? ':' + detail.port : '' }}</span>
            <span v-else-if="detail.filePath">{{ detail.filePath }}</span>
          </div>
        </div>
      </div>
      <div class="header-actions">
        <el-button :icon="Connection" type="success" plain @click="handleHealthCheck" :loading="healthLoading">
          健康检查
        </el-button>
        <el-button :icon="Refresh" type="primary" plain @click="handleScanSchema" :loading="scanLoading">
          扫描 Schema
        </el-button>
      </div>
    </div>

    <div class="detail-tabs card-wrapper">
      <el-tabs v-model="activeTab" class="detail-tabs-inner">
        <!-- 概览 -->
        <el-tab-pane label="概览" name="overview">
          <div v-loading="loading">
            <el-row :gutter="16">
              <el-col :span="8">
                <div class="stat-card stat-card-blue">
                  <div class="stat-label">数据源类型</div>
                  <div class="stat-value">{{ typeLabel || '—' }}</div>
                  <div class="stat-sub">{{ categoryLabel }}</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="stat-card stat-card-green">
                  <div class="stat-label">健康状态</div>
                  <div class="stat-value">
                    <el-tag :type="healthStatus === 'UP' ? 'success' : healthStatus === 'DOWN' ? 'danger' : 'info'" size="default">
                      {{ healthStatus || '未检测' }}
                    </el-tag>
                  </div>
                  <div class="stat-sub" v-if="healthCheckedAt">最近检测：{{ healthCheckedAt }}</div>
                </div>
              </el-col>
              <el-col :span="8">
                <div class="stat-card stat-card-amber">
                  <div class="stat-label">Schema 数量</div>
                  <div class="stat-value">{{ schemaList.length }}</div>
                  <div class="stat-sub">{{ tableCount }} 张表</div>
                </div>
              </el-col>
            </el-row>

            <el-descriptions title="基本信息" :column="2" border class="info-desc" v-if="detail.id">
              <el-descriptions-item label="数据源 ID">{{ detail.id }}</el-descriptions-item>
              <el-descriptions-item label="数据源名称">{{ detail.sourceName }}</el-descriptions-item>
              <el-descriptions-item label="类型">{{ typeLabel }}</el-descriptions-item>
              <el-descriptions-item label="分类">{{ categoryLabel }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="detail.status === 1 ? 'success' : 'info'" size="small">
                  {{ detail.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ detail.createTime || '—' }}</el-descriptions-item>
              <el-descriptions-item label="最近同步">{{ detail.lastSyncTime || '—' }}</el-descriptions-item>
              <el-descriptions-item label="更新时间">{{ detail.updateTime || '—' }}</el-descriptions-item>
              <el-descriptions-item label="备注" :span="2">{{ detail.remark || '—' }}</el-descriptions-item>
            </el-descriptions>
          </div>
        </el-tab-pane>

        <!-- 连接信息 -->
        <el-tab-pane label="连接信息" name="connection">
          <el-descriptions :column="2" border v-loading="loading">
            <template v-if="isDbLike">
              <el-descriptions-item label="Host">{{ detail.host || '—' }}</el-descriptions-item>
              <el-descriptions-item label="端口">{{ detail.port || '—' }}</el-descriptions-item>
              <el-descriptions-item label="Database">{{ detail.databaseName || '—' }}</el-descriptions-item>
              <el-descriptions-item label="Schema">{{ detail.schemaName || '—' }}</el-descriptions-item>
              <el-descriptions-item label="用户名">{{ detail.username || '—' }}</el-descriptions-item>
              <el-descriptions-item label="密码">******（已脱敏）</el-descriptions-item>
              <el-descriptions-item label="字符集">{{ detail.charset || '—' }}</el-descriptions-item>
              <el-descriptions-item label="连接池大小">{{ detail.poolSize || '—' }}</el-descriptions-item>
            </template>
            <template v-else-if="categoryKey === 'OBJECT_STORAGE'">
              <el-descriptions-item label="Endpoint">{{ detail.endpoint || '—' }}</el-descriptions-item>
              <el-descriptions-item label="Bucket">{{ detail.bucket || '—' }}</el-descriptions-item>
              <el-descriptions-item label="Region">{{ detail.region || '—' }}</el-descriptions-item>
              <el-descriptions-item label="AccessKey">{{ detail.accessKey || '—' }}</el-descriptions-item>
              <el-descriptions-item label="SecretKey">******（已脱敏）</el-descriptions-item>
            </template>
            <template v-else-if="categoryKey === 'HTTP_API'">
              <el-descriptions-item label="URL">{{ detail.url || '—' }}</el-descriptions-item>
              <el-descriptions-item label="Method">{{ detail.method || '—' }}</el-descriptions-item>
              <el-descriptions-item label="Headers" :span="2">{{ detail.headers || '—' }}</el-descriptions-item>
              <el-descriptions-item label="Token">******（已脱敏）</el-descriptions-item>
              <el-descriptions-item label="分页方式">{{ detail.pagingMode || '—' }}</el-descriptions-item>
            </template>
            <template v-else-if="categoryKey === 'MESSAGE_QUEUE' || categoryKey === 'STREAM'">
              <el-descriptions-item label="Broker">{{ detail.broker || '—' }}</el-descriptions-item>
              <el-descriptions-item label="端口">{{ detail.port || '—' }}</el-descriptions-item>
              <el-descriptions-item label="Topic">{{ detail.topic || '—' }}</el-descriptions-item>
              <el-descriptions-item label="ConsumerGroup">{{ detail.consumerGroup || '—' }}</el-descriptions-item>
              <el-descriptions-item v-if="categoryKey === 'STREAM'" label="QoS">{{ detail.qos ?? '—' }}</el-descriptions-item>
            </template>
            <template v-else-if="categoryKey === 'NOSQL'">
              <el-descriptions-item label="Host">{{ detail.host || '—' }}</el-descriptions-item>
              <el-descriptions-item label="端口">{{ detail.port || '—' }}</el-descriptions-item>
              <el-descriptions-item v-if="detail.sourceType !== 'redis'" label="Database">{{ detail.databaseName || '—' }}</el-descriptions-item>
              <el-descriptions-item v-if="detail.sourceType !== 'redis'" label="用户名">{{ detail.username || '—' }}</el-descriptions-item>
              <el-descriptions-item label="密码">******（已脱敏）</el-descriptions-item>
            </template>
            <template v-else-if="categoryKey === 'FILE'">
              <el-descriptions-item label="文件路径" :span="2">{{ detail.filePath || '—' }}</el-descriptions-item>
              <el-descriptions-item label="文件类型">{{ typeLabel }}</el-descriptions-item>
              <el-descriptions-item label="编码">{{ detail.encoding || '—' }}</el-descriptions-item>
            </template>
            <template v-else-if="categoryKey === 'KNOWLEDGE_BASE'">
              <el-descriptions-item label="来源类型">{{ detail.kbSourceType || '—' }}</el-descriptions-item>
              <el-descriptions-item label="路径 / URL" :span="2">{{ detail.kbPath || '—' }}</el-descriptions-item>
            </template>
            <template v-else-if="categoryKey === 'SEARCH_ENGINE'">
              <el-descriptions-item label="Host">{{ detail.host || '—' }}</el-descriptions-item>
              <el-descriptions-item label="端口">{{ detail.port || '—' }}</el-descriptions-item>
              <el-descriptions-item label="Index">{{ detail.indexName || '—' }}</el-descriptions-item>
              <el-descriptions-item label="用户名">{{ detail.username || '—' }}</el-descriptions-item>
              <el-descriptions-item label="密码">******（已脱敏）</el-descriptions-item>
            </template>
            <template v-else>
              <el-descriptions-item label="提示">暂无连接信息</el-descriptions-item>
            </template>
          </el-descriptions>
        </el-tab-pane>

        <!-- Schema -->
        <el-tab-pane label="Schema" name="schema">
          <div class="schema-panel">
            <div class="schema-toolbar">
              <el-input
                v-model="schemaFilter"
                placeholder="过滤 Schema / 表名"
                clearable
                :prefix-icon="Search"
                style="width: 260px"
              />
              <el-button :icon="Refresh" @click="loadSchemas" :loading="schemaLoading">刷新</el-button>
            </div>
            <div class="schema-tree-wrapper" v-loading="schemaLoading">
              <el-tree
                v-if="schemaTreeData.length > 0"
                :data="schemaTreeData"
                :props="{ label: 'label', children: 'children' }"
                :filter-node-method="filterSchemaNode"
                ref="schemaTreeRef"
                node-key="key"
                default-expand-all
                highlight-current
                @node-click="handleTableClick"
              >
                <template #default="{ node, data }">
                  <span class="schema-tree-node">
                    <el-icon v-if="data.type === 'schema'"><Folder /></el-icon>
                    <el-icon v-else><Document /></el-icon>
                    <span class="tree-label">{{ node.label }}</span>
                    <el-tag v-if="data.type === 'table'" size="small" class="tree-tag">表</el-tag>
                  </span>
                </template>
              </el-tree>
              <el-empty v-else description="暂无 Schema，请点击「扫描 Schema」" />
            </div>
          </div>
        </el-tab-pane>

        <!-- 数据预览 -->
        <el-tab-pane label="数据预览" name="preview">
          <div class="preview-panel">
            <div class="preview-toolbar">
              <el-select
                v-model="previewSchema"
                placeholder="选择 Schema"
                style="width: 200px"
                @change="onPreviewSchemaChange"
              >
                <el-option
                  v-for="s in schemaList"
                  :key="s.schemaName"
                  :label="s.schemaName"
                  :value="s.schemaName"
                />
              </el-select>
              <el-select
                v-model="previewTable"
                placeholder="选择表"
                style="width: 240px"
                filterable
                @change="loadPreviewData"
              >
                <el-option
                  v-for="t in previewTableList"
                  :key="t.tableName"
                  :label="t.tableName"
                  :value="t.tableName"
                />
              </el-select>
              <el-input-number
                v-model="previewLimit"
                :min="1"
                :max="100"
                :step="10"
                style="width: 130px"
              />
              <el-button :icon="View" type="primary" @click="loadPreviewData" :loading="previewLoading">
                查询
              </el-button>
            </div>
            <div class="preview-table-wrapper">
              <el-table
                v-if="previewColumns.length > 0"
                :data="previewRows"
                v-loading="previewLoading"
                stripe
                border
                height="100%"
              >
                <el-table-column
                  v-for="col in previewColumns"
                  :key="col"
                  :prop="col"
                  :label="col"
                  min-width="140"
                  show-overflow-tooltip
                />
              </el-table>
              <el-empty v-else description="请选择 Schema 和表后查询预览数据" />
            </div>
          </div>
        </el-tab-pane>

        <!-- 同步任务 -->
        <el-tab-pane label="同步任务" name="sync">
          <div class="sync-panel">
            <div class="sync-toolbar">
              <span class="sync-tip">该数据源关联的 ETL 同步任务列表</span>
              <el-button :icon="Refresh" @click="loadSyncTasks" :loading="syncLoading">刷新</el-button>
            </div>
            <el-table :data="syncTasks" v-loading="syncLoading" stripe>
              <el-table-column prop="pipelineName" label="任务名称" min-width="180" />
              <el-table-column prop="status" label="状态" width="120">
                <template #default="{ row }">
                  <el-tag :type="getSyncStatusColor(row.status)" size="small">
                    {{ row.status || '—' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="sourceType" label="源类型" width="120" />
              <el-table-column prop="targetType" label="目标类型" width="120" />
              <el-table-column prop="cronExpression" label="调度表达式" width="160" />
              <el-table-column prop="lastRunTime" label="最近运行" width="180" />
              <el-table-column label="操作" width="160" fixed="right">
                <template #default="{ row }">
                  <el-button type="success" link size="small" @click="runSyncTask(row)">运行</el-button>
                  <el-button type="primary" link size="small" @click="gotoSyncDetail(row)">详情</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <!-- 操作日志 -->
        <el-tab-pane label="操作日志" name="log">
          <div class="log-panel">
            <div class="log-toolbar">
              <span class="log-tip">该数据源相关的操作日志</span>
              <el-button :icon="Refresh" @click="loadLogs" :loading="logLoading">刷新</el-button>
            </div>
            <el-table :data="logs" v-loading="logLoading" stripe>
              <el-table-column prop="operationName" label="操作" min-width="160" />
              <el-table-column prop="moduleName" label="模块" width="140" />
              <el-table-column prop="username" label="操作人" width="140" />
              <el-table-column prop="ipAddress" label="IP" width="140" />
              <el-table-column prop="status" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
                    {{ row.status === 1 ? '成功' : '失败' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="costTime" label="耗时(ms)" width="120" />
              <el-table-column prop="createTime" label="时间" width="180" />
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft, Connection, Refresh, Search, View,
  Folder, Document,
  Coin, DataBoard, Files, Link, ChatDotRound,
  Histogram, Reading, DataLine
} from '@element-plus/icons-vue'
import {
  getDatasourceDetail,
  healthCheck,
  scanSchema,
  getSchemas,
  getTables,
  previewData
} from '@/api/datasource'
import { pageEtlPipelines, executeEtlPipeline } from '@/api/etl'
import { getLogRecordPage } from '@/api/log'

const route = useRoute()
const router = useRouter()

// ========== 分类与类型映射 ==========
const DATASOURCE_CATEGORIES = [
  { key: 'RELATIONAL_DB', label: '关系型数据库', icon: 'Coin', types: ['mysql', 'postgresql', 'oracle', 'sqlserver', 'mariadb', 'db2', 'dameng', 'oceanbase', 'tidb', 'kingbase'] },
  { key: 'WAREHOUSE_DB', label: '数仓数据库', icon: 'DataBoard', types: ['clickhouse', 'hive', 'doris', 'starrocks', 'greenplum'] },
  { key: 'OBJECT_STORAGE', label: '对象存储', icon: 'Files', types: ['minio', 's3', 'oss', 'cos', 'obs'] },
  { key: 'FILE', label: '文件数据源', icon: 'Document', types: ['csv', 'excel', 'json', 'xml', 'txt', 'parquet', 'orc', 'avro'] },
  { key: 'HTTP_API', label: 'HTTP API', icon: 'Link', types: ['api'] },
  { key: 'MESSAGE_QUEUE', label: '消息队列', icon: 'ChatDotRound', types: ['kafka', 'rabbitmq', 'rocketmq'] },
  { key: 'NOSQL', label: 'NoSQL', icon: 'Histogram', types: ['mongodb', 'redis', 'cassandra'] },
  { key: 'SEARCH_ENGINE', label: '搜索引擎', icon: 'Search', types: ['elasticsearch', 'opensearch'] },
  { key: 'KNOWLEDGE_BASE', label: '知识库', icon: 'Reading', types: ['markdown', 'pdf', 'word', 'html', 'wiki', 'confluence', 'git'] },
  { key: 'STREAM', label: '实时流', icon: 'DataLine', types: ['mqtt', 'websocket', 'iot'] }
]

const TYPE_COLORS: Record<string, string> = {
  mysql: '#0284c7', postgresql: '#0284c7', oracle: '#0284c7',
  sqlserver: '#0284c7', mariadb: '#0284c7', db2: '#0284c7',
  dameng: '#0284c7', oceanbase: '#0284c7', tidb: '#0284c7', kingbase: '#0284c7',
  clickhouse: '#0369a1', hive: '#0369a1', doris: '#0369a1',
  starrocks: '#0369a1', greenplum: '#0369a1',
  minio: '#0891b2', s3: '#0891b2', oss: '#0891b2', cos: '#0891b2', obs: '#0891b2',
  csv: '#059669', excel: '#059669', json: '#059669', xml: '#059669',
  txt: '#059669', parquet: '#059669', orc: '#059669', avro: '#059669',
  api: '#d97706',
  kafka: '#7c3aed', rabbitmq: '#7c3aed', rocketmq: '#7c3aed',
  mongodb: '#dc2626', redis: '#dc2626', cassandra: '#dc2626',
  elasticsearch: '#db2777', opensearch: '#db2777',
  markdown: '#10b981', pdf: '#10b981', word: '#10b981',
  html: '#10b981', wiki: '#10b981', confluence: '#10b981', git: '#10b981',
  mqtt: '#4f46e5', websocket: '#4f46e5', iot: '#4f46e5'
}

const TYPE_LABELS: Record<string, string> = {
  mysql: 'MySQL', postgresql: 'PostgreSQL', oracle: 'Oracle',
  sqlserver: 'SQL Server', mariadb: 'MariaDB', db2: 'DB2',
  dameng: '达梦', oceanbase: 'OceanBase', tidb: 'TiDB', kingbase: 'Kingbase',
  clickhouse: 'ClickHouse', hive: 'Hive', doris: 'Doris',
  starrocks: 'StarRocks', greenplum: 'Greenplum',
  minio: 'MinIO', s3: 'AWS S3', oss: '阿里云 OSS', cos: '腾讯云 COS', obs: '华为云 OBS',
  csv: 'CSV', excel: 'Excel', json: 'JSON', xml: 'XML',
  txt: 'TXT', parquet: 'Parquet', orc: 'ORC', avro: 'Avro',
  api: 'HTTP API',
  kafka: 'Kafka', rabbitmq: 'RabbitMQ', rocketmq: 'RocketMQ',
  mongodb: 'MongoDB', redis: 'Redis', cassandra: 'Cassandra',
  elasticsearch: 'Elasticsearch', opensearch: 'OpenSearch',
  markdown: 'Markdown', pdf: 'PDF', word: 'Word',
  html: 'HTML', wiki: 'Wiki', confluence: 'Confluence', git: 'Git',
  mqtt: 'MQTT', websocket: 'WebSocket', iot: 'IoT'
}

const iconMap: Record<string, any> = {
  Coin, DataBoard, Files, Document, Link, ChatDotRound,
  Histogram, Search, Reading, DataLine
}

// ========== 详情 ==========
const datasourceId = computed(() => Number(route.params.id))
const detail = ref<any>({})
const loading = ref(false)
const activeTab = ref<string>(route.query.tab as string || 'overview')

const typeLabel = computed(() => TYPE_LABELS[detail.value.sourceType] || detail.value.sourceType || '')
const typeColor = computed(() => TYPE_COLORS[detail.value.sourceType] || '#64748b')
const categoryKey = computed(() => {
  const cat = DATASOURCE_CATEGORIES.find(c => c.types.includes(detail.value.sourceType))
  return cat?.key || ''
})
const categoryLabel = computed(() => {
  const cat = DATASOURCE_CATEGORIES.find(c => c.types.includes(detail.value.sourceType))
  return cat?.label || '—'
})
const isDbLike = computed(() => ['RELATIONAL_DB', 'WAREHOUSE_DB'].includes(categoryKey.value))
const headerIcon = computed(() => {
  const cat = DATASOURCE_CATEGORIES.find(c => c.types.includes(detail.value.sourceType))
  return cat ? iconMap[cat.icon] : Document
})

async function loadDetail() {
  loading.value = true
  try {
    const res: any = await getDatasourceDetail(datasourceId.value)
    if (res.code === 200 && res.data) {
      detail.value = res.data
    }
  } catch (e) {
    // handled by interceptor
  } finally {
    loading.value = false
  }
}

// ========== 健康检查 ==========
const healthLoading = ref(false)
const healthStatus = ref<string>('')
const healthCheckedAt = ref<string>('')

async function handleHealthCheck() {
  healthLoading.value = true
  try {
    const res: any = await healthCheck(datasourceId.value)
    if (res.code === 200) {
      const data = res.data || {}
      healthStatus.value = data.status || 'UP'
      healthCheckedAt.value = new Date().toLocaleString()
      ElMessage.success('健康检查完成：' + healthStatus.value)
    }
  } catch (e) {
    healthStatus.value = 'DOWN'
  } finally {
    healthLoading.value = false
  }
}

// ========== Schema ==========
const scanLoading = ref(false)
const schemaLoading = ref(false)
const schemaList = ref<any[]>([])
const schemaTreeRef = ref<any>()
const schemaFilter = ref('')
const tableCount = ref(0)

const schemaTreeData = computed(() => {
  const tree: any[] = []
  schemaList.value.forEach((s: any) => {
    const tables = s.tables || []
    tableCount.value = tables.length
    const filteredTables = schemaFilter.value
      ? tables.filter((t: any) =>
          (typeof t === 'string' ? t : t.tableName)
            .toLowerCase().includes(schemaFilter.value.toLowerCase()) ||
          s.schemaName.toLowerCase().includes(schemaFilter.value.toLowerCase())
        )
      : tables
    tree.push({
      key: `schema-${s.schemaName}`,
      label: s.schemaName,
      type: 'schema',
      children: filteredTables.map((t: any) => ({
        key: `table-${s.schemaName}-${typeof t === 'string' ? t : t.tableName}`,
        label: typeof t === 'string' ? t : t.tableName,
        type: 'table',
        schema: s.schemaName,
        table: typeof t === 'string' ? t : t.tableName
      }))
    })
  })
  return tree
})

function filterSchemaNode(value: string, data: any) {
  if (!value) return true
  return data.label.toLowerCase().includes(value.toLowerCase())
}

watch(schemaFilter, () => {
  schemaTreeRef.value?.filter(schemaFilter.value)
})

async function handleScanSchema() {
  scanLoading.value = true
  try {
    const res: any = await scanSchema(datasourceId.value)
    if (res.code === 200) {
      ElMessage.success('Schema 扫描已触发')
      await loadSchemas()
    }
  } catch (e) {
    // handled by interceptor
  } finally {
    scanLoading.value = false
  }
}

async function loadSchemas() {
  schemaLoading.value = true
  try {
    const res: any = await getSchemas(datasourceId.value)
    if (res.code === 200 && Array.isArray(res.data)) {
      // 为每个 schema 加载表
      const schemas = res.data
      const enriched = await Promise.all(
        schemas.map(async (s: any) => {
          const schemaName = typeof s === 'string' ? s : s.schemaName
          try {
            const tRes: any = await getTables(datasourceId.value, schemaName)
            return {
              schemaName,
              tables: tRes.code === 200 ? (tRes.data || []) : []
            }
          } catch {
            return { schemaName, tables: [] }
          }
        })
      )
      schemaList.value = enriched
    } else {
      schemaList.value = []
    }
  } catch (e) {
    schemaList.value = []
  } finally {
    schemaLoading.value = false
  }
}

function handleTableClick(node: any) {
  if (node.type === 'table') {
    previewSchema.value = node.schema
    previewTable.value = node.table
    activeTab.value = 'preview'
    loadPreviewData()
  }
}

// ========== 数据预览 ==========
const previewSchema = ref('')
const previewTable = ref('')
const previewTableList = ref<any[]>([])
const previewLimit = ref(20)
const previewLoading = ref(false)
const previewColumns = ref<string[]>([])
const previewRows = ref<any[]>([])

function onPreviewSchemaChange() {
  previewTable.value = ''
  previewTableList.value = []
  const found = schemaList.value.find(s => s.schemaName === previewSchema.value)
  if (found) {
    previewTableList.value = found.tables || []
  }
  // 如果尚未加载 schemas，先加载
  if (schemaList.value.length === 0) {
    loadSchemas().then(() => {
      const f = schemaList.value.find(s => s.schemaName === previewSchema.value)
      if (f) previewTableList.value = f.tables || []
    })
  }
}

async function loadPreviewData() {
  if (!previewSchema.value || !previewTable.value) {
    ElMessage.warning('请先选择 Schema 和表')
    return
  }
  previewLoading.value = true
  try {
    const res: any = await previewData(
      datasourceId.value,
      previewSchema.value,
      previewTable.value,
      previewLimit.value
    )
    if (res.code === 200 && res.data) {
      const data = res.data
      const rows = data.records || data.rows || data.list || []
      previewRows.value = rows
      if (rows.length > 0) {
        previewColumns.value = Object.keys(rows[0])
      } else {
        previewColumns.value = data.columns || []
      }
    } else {
      previewRows.value = []
      previewColumns.value = []
    }
  } catch (e) {
    previewRows.value = []
    previewColumns.value = []
  } finally {
    previewLoading.value = false
  }
}

// ========== 同步任务 ==========
const syncLoading = ref(false)
const syncTasks = ref<any[]>([])

async function loadSyncTasks() {
  syncLoading.value = true
  try {
    const res: any = await pageEtlPipelines({
      pageNum: 1,
      pageSize: 50,
      datasourceId: datasourceId.value
    })
    if (res.code === 200 && res.data) {
      syncTasks.value = res.data.records || []
    } else {
      syncTasks.value = []
    }
  } catch (e) {
    syncTasks.value = []
  } finally {
    syncLoading.value = false
  }
}

function getSyncStatusColor(status: string) {
  const map: Record<string, string> = {
    RUNNING: 'primary',
    SUCCESS: 'success',
    FAILED: 'danger',
    STOPPED: 'info'
  }
  return map[status] || 'info'
}

async function runSyncTask(row: any) {
  try {
    const res: any = await executeEtlPipeline(row.id)
    if (res.code === 200) {
      ElMessage.success('任务已触发')
      loadSyncTasks()
    }
  } catch (e) {
    // handled by interceptor
  }
}

function gotoSyncDetail(row: any) {
  router.push(`/etl`)
}

// ========== 操作日志 ==========
const logLoading = ref(false)
const logs = ref<any[]>([])

async function loadLogs() {
  logLoading.value = true
  try {
    const res: any = await getLogRecordPage({
      pageNum: 1,
      pageSize: 50,
      moduleName: 'datasource',
      bizId: datasourceId.value
    })
    if (res.code === 200 && res.data) {
      logs.value = res.data.records || []
    } else {
      logs.value = []
    }
  } catch (e) {
    logs.value = []
  } finally {
    logLoading.value = false
  }
}

// ========== 跳转 ==========
function goBack() {
  router.back()
}

// ========== Tab 切换懒加载 ==========
watch(activeTab, (val) => {
  if (val === 'schema' && schemaList.value.length === 0) loadSchemas()
  if (val === 'sync' && syncTasks.value.length === 0) loadSyncTasks()
  if (val === 'log' && logs.value.length === 0) loadLogs()
  if (val === 'preview' && schemaList.value.length === 0) loadSchemas()
})

onMounted(async () => {
  await loadDetail()
  // 根据 query.tab 进入对应面板，并触发懒加载
  const tab = route.query.tab as string
  if (tab) {
    activeTab.value = tab
    await nextTick()
    if (tab === 'preview') {
      loadSchemas()
    } else if (tab === 'schema') {
      loadSchemas()
    } else if (tab === 'sync') {
      loadSyncTasks()
    } else if (tab === 'log') {
      loadLogs()
    }
  }
})
</script>

<style scoped>
.detail-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.header-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  color: #fff !important;
  font-size: 24px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.header-meta {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.header-title-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.header-sub {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.detail-tabs {
  padding: 16px 20px;
  flex: 1;
  min-height: 0;
}

.detail-tabs-inner {
  height: 100%;
}

/* 概览 */
.stat-card {
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;
  border: 1px solid #ebeef5;
}

.stat-card-blue {
  background: linear-gradient(135deg, #f0f9ff 0%, #e0f2fe 100%);
  border-color: #bae6fd;
}

.stat-card-green {
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  border-color: #bbf7d0;
}

.stat-card-amber {
  background: linear-gradient(135deg, #fffbeb 0%, #fef3c7 100%);
  border-color: #fde68a;
}

.stat-label {
  font-size: 12px;
  color: #64748b;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 22px;
  font-weight: 600;
  color: #0f172a;
  margin-bottom: 4px;
}

.stat-sub {
  font-size: 12px;
  color: #64748b;
}

.info-desc {
  margin-top: 8px;
}

/* Schema */
.schema-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.schema-toolbar {
  display: flex;
  gap: 8px;
  align-items: center;
}

.schema-tree-wrapper {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 12px;
  min-height: 320px;
  max-height: 520px;
  overflow-y: auto;
}

.schema-tree-node {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.tree-label {
  flex: 1;
}

.tree-tag {
  margin-left: 4px;
}

/* 预览 */
.preview-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.preview-toolbar {
  display: flex;
  gap: 8px;
  align-items: center;
  flex-wrap: wrap;
}

.preview-table-wrapper {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  height: 460px;
  overflow: hidden;
}

/* 同步任务 / 日志 */
.sync-panel,
.log-panel {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.sync-toolbar,
.log-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sync-tip,
.log-tip {
  font-size: 13px;
  color: #606266;
}
</style>
