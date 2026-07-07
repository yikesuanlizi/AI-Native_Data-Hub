<template>
  <div class="floating-chat-wrapper">
    <div
      v-if="!chatStore.isOpen"
      class="chat-ball"
      :class="{ disabled: !appStore.aiModeEnabled }"
      @click="handleBallClick"
    >
      <el-icon class="ball-icon"><ChatDotRound /></el-icon>
    </div>

    <transition name="slide-up">
      <div v-show="chatStore.isOpen" class="chat-panel">
        <div class="panel-header">
          <div class="header-left">
            <span class="panel-title">AI 问答</span>
            <el-select
              v-model="currentKbId"
              size="small"
              class="kb-select"
              @change="handleKbChange"
            >
              <el-option
                v-for="kb in chatStore.knowledgeBaseList"
                :key="kb.id"
                :label="kb.name"
                :value="kb.id"
              />
            </el-select>
          </div>
          <div class="header-right">
            <el-icon class="minimize-btn" @click="chatStore.closePanel()">
              <Minus />
            </el-icon>
          </div>
        </div>

        <div ref="chatBoxRef" class="chat-body">
          <el-empty
            v-if="chatStore.messages.length === 0"
            description="请输入您的问题，AI 将基于知识库给出回答"
            :image-size="80"
          />
          <div
            v-for="(msg, idx) in chatStore.messages"
            :key="idx"
            class="message-item"
            :class="msg.role"
          >
            <div class="message-avatar">
              <el-icon v-if="msg.role === 'user'"><User /></el-icon>
              <el-icon v-else><ChatDotRound /></el-icon>
            </div>
            <div class="message-content">
              <div class="message-bubble" v-html="renderMarkdown(msg.content)"></div>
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
              <div class="message-bubble typing">正在思考...</div>
            </div>
          </div>
        </div>

        <div class="chat-input-area">
          <el-input
            v-model="question"
            type="textarea"
            :rows="2"
            placeholder="输入问题，Enter 发送，Shift+Enter 换行"
            resize="none"
            @keydown.enter="handleEnter"
          />
          <el-button
            type="primary"
            :icon="Promotion"
            :loading="asking"
            class="send-btn"
            @click="handleAsk"
          >
            发送
          </el-button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Minus, User, Loading, Promotion } from '@element-plus/icons-vue'
import { useChatStore } from '@/stores/chat'
import { useAppStore } from '@/stores/app'
import { chatWithAi } from '@/api/agent'

const chatStore = useChatStore()
const appStore = useAppStore()

const question = ref('')
const asking = ref(false)
const chatBoxRef = ref<HTMLElement>()
const currentKbId = ref(chatStore.currentKbId)

watch(() => chatStore.currentKbId, (val) => {
  currentKbId.value = val
})

function handleBallClick() {
  if (!appStore.aiModeEnabled) {
    ElMessage.warning('请先开启 AI 模式')
    return
  }
  chatStore.openPanel()
}

function handleKbChange(val: number | string) {
  chatStore.setCurrentKb(val)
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
  const now = new Date().toLocaleString()
  chatStore.addMessage({ role: 'user', content: q, time: now })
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
    chatStore.addMessage({
      role: 'assistant',
      content: text,
      sources,
      time: new Date().toLocaleString()
    })
  } catch (e) {
    chatStore.addMessage({
      role: 'assistant',
      content: '抱歉，回答生成失败，请稍后重试',
      time: new Date().toLocaleString()
    })
  } finally {
    asking.value = false
    await scrollToBottom()
  }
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
</script>

<style scoped>
.floating-chat-wrapper {
  position: fixed;
  right: 24px;
  bottom: 24px;
  z-index: 2000;
}

.chat-ball {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #0891b2 0%, #0369a1 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(8, 145, 178, 0.4);
  transition: all 0.3s ease;
}

