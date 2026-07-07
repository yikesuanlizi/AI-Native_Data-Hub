<template>
  <div class="page-container datasource-page">
    <div class="page-header">
      <h2 class="page-title">数据源管理</h2>
      <el-button type="primary" :icon="Plus" @click="openAddDialog">
        新增数据源
      </el-button>
    </div>

    <div class="ds-layout">
      <!-- 左侧分类导航 -->
      <div class="ds-sidebar card-wrapper" :class="{ collapsed: categoryCollapsed }">
        <div class="sidebar-header">
          <span class="sidebar-title">
            <el-icon><Folder /></el-icon>
            <span v-if="!categoryCollapsed">数据源分类</span>
          </span>
          <el-icon class="collapse-icon" @click="categoryCollapsed = !categoryCollapsed">
            <ArrowLeft v-if="!categoryCollapsed" />
            <ArrowRight v-else />
          </el-icon>
        </div>
        <el-menu
          :default-active="activeCategory"
          :collapse="categoryCollapsed"
          :collapse-transition="false"
          class="category-menu"
          @select="handleCategorySelect"
        >
          <el-menu-item index="ALL">
            <el-icon><Grid /></el-icon>
            <template #title>
              <span class="cat-label">全部</span>
              <el-badge :value="totalCount" :max="9999" class="cat-badge" />
            </template>
          </el-menu-item>
          <el-menu-item
            v-for="cat in DATASOURCE_CATEGORIES"
            :key="cat.key"
            :index="cat.key"
          >
            <el-icon><component :is="iconMap[cat.icon]" /></el-icon>
            <template #title>
              <span class="cat-label">{{ cat.label }}</span>
              <el-badge
                :value="categoryCountMap[cat.key] || 0"
                :max="9999"
                class="cat-badge"
                :type="(categoryCountMap[cat.key] || 0) > 0 ? 'primary' : 'info'"
              />
            </template>
          </el-menu-item>
        </el-menu>
      </div>

      <!-- 右侧列表 -->
      <div class="ds-content card-wrapper">
        <!-- 顶部筛选 -->
        <div class="filter-bar">
          <el-input
            v-model="queryForm.keyword"
            placeholder="搜索数据源名称 / 主机"
            clearable
            :prefix-icon="Search"
            style="width: 240px"
            @keyup.enter="fetchList"
          />
          <el-select
            v-model="queryForm.sourceType"
            placeholder="数据源类型"
            clearable
            filterable
            style="width: 180px"
          >
            <el-option-group
              v-for="cat in DATASOURCE_CATEGORIES"
              :key="cat.key"
              :label="cat.label"
            >
              <el-option
                v-for="t in cat.types"
                :key="t"
                :label="getTypeLabel(t)"
                :value="t"
              />
            </el-option-group>
          </el-select>
          <el-select
            v-model="queryForm.status"
            placeholder="状态"
            clearable
            style="width: 140px"
          >
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
          <el-button type="primary" :icon="Search" @click="onSearch">查询</el-button>
          <el-button :icon="Refresh" @click="resetQuery">重置</el-button>
          <div class="flex-1"></div>
          <span class="result-tip" v-if="activeCategory !== 'ALL'">
            当前分类：{{ currentCategoryLabel }}
          </span>
        </div>

        <el-table
          :data="tableData"
          v-loading="loading"
          stripe
          @row-click="handleRowClick"
          highlight-current-row
        >
          <el-table-column prop="sourceName" label="名称" min-width="180">
            <template #default="{ row }">
              <div class="ds-name-cell">
                <span class="ds-name-text">{{ row.sourceName }}</span>
                <span class="ds-remark" v-if="row.remark">{{ row.remark }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="sourceType" label="类型" width="140">
            <template #default="{ row }">
              <el-tag
                size="small"
                :style="getTypeTagStyle(row.sourceType)"
                effect="dark"
              >
                {{ getTypeLabel(row.sourceType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="分类" width="130">
            <template #default="{ row }">
              <span class="ds-category">{{ getCategoryLabel(row.sourceType) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="主机 / 地址" min-width="180">
            <template #default="{ row }">
              <span v-if="row.host">{{ row.host }}{{ row.port ? ':' + row.port : '' }}</span>
              <span v-else-if="row.endpoint">{{ row.endpoint }}</span>
              <span v-else-if="row.url">{{ row.url }}</span>
              <span v-else-if="row.broker">{{ row.broker }}{{ row.port ? ':' + row.port : '' }}</span>
              <span v-else-if="row.filePath">{{ row.filePath }}</span>
              <span v-else class="text-muted">—</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="lastSyncTime" label="最近同步时间" width="170">
            <template #default="{ row }">
              <span v-if="row.lastSyncTime">{{ row.lastSyncTime }}</span>
              <span v-else class="text-muted">—</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="280" fixed="right">
            <template #default="{ row }">
              <el-button type="success" link size="small" @click.stop="handleTest(row)">
                测试
              </el-button>
              <el-button type="primary" link size="small" @click.stop="handleScan(row)">
                扫描 Schema
              </el-button>
              <el-button type="warning" link size="small" @click.stop="handlePreview(row)">
                预览
              </el-button>
              <el-button type="primary" link size="small" @click.stop="handleEdit(row)">
                编辑
              </el-button>
              <el-button type="danger" link size="small" @click.stop="handleDelete(row)">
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
    </div>

    <!-- 新增/编辑数据源对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="780px"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <el-steps :active="step" align-center finish-status="success" class="ds-steps">
        <el-step title="选择分类" description="数据源大类" />
        <el-step title="选择类型" description="具体数据源" />
        <el-step title="填写信息" description="连接参数" />
      </el-steps>

      <!-- 第一步：选择分类 -->
      <div v-if="step === 0" class="step-panel">
        <div class="category-grid">
          <div
            v-for="cat in DATASOURCE_CATEGORIES"
            :key="cat.key"
            class="category-card"
            :class="{ active: form.category === cat.key }"
            @click="selectCategory(cat.key)"
          >
            <el-icon class="cat-card-icon"><component :is="iconMap[cat.icon]" /></el-icon>
            <div class="cat-card-label">{{ cat.label }}</div>
            <div class="cat-card-types">{{ cat.types.length }} 种</div>
          </div>
        </div>
      </div>

      <!-- 第二步：选择具体类型 -->
      <div v-else-if="step === 1" class="step-panel">
        <div class="type-grid">
          <div
            v-for="t in currentCategoryTypes"
            :key="t"
            class="type-card"
            :class="{ active: form.sourceType === t }"
            @click="selectType(t)"
          >
            <el-icon class="type-card-icon"><component :is="iconMap[currentCategoryIcon]" /></el-icon>
            <span class="type-card-label">{{ getTypeLabel(t) }}</span>
          </div>
        </div>
      </div>

      <!-- 第三步：填写连接信息 -->
      <div v-else-if="step === 2" class="step-panel">
        <el-form
          ref="formRef"
          :model="form"
          :rules="formRules"
          label-width="120px"
          class="ds-form"
        >
          <!-- 通用字段 -->
          <el-form-item label="数据源名称" prop="sourceName">
            <el-input v-model="form.sourceName" placeholder="请输入数据源名称" />
          </el-form-item>
          <el-form-item label="数据源类型" prop="sourceType">
            <el-input :model-value="getTypeLabel(form.sourceType)" disabled />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
          </el-form-item>

          <!-- 关系型/数仓数据库 -->
          <template v-if="isDbLike">
            <el-row :gutter="12">
              <el-col :span="16">
                <el-form-item label="Host" prop="host">
                  <el-input v-model="form.host" placeholder="如: localhost" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="端口" prop="port">
                  <el-input-number v-model="form.port" :min="1" :max="65535" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="Database" prop="databaseName">
              <el-input v-model="form.databaseName" placeholder="数据库名称" />
            </el-form-item>
            <el-form-item label="Schema" prop="schemaName">
              <el-input v-model="form.schemaName" placeholder="选填，如 public" />
            </el-form-item>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="form.username" placeholder="数据库用户名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="密码" prop="plainPassword">
                  <el-input v-model="form.plainPassword" type="password" show-password placeholder="数据库密码" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="字符集">
                  <el-input v-model="form.charset" placeholder="如: utf8mb4" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="连接池大小">
                  <el-input-number v-model="form.poolSize" :min="1" :max="100" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
          </template>

          <!-- 对象存储 -->
          <template v-else-if="form.category === 'OBJECT_STORAGE'">
            <el-form-item label="Endpoint" prop="endpoint">
              <el-input v-model="form.endpoint" placeholder="如: https://s3.amazonaws.com" />
            </el-form-item>
            <el-form-item label="Bucket" prop="bucket">
              <el-input v-model="form.bucket" placeholder="Bucket 名称" />
            </el-form-item>
            <el-form-item label="Region" prop="region">
              <el-input v-model="form.region" placeholder="如: us-east-1" />
            </el-form-item>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="AccessKey" prop="accessKey">
                  <el-input v-model="form.accessKey" placeholder="AccessKey" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="SecretKey" prop="secretKey">
                  <el-input v-model="form.secretKey" type="password" show-password placeholder="SecretKey" />
                </el-form-item>
              </el-col>
            </el-row>
          </template>

          <!-- HTTP API -->
          <template v-else-if="form.category === 'HTTP_API'">
            <el-form-item label="URL" prop="url">
              <el-input v-model="form.url" placeholder="如: https://api.example.com/v1" />
            </el-form-item>
            <el-form-item label="Method" prop="method">
              <el-select v-model="form.method" style="width: 100%">
                <el-option label="GET" value="GET" />
                <el-option label="POST" value="POST" />
                <el-option label="PUT" value="PUT" />
                <el-option label="DELETE" value="DELETE" />
              </el-select>
            </el-form-item>
            <el-form-item label="Headers">
              <el-input
                v-model="form.headers"
                type="textarea"
                :rows="3"
                placeholder='JSON 格式，如 {"Content-Type":"application/json"}'
              />
            </el-form-item>
            <el-form-item label="Token">
              <el-input v-model="form.token" type="password" show-password placeholder="认证 Token" />
            </el-form-item>
            <el-form-item label="分页方式">
              <el-select v-model="form.pagingMode" style="width: 100%" clearable>
                <el-option label="无分页" value="none" />
                <el-option label="页码" value="page" />
                <el-option label="偏移量" value="offset" />
                <el-option label="游标" value="cursor" />
              </el-select>
            </el-form-item>
          </template>

          <!-- 消息队列 -->
          <template v-else-if="form.category === 'MESSAGE_QUEUE'">
            <el-row :gutter="12">
              <el-col :span="16">
                <el-form-item label="Broker" prop="broker">
                  <el-input v-model="form.broker" placeholder="如: 127.0.0.1" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="端口" prop="port">
                  <el-input-number v-model="form.port" :min="1" :max="65535" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="Topic" prop="topic">
              <el-input v-model="form.topic" placeholder="Topic 名称" />
            </el-form-item>
            <el-form-item label="ConsumerGroup">
              <el-input v-model="form.consumerGroup" placeholder="消费者组（选填）" />
            </el-form-item>
          </template>

          <!-- NoSQL -->
          <template v-else-if="form.category === 'NOSQL'">
            <el-row :gutter="12">
              <el-col :span="16">
                <el-form-item label="Host" prop="host">
                  <el-input v-model="form.host" placeholder="如: localhost" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="端口" prop="port">
                  <el-input-number v-model="form.port" :min="1" :max="65535" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <template v-if="form.sourceType === 'mongodb' || form.sourceType === 'cassandra'">
              <el-form-item label="Database" prop="databaseName">
                <el-input v-model="form.databaseName" placeholder="数据库名称" />
              </el-form-item>
              <el-row :gutter="12">
                <el-col :span="12">
                  <el-form-item label="用户名" prop="username">
                    <el-input v-model="form.username" placeholder="用户名" />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="密码" prop="plainPassword">
                    <el-input v-model="form.plainPassword" type="password" show-password placeholder="密码" />
                  </el-form-item>
                </el-col>
              </el-row>
            </template>
            <template v-else-if="form.sourceType === 'redis'">
              <el-form-item label="密码" prop="plainPassword">
                <el-input v-model="form.plainPassword" type="password" show-password placeholder="Redis 密码" />
              </el-form-item>
              <el-form-item label="Database">
                <el-input-number v-model="form.databaseName" :min="0" :max="16" style="width: 100%" placeholder="db index" />
              </el-form-item>
            </template>
          </template>

          <!-- 文件 -->
          <template v-else-if="form.category === 'FILE'">
            <el-form-item label="文件路径" prop="filePath">
              <el-input v-model="form.filePath" placeholder="如: /data/files/example.csv" />
            </el-form-item>
            <el-form-item label="文件类型" prop="sourceType">
              <el-input :model-value="getTypeLabel(form.sourceType)" disabled />
            </el-form-item>
            <el-form-item label="编码">
              <el-input v-model="form.encoding" placeholder="如: UTF-8" />
            </el-form-item>
          </template>

          <!-- 知识库 -->
          <template v-else-if="form.category === 'KNOWLEDGE_BASE'">
            <el-form-item label="来源类型" prop="kbSourceType">
              <el-radio-group v-model="form.kbSourceType">
                <el-radio-button label="upload">上传</el-radio-button>
                <el-radio-button label="git">Git</el-radio-button>
                <el-radio-button label="url">URL</el-radio-button>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="路径 / URL" prop="kbPath">
              <el-input
                v-model="form.kbPath"
                :placeholder="form.kbSourceType === 'git' ? 'Git 仓库地址' : form.kbSourceType === 'url' ? '文档 URL' : '本地路径'"
              />
            </el-form-item>
          </template>

          <!-- 搜索引擎 -->
          <template v-else-if="form.category === 'SEARCH_ENGINE'">
            <el-row :gutter="12">
              <el-col :span="16">
                <el-form-item label="Host" prop="host">
                  <el-input v-model="form.host" placeholder="如: localhost" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="端口" prop="port">
                  <el-input-number v-model="form.port" :min="1" :max="65535" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="Index" prop="indexName">
              <el-input v-model="form.indexName" placeholder="索引名称" />
            </el-form-item>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item label="用户名">
                  <el-input v-model="form.username" placeholder="选填" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="密码">
                  <el-input v-model="form.plainPassword" type="password" show-password placeholder="选填" />
                </el-form-item>
              </el-col>
            </el-row>
          </template>

          <!-- 实时流 -->
          <template v-else-if="form.category === 'STREAM'">
            <el-row :gutter="12">
              <el-col :span="16">
                <el-form-item label="Broker" prop="broker">
                  <el-input v-model="form.broker" placeholder="如: 127.0.0.1" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="端口" prop="port">
                  <el-input-number v-model="form.port" :min="1" :max="65535" style="width: 100%" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="Topic" prop="topic">
              <el-input v-model="form.topic" placeholder="Topic 名称" />
            </el-form-item>
            <el-form-item label="QoS">
              <el-input-number v-model="form.qos" :min="0" :max="2" style="width: 100%" />
            </el-form-item>
          </template>

          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button v-if="step > 0" @click="step--">上一步</el-button>
          <el-button v-if="step === 0" type="primary" :disabled="!form.category" @click="goToStep2">
            下一步
          </el-button>
          <el-button v-if="step === 1" type="primary" :disabled="!form.sourceType" @click="goToStep3">
            下一步
          </el-button>
          <el-button v-if="step === 2" type="info" @click="handleTestConnection">
            测试连接
          </el-button>
          <el-button v-if="step === 2" type="primary" @click="handleSubmit">
            确定
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance } from 'element-plus'
import {
  Plus, Search, Refresh, Grid, Folder, ArrowUp, ArrowDown,
  Coin, DataBoard, Files, Document, Link, ChatDotRound,
  Histogram, Reading, DataLine
} from '@element-plus/icons-vue'
import {
  getDatasourcePage,
  getDatasourceList,
  createDatasource,
  updateDatasource,
  deleteDatasource,
  testDatasource,
  getDatasourceDetail,
  scanSchema
} from '@/api/datasource'
import { useRouter } from 'vue-router'

const router = useRouter()

// ========== 数据源分类 ==========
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

// 类型标签颜色映射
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

// 类型显示标签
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

// 图标映射
const iconMap: Record<string, any> = {
  Coin, DataBoard, Files, Document, Link, ChatDotRound,
  Histogram, Search, Reading, DataLine, Grid, Folder
}

function getTypeLabel(t: string) {
  return TYPE_LABELS[t] || t
}

function getTypeTagStyle(t: string) {
  const color = TYPE_COLORS[t] || '#64748b'
  return {
    backgroundColor: color,
    borderColor: color,
    color: '#fff'
  }
}

function getCategoryLabel(type: string) {
  const t = (type || '').toLowerCase()
  for (const cat of DATASOURCE_CATEGORIES) {
    if (cat.types.includes(t)) return cat.label
  }
  return '—'
}

function getCategoryByKey(key: string) {
  return DATASOURCE_CATEGORIES.find(c => c.key === key)
}

// ========== 列表查询 ==========
const loading = ref(false)
const tableData = ref<any[]>([])
const total = ref(0)
const activeCategory = ref<string>('ALL')
const categoryCollapsed = ref(false)

const queryForm = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  sourceType: '',
  status: undefined as number | undefined,
  category: 'ALL'
})

const currentCategoryLabel = computed(() => {
  if (activeCategory.value === 'ALL') return '全部'
  return getCategoryByKey(activeCategory.value)?.label || ''
})

const currentCategoryTypes = computed(() => {
  return getCategoryByKey(form.category)?.types || []
})

const currentCategoryIcon = computed(() => {
  return getCategoryByKey(form.category)?.icon || 'Document'
})

const totalCount = computed(() => total.value)
const allDatasources = ref<any[]>([])
const categoryCountMap = computed<Record<string, number>>(() => {
  const map: Record<string, number> = {}
  for (const ds of allDatasources.value) {
    const type = (ds.sourceType || '').toLowerCase()
    for (const cat of DATASOURCE_CATEGORIES) {
      if (cat.types.includes(type)) {
        map[cat.key] = (map[cat.key] || 0) + 1
        break
      }
    }
  }
  return map
})

async function fetchAllForStats() {
  try {
    const res: any = await getDatasourceList()
    if (res.code === 200 && res.data) {
      allDatasources.value = res.data || []
    }
  } catch (e) {
    // ignore
  }
}

async function fetchList() {
  loading.value = true
  try {
    const params: any = {
      pageNum: queryForm.pageNum,
      pageSize: queryForm.pageSize
    }
    if (queryForm.keyword) params.keyword = queryForm.keyword
    if (queryForm.sourceType) params.sourceType = queryForm.sourceType
    if (queryForm.status !== undefined && queryForm.status !== null) params.status = queryForm.status
    if (activeCategory.value !== 'ALL') params.category = activeCategory.value
    const res: any = await getDatasourcePage(params)
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    } else {
      tableData.value = []
      total.value = 0
    }
  } catch (e) {
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function onSearch() {
  queryForm.pageNum = 1
  fetchList()
}

function resetQuery() {
  queryForm.keyword = ''
  queryForm.sourceType = ''
  queryForm.status = undefined
  queryForm.pageNum = 1
  activeCategory.value = 'ALL'
  fetchList()
}

function handleCategorySelect(key: string) {
  activeCategory.value = key
  queryForm.pageNum = 1
  fetchList()
}

function handleRowClick(row: any) {
  router.push(`/datasource/${row.id}`)
}

// ========== 新增/编辑对话框 ==========
const dialogVisible = ref(false)
const dialogTitle = ref('新增数据源')
const step = ref(0)
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const form = reactive(getInitialForm())

function getInitialForm() {
  return {
    id: null as number | null,
    category: '' as string,
    sourceName: '',
    sourceType: '',
    status: 1,
    // 通用 DB
    host: 'localhost',
    port: 5432,
    databaseName: '',
    schemaName: '',
    username: '',
    plainPassword: '',
    charset: 'utf8mb4',
    poolSize: 10,
    // 对象存储
    endpoint: '',
    bucket: '',
    region: '',
    accessKey: '',
    secretKey: '',
    // HTTP API
    url: '',
    method: 'GET',
    headers: '',
    token: '',
    pagingMode: 'none',
    // 消息队列 / 流
    broker: '',
    topic: '',
    consumerGroup: '',
    qos: 1,
    // 文件
    filePath: '',
    encoding: 'UTF-8',
    // 知识库
    kbSourceType: 'upload',
    kbPath: '',
    // 搜索引擎
    indexName: '',
    // 其他
    remark: ''
  }
}

const isDbLike = computed(() => {
  return ['RELATIONAL_DB', 'WAREHOUSE_DB'].includes(form.category)
})

const formRules = computed(() => {
  const rules: Record<string, any> = {
    sourceName: [{ required: true, message: '请输入数据源名称', trigger: 'blur' }],
    sourceType: [{ required: true, message: '请选择数据源类型', trigger: 'change' }]
  }
  if (isDbLike.value) {
    rules.host = [{ required: true, message: '请输入主机地址', trigger: 'blur' }]
    rules.port = [{ required: true, message: '请输入端口', trigger: 'blur' }]
    rules.databaseName = [{ required: true, message: '请输入数据库名称', trigger: 'blur' }]
    rules.username = [{ required: true, message: '请输入用户名', trigger: 'blur' }]
  } else if (form.category === 'OBJECT_STORAGE') {
    rules.endpoint = [{ required: true, message: '请输入 Endpoint', trigger: 'blur' }]
    rules.bucket = [{ required: true, message: '请输入 Bucket', trigger: 'blur' }]
    rules.accessKey = [{ required: true, message: '请输入 AccessKey', trigger: 'blur' }]
    rules.secretKey = [{ required: true, message: '请输入 SecretKey', trigger: 'blur' }]
  } else if (form.category === 'HTTP_API') {
    rules.url = [{ required: true, message: '请输入 URL', trigger: 'blur' }]
    rules.method = [{ required: true, message: '请选择 Method', trigger: 'change' }]
  } else if (form.category === 'MESSAGE_QUEUE') {
    rules.broker = [{ required: true, message: '请输入 Broker', trigger: 'blur' }]
    rules.port = [{ required: true, message: '请输入端口', trigger: 'blur' }]
    rules.topic = [{ required: true, message: '请输入 Topic', trigger: 'blur' }]
  } else if (form.category === 'NOSQL') {
    rules.host = [{ required: true, message: '请输入 Host', trigger: 'blur' }]
    rules.port = [{ required: true, message: '请输入端口', trigger: 'blur' }]
    if (form.sourceType === 'mongodb' || form.sourceType === 'cassandra') {
      rules.databaseName = [{ required: true, message: '请输入 Database', trigger: 'blur' }]
      rules.username = [{ required: true, message: '请输入用户名', trigger: 'blur' }]
    } else if (form.sourceType === 'redis') {
      rules.plainPassword = [{ required: true, message: '请输入密码', trigger: 'blur' }]
    }
  } else if (form.category === 'FILE') {
    rules.filePath = [{ required: true, message: '请输入文件路径', trigger: 'blur' }]
  } else if (form.category === 'KNOWLEDGE_BASE') {
    rules.kbPath = [{ required: true, message: '请输入路径或 URL', trigger: 'blur' }]
  } else if (form.category === 'SEARCH_ENGINE') {
    rules.host = [{ required: true, message: '请输入 Host', trigger: 'blur' }]
    rules.port = [{ required: true, message: '请输入端口', trigger: 'blur' }]
    rules.indexName = [{ required: true, message: '请输入 Index', trigger: 'blur' }]
  } else if (form.category === 'STREAM') {
    rules.broker = [{ required: true, message: '请输入 Broker', trigger: 'blur' }]
    rules.port = [{ required: true, message: '请输入端口', trigger: 'blur' }]
    rules.topic = [{ required: true, message: '请输入 Topic', trigger: 'blur' }]
  }
  return rules
})

function openAddDialog() {
  isEdit.value = false
  dialogTitle.value = '新增数据源'
  Object.assign(form, getInitialForm())
  step.value = 0
  dialogVisible.value = true
}

function selectCategory(key: string) {
  form.category = key
}

function goToStep2() {
  if (!form.category) {
    ElMessage.warning('请先选择数据源分类')
    return
  }
  step.value = 1
}

function selectType(t: string) {
  form.sourceType = t
  // 设置默认端口
  form.port = getDefaultPort(t)
}

function getDefaultPort(t: string): number {
  const portMap: Record<string, number> = {
    mysql: 3306, mariadb: 3306, oceanbase: 2881, tidb: 4000,
    postgresql: 5432, kingbase: 54321,
    oracle: 1521, dameng: 5236, db2: 50000, sqlserver: 1433,
    clickhouse: 8123, hive: 10000, doris: 9030, starrocks: 9030, greenplum: 5432,
    minio: 9000, s3: 443, oss: 443, cos: 443, obs: 443,
    kafka: 9092, rabbitmq: 5672, rocketmq: 9876,
    mongodb: 27017, redis: 6379, cassandra: 9042,
    elasticsearch: 9200, opensearch: 9200,
    mqtt: 1883, websocket: 80, iot: 8883
  }
  return portMap[t] || 80
}

function goToStep3() {
  if (!form.sourceType) {
    ElMessage.warning('请先选择具体类型')
    return
  }
  step.value = 2
}

async function handleEdit(row: any) {
  isEdit.value = true
  dialogTitle.value = '编辑数据源'
  Object.assign(form, getInitialForm())
  try {
    const res: any = await getDatasourceDetail(row.id)
    if (res.code === 200 && res.data) {
      Object.assign(form, res.data)
      // 反推分类
      const cat = DATASOURCE_CATEGORIES.find(c => c.types.includes(res.data.sourceType))
      if (cat) form.category = cat.key
      form.plainPassword = res.data.plainApiKey || ''
    } else {
      Object.assign(form, row)
      const cat = DATASOURCE_CATEGORIES.find(c => c.types.includes(row.sourceType))
      if (cat) form.category = cat.key
    }
  } catch (e) {
    Object.assign(form, row)
    const cat = DATASOURCE_CATEGORIES.find(c => c.types.includes(row.sourceType))
    if (cat) form.category = cat.key
  }
  step.value = 2
  dialogVisible.value = true
}

async function handleTest(row: any) {
  try {
    const res: any = await testDatasource(row)
    if (res.code === 200) {
      ElMessage.success('连接测试成功')
    }
  } catch (e) {
    // handled by interceptor
  }
}

async function handleTestConnection() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      const res: any = await testDatasource(form)
      if (res.code === 200) {
        ElMessage.success('连接测试成功')
      }
    } catch (e) {
      // handled by interceptor
    }
  })
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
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
      // handled by interceptor
    }
  })
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm(
      `确定要删除数据源 "${row.sourceName}" 吗？`,
      '提示',
      { type: 'warning', confirmButtonText: '确定', cancelButtonText: '取消' }
    )
    const res: any = await deleteDatasource(row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      fetchList()
    }
  } catch {
    // cancelled
  }
}

