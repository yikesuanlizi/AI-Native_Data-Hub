<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">智能洞察</h2>
    </div>

    <div class="insight-layout">
      <!-- 左侧：数据集与分析意图 -->
      <div class="insight-panel card-wrapper">
        <div class="panel-title">分析配置</div>

        <el-form label-position="top" class="insight-form">
          <el-form-item label="数据集">
            <el-select
              v-model="form.datasetId"
              placeholder="请选择数据集"
              filterable
              style="width: 100%"
              @change="handleDatasetChange"
            >
              <el-option
                v-for="d in datasetList"
                :key="d.id"
                :label="d.datasetName"
                :value="d.id"
              />
            </el-select>
          </el-form-item>

          <el-form-item v-if="currentDataset" label="数据集预览">
            <div class="dataset-meta">
              <div><b>名称：</b>{{ currentDataset.datasetName }}</div>
              <div><b>表名：</b>{{ currentDataset.tableName }}</div>
              <div><b>记录数：</b>{{ currentDataset.rowCount ?? '—' }}</div>
              <div v-if="currentDataset.description" class="muted">
                {{ currentDataset.description }}
              </div>
            </div>
          </el-form-item>

          <el-form-item label="分析意图">
            <el-input
              v-model="form.intent"
              type="textarea"
              :rows="6"
              placeholder="请描述你希望分析的内容，如：分析近 30 天用户活跃度趋势，并识别异常波动"
            />
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :icon="MagicStick"
              :loading="generating"
              style="width: 100%"
              @click="handleGenerate"
            >
              生成 AI 洞察
            </el-button>
          </el-form-item>

          <el-form-item label="历史洞察">
            <div class="history-list">
              <div v-if="history.length === 0" class="empty-tip">暂无历史记录</div>
              <div
                v-for="(item, idx) in history"
                :key="idx"
                class="history-item"
                @click="handleViewHistory(item)"
              >
                <div class="history-intent">{{ item.intent }}</div>
                <div class="history-time">{{ item.createTime }}</div>
              </div>
            </div>
          </el-form-item>
        </el-form>
      </div>

      <!-- 右侧：洞察结果 -->
      <div class="result-panel card-wrapper">
        <div class="panel-title">
          <span>AI 洞察结果</span>
          <el-button
            v-if="insightResult"
            type="primary"
            link
            size="small"
            @click="handleCopyResult"
          >
            复制
          </el-button>
        </div>

        <el-empty v-if="!insightResult && !generating" description="请选择数据集并输入分析意图后生成洞察" />

        <div v-if="generating" class="generating">
          <el-icon class="loading-icon"><Loading /></el-icon>
          <span>AI 正在分析数据并生成洞察...</span>
        </div>

        <div v-if="insightResult" class="insight-result">
          <div v-if="insightResult.summary" class="result-section">
            <div class="section-title">摘要</div>
            <div class="section-content">{{ insightResult.summary }}</div>
          </div>

          <div v-if="insightResult.markdown" class="result-section">
            <div class="section-title">详细分析</div>
            <div class="markdown-content" v-html="renderedMarkdown"></div>
          </div>

          <div v-if="insightResult.metrics && insightResult.metrics.length" class="result-section">
            <div class="section-title">关键指标</div>
            <div class="metric-cards">
              <el-card
                v-for="(m, idx) in insightResult.metrics"
                :key="idx"
                shadow="hover"
                class="metric-card"
              >
                <div class="metric-label">{{ m.label }}</div>
                <div class="metric-value" :style="{ color: m.color || 'var(--el-color-primary)' }">
                  {{ m.value }}
                </div>
                <div v-if="m.trend" class="metric-trend" :class="m.trend > 0 ? 'up' : 'down'">
                  {{ m.trend > 0 ? '↑' : '↓' }} {{ Math.abs(m.trend) }}%
                </div>
              </el-card>
            </div>
          </div>

          <div v-if="insightResult.suggestions && insightResult.suggestions.length" class="result-section">
            <div class="section-title">建议</div>
            <ul class="suggestion-list">
              <li v-for="(s, idx) in insightResult.suggestions" :key="idx">{{ s }}</li>
            </ul>
          </div>

          <div v-if="insightResult.sources && insightResult.sources.length" class="result-section">
            <div class="section-title">引用来源</div>
            <div class="source-list">
              <el-tag
                v-for="(s, idx) in insightResult.sources"
                :key="idx"
                size="small"
                effect="plain"
                style="margin: 0 8px 8px 0"
              >
                {{ typeof s === 'string' ? s : s.name || s.title }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { MagicStick, Loading } from '@element-plus/icons-vue'
import { pageDatasets, generateInsight } from '@/api/bi'

const datasetList = ref<any[]>([])
const currentDataset = ref<any>(null)
const generating = ref(false)
const insightResult = ref<any>(null)
const history = ref<any[]>([])

const form = reactive({
  datasetId: '' as number | string,
  intent: ''
})

async function fetchDatasets() {
  try {
    const res: any = await pageDatasets({ pageNum: 1, pageSize: 200 })
    if (res.code === 200 && res.data) {
      datasetList.value = res.data.records || res.data || []
    }
  } catch (e) {
    // handled by interceptor
  }
}

function handleDatasetChange(val: any) {
  currentDataset.value = datasetList.value.find((d) => d.id === val) || null
}

async function handleGenerate() {
  if (!form.datasetId) {
    ElMessage.warning('请选择数据集')
    return
  }
  if (!form.intent.trim()) {
    ElMessage.warning('请输入分析意图')
    return
  }
  generating.value = true
  insightResult.value = null
  try {
    const res: any = await generateInsight({
      datasetId: form.datasetId,
      intent: form.intent
    })
    if (res.code === 200 && res.data) {
      insightResult.value = res.data
      history.value.unshift({
        intent: form.intent,
        result: res.data,
        createTime: new Date().toLocaleString()
      })
      if (history.value.length > 10) {
        history.value = history.value.slice(0, 10)
      }
      ElMessage.success('洞察生成成功')
    }
  } catch (e) {
    // handled by interceptor
  } finally {
    generating.value = false
  }
}

function handleViewHistory(item: any) {
  insightResult.value = item.result
  form.intent = item.intent
}

function handleCopyResult() {
  const text = insightResult.value?.markdown || insightResult.value?.summary || ''
  if (!text) {
    ElMessage.warning('无可复制内容')
    return
  }
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败')
  })
}

