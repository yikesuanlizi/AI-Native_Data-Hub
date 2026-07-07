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

/**
 * 通用 AI 技能调用
 * @param skillName 技能名称，例如 field-describe | lineage-parse
 * @param prompt    提示文本（通常是字段名 / 表名 / SQL 等）
 */
export function callAiSkill(skillName: string, prompt: string) {
  return request({
    url: `/api/ai/skill/${skillName}`,
    method: 'post',
    data: { prompt }
  })
}
