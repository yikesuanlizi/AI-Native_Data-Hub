import request from '@/utils/request'

/* ===================== AI 调用记录（Trace） ===================== */

/** 列出最近的 traceId */
export function pageAiCalls(limit?: number) {
  return request.get('/api/ai/monitor/traces', { params: { limit } })
}

/** 查询某次 trace 的完整调用链 */
export function getAiTrace(traceId: string) {
  return request.get(`/api/ai/monitor/traces/${traceId}`)
}

/** 清空全部 trace */
export function clearAiTraces() {
  return request.delete('/api/ai/monitor/traces')
}

/* ===================== AI 成本统计 ===================== */

/** 获取某天的成本统计 */
export function getAiDailyCost(tenantId: number, date?: string) {
  return request.get('/api/ai/monitor/cost/daily', { params: { tenantId, date } })
}

/** 获取最近 N 天的成本统计 */
export function getCostStatistics(tenantId: number, days?: number) {
  return request.get('/api/ai/monitor/cost/range', { params: { tenantId, days } })
}
