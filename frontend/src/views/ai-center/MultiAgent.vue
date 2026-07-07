<template>
  <div class="page-container">
    <div class="page-header">
      <h2 class="page-title">多 Agent 编排</h2>
    </div>

    <div class="multi-agent-layout">
      <!-- 左侧：任务提交 -->
      <div class="task-panel card-wrapper">
        <div class="panel-title">任务描述</div>

        <el-form label-position="top">
          <el-form-item label="任务名称">
            <el-input v-model="taskForm.taskName" placeholder="请输入任务名称" />
          </el-form-item>

          <el-form-item label="任务描述">
            <el-input
              v-model="taskForm.description"
              type="textarea"
              :rows="6"
              placeholder="请详细描述您希望多 Agent 协作完成的任务，例如：分析销售数据并生成营销策略报告"
            />
          </el-form-item>

          <el-form-item label="参与 Agent">
            <el-checkbox-group v-model="taskForm.agents">
              <el-checkbox value="planner">PlannerAgent（规划）</el-checkbox>
              <el-checkbox value="copilot">CopilotAgent（编码）</el-checkbox>
              <el-checkbox value="workflow">WorkflowAgent（执行）</el-checkbox>
              <el-checkbox value="knowledge">KnowledgeAgent（知识检索）</el-checkbox>
            </el-checkbox-group>
          </el-form-item>

          <el-form-item label="优先级">
            <el-radio-group v-model="taskForm.priority">
              <el-radio value="low">低</el-radio>
              <el-radio value="normal">中</el-radio>
              <el-radio value="high">高</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              :icon="Promotion"
              :loading="submitting"
              style="width: 100%"
              @click="handleSubmitTask"
            >
              提交任务
            </el-button>
          </el-form-item>

          <el-form-item label="历史任务">
            <div class="history-list">
              <div v-if="historyTasks.length === 0" class="empty-tip">暂无历史任务</div>
              <div
                v-for="task in historyTasks"
                :key="task.taskId"
                class="history-item"
                @click="handleViewHistory(task)"
              >
                <div class="history-name">{{ task.taskName }}</div>
                <div class="history-status">
                  <el-tag :type="getTaskStatusType(task.status)" size="small">
                    {{ getTaskStatusLabel(task.status) }}
                  </el-tag>
                  <span class="history-time">{{ task.createTime }}</span>
                </div>
              </div>
            </div>
          </el-form-item>
        </el-form>
      </div>

      <!-- 右侧：Agent 执行流程 -->
      <div class="flow-panel card-wrapper">
        <div class="panel-title">
          <span>执行流程</span>
          <span v-if="currentTaskId" class="task-id">Task ID: {{ currentTaskId }}</span>
        </div>

        <el-empty
          v-if="!currentTaskId && !submitting"
          description="提交任务后将展示 Agent 执行流程"
        />

        <div v-if="currentTaskId" class="agent-flow">
          <div
            v-for="(agent, idx) in agentFlow"
            :key="agent.key"
            class="agent-step"
            :class="agent.status"
          >
            <div class="step-header">
              <div class="step-index">{{ idx + 1 }}</div>
              <div class="step-info">
                <div class="step-name">{{ agent.name }}</div>
                <div class="step-desc">{{ agent.description }}</div>
              </div>
              <div class="step-status">
                <el-tag :type="getAgentStatusType(agent.status)" size="small">
                  {{ getAgentStatusLabel(agent.status) }}
                </el-tag>
              </div>
            </div>
            <div v-if="agent.output" class="step-output">
              <pre class="output-content">{{ agent.output }}</pre>
            </div>
            <div v-if="agent.duration" class="step-meta">
              耗时：{{ agent.duration }} ms
            </div>
            <div v-if="idx < agentFlow.length - 1" class="step-arrow">↓</div>
          </div>
        </div>

        <div v-if="submitting" class="submitting">
          <el-icon class="loading-icon"><Loading /></el-icon>
          <span>正在初始化 Agent 任务...</span>
        </div>

        <div v-if="taskResult" class="task-result">
          <div class="result-title">最终结果</div>
          <div class="result-content" v-html="renderMarkdown(taskResult)"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Promotion, Loading } from '@element-plus/icons-vue'
