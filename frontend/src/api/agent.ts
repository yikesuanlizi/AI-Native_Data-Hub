import request from '@/api/request'

/* ===================== 通用 AI 对话 ===================== */

/**
 * 通用 AI 对话
 * 对应后端 AiController#chat (/api/ai/chat)，请求体：{ "message": "..." }
 * 后端在 AI 未启用时返回 R.ok("AI 服务未启用，请先配置模型")
 */
export function chatWithAi(data: { message: string }) {
  return request.post('/api/ai/chat', data)
}

/* ===================== Multi-Agent 编排 ===================== */

/** 编排执行用户请求 */
export function startMultiAgentTask(data: { query: string; tenantId?: number }) {
  return request.post('/api/ai/multi-agent/orchestrate', data)
}

/** 任务分解 */
export function decomposeMultiAgentTask(data: { description: string; tenantId?: number }) {
  return request.post('/api/ai/multi-agent/decompose', data)
}

/** 列出当前注册的 Agent */
export function listMultiAgents() {
  return request.get('/api/ai/multi-agent/agents')
}

/* ===================== 知识库问答 Agent ===================== */

/** 知识库问答 */
export function askKnowledge(data: { question: string; tenantId?: number }) {
  return request.post('/api/ai/knowledge/ask', data)
}

/** 仅检索知识（不调用 LLM） */
export function retrieveKnowledge(params: { query: string; tenantId?: number; topK?: number }) {
  return request.get('/api/ai/knowledge/retrieve', { params })
}

/** KnowledgeAgent 状态 */
export function getKnowledgeAgentStatus() {
  return request.get('/api/ai/knowledge/status')
}

/* ===================== MCP Server ===================== */

/** 列出本地工具 */
export function listMcpTools() {
  return request.get('/api/mcp/v1/tools/list')
}

/** 调用本地工具 */
export function callMcpTool(data: { toolName: string; arguments?: Record<string, any> }) {
  return request.post('/api/mcp/v1/tools/call', data)
}

/** 列出已注册的外部 Server */
export function listMcpServers() {
  return request.get('/api/mcp/v1/servers')
}

/** 注册外部 Server */
export function registerMcpServer(data: { serverId: string; serverUrl: string }) {
  return request.post('/api/mcp/v1/servers', data)
}

/** 注销外部 Server */
export function unregisterMcpServer(serverId: string) {
  return request.delete(`/api/mcp/v1/servers/${serverId}`)
}

/** 列出外部 Server 提供的所有工具 */
export function listMcpRemoteTools() {
  return request.get('/api/mcp/v1/remote/tools')
}

/** 调用外部工具 */
export function callMcpRemoteTool(data: { serverId?: string; toolName: string; arguments?: Record<string, any> }) {
  return request.post('/api/mcp/v1/remote/call', data)
}

/** MCP 状态总览 */
export function getMcpStatus() {
  return request.get('/api/mcp/v1/status')
}
