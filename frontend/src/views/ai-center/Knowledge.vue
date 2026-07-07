<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">知识库问答</h2>
      <el-button :icon="Refresh" @click="handleClear">清空对话</el-button>
    </div>

    <div class="qa-layout">
      <!-- 左侧：知识库 / 历史 -->
      <div class="side-panel card-wrapper">
        <div class="panel-title">知识库</div>
        <el-select
          v-model="knowledgeBaseId"
          placeholder="选择知识库"
          filterable
          style="width: 100%; margin-bottom: 12px"
          @change="handleKbChange"
        >
          <el-option
            v-for="kb in knowledgeBaseList"
            :key="kb.id"
            :label="kb.name"
            :value="kb.id"
          />
        </el-select>

        <div class="panel-title">历史会话</div>
        <div class="history-list">
          <div v-if="historyList.length === 0" class="empty-tip">暂无历史</div>
          <div
            v-for="(item, idx) in historyList"
            :key="idx"
            class="history-item"
            @click="handleViewHistory(item)"
          >
            <div class="history-q">{{ item.question }}</div>
            <div class="history-time">{{ item.time }}</div>
          </div>
        </div>
      </div>

      <!-- 右侧：对话流 -->
      <div class="chat-panel card-wrapper">
        <div class="chat-header">
          <span>智能问答</span>
          <span v-if="currentKb" class="current-kb">
            当前知识库：{{ currentKb.name }}
          </span>
        </div>

        <div ref="chatBoxRef" class="chat-body">
          <el-empty
            v-if="messages.length === 0"
            description="请输入您的问题，AI 将基于知识库给出回答"
          />
          <div
            v-for="(msg, idx) in messages"
            :key="idx"
            class="message-item"
            :class="msg.role"
          >
            <div class="message-avatar">
              <el-icon v-if="msg.role === 'user'"><User /></el-icon>
              <el-icon v-else><ChatDotRound /></el-icon>
            </div>
            <div class="message-content">
              <div class="message-text" v-html="renderMarkdown(msg.content)"></div>
              <div v-if="msg.sources && msg.sources.length" class="message-sources">
                <div class="sources-title">引用来源：</div>
                <div
                  v-for="(src, sIdx) in msg.sources"
                  :key="sIdx"
                  class="source-item"
                >
                  <el-link type="primary" :underline="false">
                    [{{ sIdx + 1 }}] {{ src.title || src.name || src }}
                  </el-link>
                  <div v-if="src.snippet" class="source-snippet">{{ src.snippet }}</div>
                </div>
              </div>
              <div class="message-time">{{ msg.time }}</div>
            </div>
          </div>
          <div v-if="asking" class="message-item assistant">
            <div class="message-avatar">
              <el-icon class="loading-icon"><Loading /></el-icon>
            </div>
            <div class="message-content">
              <div class="typing">AI 正在思考...</div>
            </div>
          </div>
        </div>

        <div class="chat-input">
          <el-input
            v-model="question"
            type="textarea"
            :rows="3"
            placeholder="输入您的问题，按 Enter 发送，Shift+Enter 换行"
            resize="none"
            @keydown.enter="handleEnter"
          />
          <el-button
            type="primary"
            :icon="Promotion"
            :loading="asking"
            @click="handleAsk"
          >
            发送
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, User, ChatDotRound, Loading, Promotion } from '@element-plus/icons-vue'
import { chatWithAi } from '@/api/agent'

const knowledgeBaseId = ref<number | string>('')
const knowledgeBaseList = ref<any[]>([])
const currentKb = ref<any>(null)
const question = ref('')
const asking = ref(false)
const chatBoxRef = ref<HTMLElement>()

interface Message {
  role: 'user' | 'assistant'
  content: string
  sources?: any[]
  time: string
}

const messages = ref<Message[]>([])
const historyList = ref<any[]>([])

function handleKbChange(val: any) {
  currentKb.value = knowledgeBaseList.value.find((k) => k.id === val) || null
}

async function fetchKnowledgeBases() {
  // 暂用占位数据，实际由 @/api/knowledge 提供
  knowledgeBaseList.value = [
    { id: 1, name: '企业数据资产知识库' },
    { id: 2, name: 'SQL 语法知识库' },
    { id: 3, name: '产品文档知识库' }
  ]
}

function handleEnter(e: KeyboardEvent) {
  if (e.shiftKey) return
  e.preventDefault()
  handleAsk()
}