// 简易 HTML 过滤，移除 <script>、on* 事件属性、<iframe>，规避 v-html XSS 风险
function sanitizeHtml(html: string): string {
  return html
    .replace(/<script[^>]*>[\s\S]*?<\/script>/gi, '')
    .replace(/<\/?script[^>]*>/gi, '')
    .replace(/\son\w+\s*=\s*("[^"]*"|'[^']*'|[^\s>]+)/gi, '')
    .replace(/<iframe[^>]*>[\s\S]*?<\/iframe>/gi, '')
}

// 简易 markdown 渲染（不依赖外部库）
const renderedMarkdown = computed(() => {
  const md = insightResult.value?.markdown || ''
  if (!md) return ''
  const html = md
    .replace(/^### (.+)$/gm, '<h3>$1</h3>')
    .replace(/^## (.+)$/gm, '<h2>$1</h2>')
    .replace(/^# (.+)$/gm, '<h1>$1</h1>')
    .replace(/\*\*([^*]+)\*\*/g, '<strong>$1</strong>')
    .replace(/\*([^*]+)\*/g, '<em>$1</em>')
    .replace(/`([^`]+)`/g, '<code>$1</code>')
    .replace(/^- (.+)$/gm, '<li>$1</li>')
    .replace(/(<li>[\s\S]*?<\/li>)/g, '<ul>$1</ul>')
    .replace(/^---$/gm, '<hr/>')
    .replace(/\n{2,}/g, '</p><p>')
    .replace(/\n/g, '<br/>')
  return sanitizeHtml('<p>' + html + '</p>')
})

onMounted(() => {
  fetchDatasets()
})
</script>

<style scoped>
.insight-layout {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}
.insight-panel {
  flex: 0 0 360px;
  width: 360px;
}
.result-panel {
  flex: 1;
  min-width: 0;
}
.panel-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.insight-form :deep(.el-form-item) {
  margin-bottom: 18px;
}
.dataset-meta {
  background: #f5f7fa;
  padding: 10px 12px;
  border-radius: 4px;
  font-size: 13px;
  line-height: 1.8;
  width: 100%;
}
.muted {
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}
.history-list {
  width: 100%;
  max-height: 200px;
  overflow-y: auto;
}
.empty-tip {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  padding: 8px 0;
}
.history-item {
  padding: 8px 10px;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.2s;
  margin-bottom: 4px;
}
.history-item:hover {
  background: #f5f7fa;
}
.history-intent {
  font-size: 13px;
  color: var(--el-text-color-primary);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.history-time {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 2px;
}
.generating {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  color: var(--el-text-color-secondary);
}
.loading-icon {
  font-size: 32px;
  margin-bottom: 12px;
  animation: rotate 1.5s linear infinite;
}
@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
.insight-result {
  line-height: 1.6;
}
.result-section {
  margin-bottom: 24px;
}
.section-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  padding-left: 8px;
  border-left: 3px solid var(--el-color-primary);
}
.section-content {
  font-size: 14px;
  color: var(--el-text-color-regular);
}
.markdown-content {
  font-size: 14px;
  line-height: 1.8;
}
.markdown-content :deep(h1),
.markdown-content :deep(h2),
.markdown-content :deep(h3) {
  margin: 12px 0 8px;
}
.markdown-content :deep(code) {
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 13px;
}
.markdown-content :deep(ul) {
  padding-left: 24px;
}
.metric-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 12px;
}
.metric-card :deep(.el-card__body) {
  padding: 16px;
}
.metric-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-bottom: 8px;
}
.metric-value {
  font-size: 22px;
  font-weight: 600;
}
.metric-trend {
  font-size: 12px;
  margin-top: 4px;
}
.metric-trend.up {
  color: var(--el-color-success);
}
.metric-trend.down {
  color: var(--el-color-danger);
}
.suggestion-list {
  padding-left: 20px;
  margin: 0;
  font-size: 14px;
  line-height: 1.8;
}
.source-list {
  display: flex;
  flex-wrap: wrap;
}
</style>