import { startMultiAgentTask } from '@/api/agent'

const submitting = ref(false)
const currentTaskId = ref<string | number>('')
const taskResult = ref<string>('')
const historyTasks = ref<any[]>([])

const taskForm = reactive({
  taskName: '',
  description: '',
  agents: ['planner', 'copilot', 'workflow', 'knowledge'],
  priority: 'normal'
})

interface AgentStep {
  key: string
  name: string
  description: string
  status: 'pending' | 'running' | 'success' | 'failed'
  output?: string
  duration?: number
}

const agentFlow = ref<AgentStep[]>([])

function initAgentFlow() {
  const selectedAgents = taskForm.agents
  const allAgents: Record<string, Omit<AgentStep, 'status'>> = {
    planner: {
      key: 'planner',
      name: 'PlannerAgent',
      description: '分析任务并制定执行计划'
    },
    copilot: {
      key: 'copilot',
      name: 'CopilotAgent',
      description: '生成代码 / SQL / 工作流定义'
    },
    workflow: {
      key: 'workflow',
      name: 'WorkflowAgent',
      description: '执行工作流，调用工具完成任务'
    },
    knowledge: {
      key: 'knowledge',
      name: 'KnowledgeAgent',
      description: '从知识库检索补充信息'
    }
  }
  agentFlow.value = selectedAgents.map((key) => ({
    ...allAgents[key],
    status: 'pending'
  }))
}

async function handleSubmitTask() {
  if (!taskForm.taskName.trim()) {
    ElMessage.warning('请输入任务名称')
    return
  }
  if (!taskForm.description.trim()) {
    ElMessage.warning('请输入任务描述')
    return
  }
  if (taskForm.agents.length === 0) {
    ElMessage.warning('请至少选择一个 Agent')
    return
  }

  submitting.value = true
  taskResult.value = ''
  currentTaskId.value = ''
  initAgentFlow()

  try {
    // 将 taskName/description 组合为 query，适配后端 /orchestrate 的 { query } 协议
    const query = [taskForm.taskName, taskForm.description]
      .map((s) => s.trim())
      .filter(Boolean)
      .join('\n')
    const res: any = await startMultiAgentTask({ query })
    const raw = res.data
    const isString = typeof raw === 'string'
    // 后端 /orchestrate 返回 R<String>，data 为编排结果文本
    currentTaskId.value = isString
      ? `task-${Date.now()}`
      : (raw?.taskId || raw?.id || `task-${Date.now()}`)
    // 渲染各 Agent 执行结果
    const steps = isString ? [] : (raw?.steps || raw?.agentResults || [])
    for (let i = 0; i < agentFlow.value.length; i++) {
      const agent = agentFlow.value[i]
      const matched = steps.find((s: any) => s.agentKey === agent.key || s.agent === agent.key)
      if (matched) {
        agent.status = matched.status === 'failed' ? 'failed' : 'success'
        agent.output = matched.output || matched.result || matched.message
        agent.duration = matched.duration
      } else {
        agent.status = 'success'
      }
    }
    taskResult.value = isString
      ? raw
      : (raw?.finalResult || raw?.result || raw?.summary || '')
    historyTasks.value.unshift({
      taskId: currentTaskId.value,
      taskName: taskForm.taskName,
      description: taskForm.description,
      status: isString ? 'success' : (raw?.status || 'success'),
      createTime: new Date().toLocaleString(),
      result: taskResult.value
    })
    if (historyTasks.value.length > 20) {
      historyTasks.value = historyTasks.value.slice(0, 20)
    }
    ElMessage.success('任务执行完成')
  } catch (e) {
    // 标记当前 agent 失败
    agentFlow.value.forEach((a) => {
      if (a.status === 'running' || a.status === 'pending') {
        a.status = 'failed'
      }
    })
    ElMessage.error('任务执行失败，请稍后重试或检查 AI 服务配置')
  } finally {
    submitting.value = false
  }
}

