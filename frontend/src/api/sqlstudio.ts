import request from '@/api/request'

// ========== 类型定义 ==========

/** SQL 执行结果（对应后端 SqlExecuteResult） */
export interface SqlExecuteResult {
  success: boolean
  sqlType: string | null
  message: string | null
  affectedRows: number | null
  executeTime: number | null
  columns: string[]
  rows: Record<string, any>[]
  errorMessage: string | null
}

/** SQL 执行历史（对应后端 SqlHistory） */
export interface SqlHistory {
  id?: number
  tenantId?: string
  datasourceId: number
  sqlContent: string
  sqlType?: string
  executeStatus: number
  executeTime?: number
  affectedRows?: number
  resultSummary?: string
  errorMessage?: string
  userId?: number
  databaseName?: string
  schemaName?: string
  createTime?: string
  updateTime?: string
}

/** AI 技能输出（对应后端 SkillOutput） */
export interface SkillOutput {
  content: string
  structured: string | null
  success: boolean | null
  fallback: boolean | null
  inputTokens: number
  outputTokens: number
  model: string | null
  strategyLevel: string | null
  latencyMs: number | null
}

// ========== SQL Studio 接口 ==========

/**
 * 执行 SQL
 * 后端返回 R<SqlExecuteResult>，拦截器返回 {code, message, data}，这里取 data
 */
export async function executeSql(
  datasourceId: number,
  sql: string,
  limit = 1000
): Promise<SqlExecuteResult> {
  const res: any = await request({
    url: `/api/sql-studio/execute?datasourceId=${datasourceId}&limit=${limit}`,
    method: 'post',
    data: sql,
    headers: { 'Content-Type': 'text/plain' }
  })
  return res.data
}

/**
 * 获取执行历史分页
 * 后端返回 R<PageResult<SqlHistory>>，这里取 data ({records, total, pageNum, pageSize})
 */
export async function getSqlHistory(
  pageNum: number,
  pageSize: number,
  datasourceId?: number
): Promise<{ records: SqlHistory[]; total: number; pageNum: number; pageSize: number }> {
  const params: any = { pageNum, pageSize }
  if (datasourceId) params.datasourceId = datasourceId
  const res: any = await request({
    url: '/api/sql-studio/history',
    method: 'get',
    params
  })
  return res.data
}

/** 获取历史详情 */
export async function getSqlHistoryDetail(id: number): Promise<SqlHistory> {
  const res: any = await request({
    url: `/api/sql-studio/history/${id}`,
    method: 'get'
  })
  return res.data
}

/** 删除历史 */
export async function deleteSqlHistory(id: number): Promise<void> {
  await request({
    url: `/api/sql-studio/history/${id}`,
    method: 'delete'
  })
}

/** 获取表列表 */
export async function getTables(
  datasourceId: number,
  schemaName?: string
): Promise<any[]> {
  const params: any = { datasourceId }
  if (schemaName) params.schemaName = schemaName
  const res: any = await request({
    url: '/api/sql-studio/tables',
    method: 'get',
    params
  })
  return res.data
}

/** 获取列信息 */
export async function getColumns(
  datasourceId: number,
  tableName: string,
  schemaName?: string
): Promise<any[]> {
  const params: any = { datasourceId, tableName }
  if (schemaName) params.schemaName = schemaName
  const res: any = await request({
    url: '/api/sql-studio/columns',
    method: 'get',
    params
  })
  return res.data
}

// ========== AI 技能接口 ==========

/**
 * 调用 AI 技能
 * @param skillName sql-explain | sql-optimize | sql-generate | sql-review
 * @param prompt    提示文本（通常是 SQL 语句）
 * @param context   附加上下文
 */
export async function callAiSkill(
  skillName: string,
  prompt: string,
  context?: any
): Promise<SkillOutput> {
  const body: any = { prompt }
  if (context !== undefined) body.context = context
  const res: any = await request({
    url: `/api/ai/skill/${skillName}`,
    method: 'post',
    data: body
  })
  return res.data
}