async function handleAsk() {
  const q = question.value.trim()
  if (!q) {
    ElMessage.warning('请输入问题')
    return
  }
  if (!knowledgeBaseId.value) {
    ElMessage.warning('请选择知识库')
    return
  }
  const now = new Date().toLocaleString()
  messages.value.push({ role: 'user', content: q, time: now })
  question.value = ''
  asking.value = true
  await scrollToBottom()

  try {
    // 调用后端 /api/ai/chat，传 message 参数，返回 R<String>
    const res: any = await chatWithAi({ message: q })
    const raw = res.data
    const isString = typeof raw === 'string'
    const text = isString
      ? raw
      : (raw?.answer || raw?.content || '（无回答）')
    const sources = isString ? [] : (raw?.sources || raw?.references || [])
    // AI 未启用时后端返回友好文本，额外提示用户去配置模型
    if (isString && /未启用|未配置|请先配置/.test(raw)) {
      ElMessage.warning('AI 服务未启用，请在 AI 配置中心配置模型')
    }
    messages.value.push({
      role: 'assistant',
      content: text,
      sources,
      time: new Date().toLocaleString()
    })
    historyList.value.unshift({
      question: q,
      answer: text,
      sources,
      time: now
    })
    if (historyList.value.length > 20) {
      historyList.value = historyList.value.slice(0, 20)
    }
  } catch (e) {
    messages.value.push({
      role: 'assistant',
      content: '抱歉，回答生成失败，请稍后重试',
      time: new Date().toLocaleString()
    })
  } finally {
    asking.value = false
    await scrollToBottom()
  }
}

function handleViewHistory(item: any) {
  messages.value = [
    { role: 'user', content: item.question, time: item.time },
    {
      role: 'assistant',
      content: item.answer,
      sources: item.sources,
      time: item.time
    }
  ]
}

function handleClear() {
  messages.value = []
  ElMessage.success('已清空对话')
}

async function scrollToBottom() {
  await nextTick()
  if (chatBoxRef.value) {
    chatBoxRef.value.scrollTop = chatBoxRef.value.scrollHeight
  }
}

// 简易 HTML 过滤，移除 <script>、on* 事件属性、<iframe>，规避 v-html XSS 风险
function sanitizeHtml(html: string): string {
  return html
    .replace(/<script[^>]*>[\s\S]*?<\/script>/gi, '')
    .replace(/<\/?script[^>]*>/gi, '')
    .replace(/\son\w+\s*=\s*("[^"]*"|'[^']*'|[^\s>]+)/gi, '')
    .replace(/<iframe[^>]*>[\s\S]*?<\/iframe>/gi, '')
}

// 简易 markdown 渲染
function renderMarkdown(md: string) {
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
    .replace(/\n{2,}/g, '</p><p>')
    .replace(/\n/g, '<br/>')
  return sanitizeHtml(html)
}

onMounted(() => {
  fetchKnowledgeBases()
})
</script>

<style scoped>
.qa-layout {
  display: flex;
  gap: 16px;
  align-items: stretch;
  height: calc(100vh - 180px);
  min-height: 500px;
}
.side-panel {
  flex: 0 0 280px;
  width: 280px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.chat-panel {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.panel-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 12px;
}
.history-list {
  flex: 1;
  overflow-y: auto;
}
.empty-tip {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  padding: 12px 0;
  text-align: center;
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
.history-q {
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
.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  margin-bottom: 12px;
  border-bottom: 1px solid var(--el-border-color-lighter);
  font-size: 16px;
  font-weight: 600;
}
.current-kb {
  font-size: 13px;
  color: var(--el-color-primary);
  font-weight: normal;
}
.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 12px 0;
}
.message-item {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  padding: 0 12px;
}
.message-avatar {
  flex: 0 0 36px;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: #f0f2f5;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: var(--el-color-primary);
}
.message-item.user .message-avatar {
  background: var(--el-color-primary);
  color: #fff;
}
.message-content {
  flex: 1;
  min-width: 0;
}
.message-text {
  font-size: 14px;
  line-height: 1.6;
  color: var(--el-text-color-primary);
  word-break: break-word;
}
.message-text :deep(h1),
.message-text :deep(h2),
.message-text :deep(h3) {
  margin: 8px 0;
}
.message-text :deep(code) {
  background: #f5f7fa;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 13px;
}
.message-text :deep(ul) {
  padding-left: 24px;
}
.message-sources {
  margin-top: 12px;
  padding: 10px 12px;
  background: #f5f7fa;
  border-radius: 4px;
  border-left: 3px solid var(--el-color-primary);
}
.sources-title {
  font-size: 12px;
  font-weight: 600;
  color: var(--el-text-color-secondary);
  margin-bottom: 6px;
}
.source-item {
  font-size: 13px;
  margin-bottom: 4px;
}
.source-snippet {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 2px;
  padding-left: 12px;
}
.message-time {
  font-size: 11px;
  color: var(--el-text-color-secondary);
  margin-top: 6px;
}
.typing {
  color: var(--el-text-color-secondary);
  font-style: italic;
  font-size: 14px;
}
.loading-icon {
  animation: rotate 1.5s linear infinite;
}
@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
.chat-input {
  display: flex;
  gap: 12px;
  align-items: flex-end;
  padding-top: 12px;
  border-top: 1px solid var(--el-border-color-lighter);
}
.chat-input .el-button {
  flex: 0 0 auto;
}
</style>