function handleViewHistory(task: any) {
  currentTaskId.value = task.taskId
  taskResult.value = task.result || ''
  initAgentFlow()
  agentFlow.value.forEach((a) => {
    a.status = 'success'
  })
}

function getTaskStatusLabel(status: string) {
  const map: Record<string, string> = {
    pending: '待执行',
    running: '执行中',
    success: '成功',
    failed: '失败'
  }
  return map[status] || status
}

function getTaskStatusType(status: string) {
  const map: Record<string, string> = {
    pending: 'info',
    running: 'warning',
    success: 'success',
    failed: 'danger'
  }
  return map[status] || 'info'
}

function getAgentStatusLabel(status: string) {
  const map: Record<string, string> = {
    pending: '等待',
    running: '执行中',
    success: '完成',
    failed: '失败'
  }
  return map[status] || status
}

function getAgentStatusType(status: string) {
  const map: Record<string, string> = {
    pending: 'info',
    running: 'warning',
    success: 'success',
    failed: 'danger'
  }
  return map[status] || 'info'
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

onMounted(() => {
  // 初始化默认勾选的 Agent 流程预览
  initAgentFlow()
})
</script>

<style scoped>
.multi-agent-layout {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}
.task-panel {
  flex: 0 0 420px;
  width: 420px;
}
.flow-panel {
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
.task-id {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  font-weight: normal;
}
.history-list {
  width: 100%;
  max-height: 240px;
  overflow-y: auto;
}
.empty-tip {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  padding: 8px 0;
  text-align: center;
}
.history-item {
  padding: 10px 12px;
  border-radius: 4px;
  cursor: pointer;
  transition: background 0.2s;
  margin-bottom: 6px;
  border: 1px solid var(--el-border-color-lighter);
}
.history-item:hover {
  background: #f5f7fa;
}
.history-name {
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 4px;
}
.history-status {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.history-time {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}
.agent-flow {
  padding: 12px 0;
}
.agent-step {
  position: relative;
  padding: 16px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 8px;
  margin-bottom: 24px;
  background: #fafafa;
  transition: all 0.3s;
}
.agent-step.running {
  border-color: var(--el-color-warning);
  background: #fdf6ec;
}
.agent-step.success {
  border-color: var(--el-color-success);
  background: #f0f9eb;
}
.agent-step.failed {
  border-color: var(--el-color-danger);
  background: #fef0f0;
}
.step-header {
  display: flex;
  align-items: center;
  gap: 12px;
}
.step-index {
  flex: 0 0 32px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--el-color-primary);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
}
.step-info {
  flex: 1;
  min-width: 0;
}
.step-name {
  font-size: 15px;
  font-weight: 600;
}
.step-desc {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 2px;
}
.step-status {
  flex: 0 0 auto;
}
.step-output {
  margin-top: 12px;
}
.output-content {
  background: #1e1e1e;
  color: #d4d4d4;
  padding: 10px 12px;
  border-radius: 4px;
  font-size: 12px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-all;
  margin: 0;
  max-height: 200px;
  overflow: auto;
}
.step-meta {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 8px;
  text-align: right;
}
.step-arrow {
  text-align: center;
  font-size: 20px;
  color: var(--el-text-color-secondary);
  margin-top: 8px;
}
.submitting {
  display: flex;
  flex-direction: column;
  align-items: center;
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
.task-result {
  margin-top: 16px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  border-left: 4px solid var(--el-color-success);
}
.result-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  color: var(--el-color-success);
}
.result-content {
  font-size: 14px;
  line-height: 1.8;
}
.result-content :deep(h1),
.result-content :deep(h2),
.result-content :deep(h3) {
  margin: 8px 0;
}
.result-content :deep(code) {
  background: #fff;
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 13px;
}
.result-content :deep(ul) {
  padding-left: 24px;
}
</style>