async function handleScan(row: any) {
  try {
    const res: any = await scanSchema(row.id)
    if (res.code === 200) {
      ElMessage.success('Schema 扫描已触发')
      fetchList()
    }
  } catch (e) {
    // handled by interceptor
  }
}

function handlePreview(row: any) {
  router.push(`/datasource/${row.id}?tab=preview`)
}

onMounted(() => {
  fetchList()
  fetchAllForStats()
})
</script>

<style scoped>
.datasource-page {
  height: 100%;
}

.ds-layout {
  display: flex;
  gap: 16px;
  align-items: stretch;
}

.ds-sidebar {
  width: 240px;
  flex-shrink: 0;
  padding: 12px 0 16px;
  max-height: calc(100vh - 140px);
  overflow-y: auto;
  transition: width 0.3s;
}

.ds-sidebar.collapsed {
  width: 64px;
}

.ds-sidebar.collapsed .sidebar-header {
  flex-direction: column;
  padding: 0 0 12px;
  gap: 6px;
  align-items: center;
  justify-content: center;
}

.ds-sidebar.collapsed .sidebar-title {
  justify-content: center;
}

.ds-sidebar.collapsed .cat-badge {
  display: none;
}

.ds-sidebar.collapsed .category-menu {
  border-right: none;
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px 12px;
  border-bottom: 1px solid #ebeef5;
}

