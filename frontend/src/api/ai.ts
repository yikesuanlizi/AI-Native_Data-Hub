import request from '@/api/request'

export interface SkillResult {
  content: string
  structured?: string
  success: boolean
  fallback?: boolean
  inputTokens?: number
  outputTokens?: number
  model?: string
}

export function executeSkill(skill: string, content: string, context?: string, module = 'default') {
  return request.post<SkillResult>('/ai/skill/execute', {
    skill,
    content,
    context,
    module,
    tenantId: 1,
    userId: 1
  }, {
    baseURL: import.meta.env.VITE_AI_BASE_URL || '/ai'
  })
}

export function explainSql(sql: string) {
  return request.post<SkillResult>('/ai/skill/sql/explain', {
    sql,
    tenantId: 1
  }, {
    baseURL: import.meta.env.VITE_AI_BASE_URL || '/ai'
  })
}