.chat-ball:hover {
  transform: scale(1.08);
  box-shadow: 0 6px 20px rgba(8, 145, 178, 0.5);
}

.chat-ball.disabled {
  background: linear-gradient(135deg, #94a3b8 0%, #64748b 100%);
  cursor: not-allowed;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.3);
}

.chat-ball.disabled:hover {
  transform: none;
}

.ball-icon {
  font-size: 28px;
  color: #fff;
}

.chat-panel {
  width: 380px;
  height: 560px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(20px);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: linear-gradient(135deg, #0891b2 0%, #0369a1 100%);
  color: #fff;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.panel-title {
  font-size: 15px;
  font-weight: 600;
}

.kb-select {
  width: 160px;
}

.kb-select :deep(.el-select__wrapper) {
  background: rgba(255, 255, 255, 0.15);
  box-shadow: none;
}

.kb-select :deep(.el-select__placeholder),
.kb-select :deep(.el-select__selected-item) {
  color: #fff;
}

.kb-select :deep(.el-input__suffix .el-icon) {
  color: #fff;
}

.header-right {
  display: flex;
  align-items: center;
}

.minimize-btn {
  font-size: 18px;
  cursor: pointer;
  opacity: 0.9;
  transition: opacity 0.2s;
}

.minimize-btn:hover {
  opacity: 1;
}

.chat-body {
  flex: 1;
  overflow-y: auto;
  padding: 12px 0;
  background: #f8fafc;
}

.message-item {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
  padding: 0 12px;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex: 0 0 32px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: #0891b2;
}

.message-item.user .message-avatar {
  background: #0891b2;
  color: #fff;
}

.message-content {
  max-width: calc(100% - 42px);
  min-width: 0;
}

.message-bubble {
  font-size: 13px;
  line-height: 1.6;
  padding: 8px 12px;
  border-radius: 10px;
  word-break: break-word;
}

.message-item.user .message-bubble {
  background: #0891b2;
  color: #fff;
  border-top-right-radius: 2px;
}

.message-item.assistant .message-bubble {
  background: #fff;
  color: #1e293b;
  border: 1px solid #e2e8f0;
  border-top-left-radius: 2px;
}

.message-bubble :deep(h1),
.message-bubble :deep(h2),
.message-bubble :deep(h3) {
  margin: 6px 0;
  font-size: 14px;
}

.message-bubble :deep(code) {
  background: rgba(0, 0, 0, 0.06);
  padding: 1px 5px;
  border-radius: 3px;
  font-size: 12px;
  font-family: 'Courier New', monospace;
}

.message-item.user .message-bubble :deep(code) {
  background: rgba(255, 255, 255, 0.2);
}

.message-bubble :deep(ul) {
  padding-left: 20px;
  margin: 4px 0;
}

.message-bubble :deep(strong) {
  font-weight: 600;
}

.message-sources {
  margin-top: 8px;
  padding: 8px 10px;
  background: #f1f5f9;
  border-radius: 6px;
  border-left: 2px solid #0891b2;
  font-size: 12px;
}

.sources-title {
  font-size: 11px;
  font-weight: 600;
  color: #64748b;
  margin-bottom: 4px;
}

.source-item {
  margin-bottom: 3px;
}

.source-snippet {
  font-size: 11px;
  color: #94a3b8;
  margin-top: 2px;
  padding-left: 10px;
}

.message-time {
  font-size: 10px;
  color: #94a3b8;
  margin-top: 4px;
}

.message-item.user .message-time {
  text-align: right;
}

.typing {
  color: #64748b;
  font-style: italic;
}

.loading-icon {
  animation: rotate 1.5s linear infinite;
}

@keyframes rotate {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.chat-input-area {
  display: flex;
  gap: 10px;
  align-items: flex-end;
  padding: 12px;
  border-top: 1px solid #e2e8f0;
  background: #fff;
}

.send-btn {
  flex: 0 0 auto;
  height: 40px;
}
</style>