.sidebar-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 6px;
}

.collapse-icon {
  cursor: pointer;
  color: #909399;
}

.collapse-icon:hover {
  color: #0284c7;
}

.category-menu {
  border-right: none;
  --el-menu-hover-bg-color: #f0f9ff;
  --el-menu-text-color: #475569;
  --el-menu-active-color: #0284c7;
}

.category-menu :deep(.el-menu-item) {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 42px;
  line-height: 42px;
  color: #475569;
}

.category-menu :deep(.el-menu-item:hover) {
  background-color: #f0f9ff !important;
  color: #0284c7 !important;
}

.category-menu :deep(.el-menu-item.is-active) {
  background-color: #e0f2fe !important;
  color: #0284c7 !important;
  font-weight: 500;
}

.cat-label {
  flex: 1;
}

.cat-badge {
  margin-left: 4px;
}

.ds-content {
  flex: 1;
  min-width: 0;
}

.flex-1 {
  flex: 1;
}

.result-tip {
  font-size: 12px;
  color: #909399;
}

.ds-name-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.ds-name-text {
  font-weight: 500;
  color: #303133;
}

.ds-remark {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 200px;
}

.ds-category {
  font-size: 12px;
  color: #606266;
}

.text-muted {
  color: #c0c4cc;
}

/* 步骤条 */
.ds-steps {
  margin-bottom: 24px;
}

.step-panel {
  min-height: 320px;
}

/* 分类卡片网格 */
.category-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.category-card {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  padding: 18px 12px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  background: #fff;
}

.category-card:hover {
  border-color: #0284c7;
  box-shadow: 0 2px 8px rgba(2, 132, 199, 0.15);
}

.category-card.active {
  border-color: #0284c7;
  background: #f0f9ff;
  box-shadow: 0 2px 8px rgba(2, 132, 199, 0.2);
}

.cat-card-icon {
  font-size: 28px;
  color: #0284c7;
  margin-bottom: 8px;
}

.cat-card-label {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.cat-card-types {
  font-size: 11px;
  color: #909399;
}

/* 类型卡片网格 */
.type-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.type-card {
  border: 1px solid #ebeef5;
  border-radius: 6px;
  padding: 14px 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  background: #fff;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.type-card:hover {
  border-color: #0284c7;
}

.type-card.active {
  border-color: #0284c7;
  background: #f0f9ff;
  color: #0284c7;
}

.type-card-icon {
  font-size: 22px;
  color: #0284c7;
}

.type-card-label {
  font-size: 12px;
  font-weight: 500;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.ds-form {
  padding-right: 12px;
}

/* 响应式 */
@media (max-width: 1100px) {
  .ds-layout {
    flex-direction: column;
  }
  .ds-sidebar {
    width: 100%;
    max-height: none;
  }
  .category-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .type-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>
