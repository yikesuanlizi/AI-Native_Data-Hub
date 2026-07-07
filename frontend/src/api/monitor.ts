import request from '@/api/request'

/* ===================== 统计概览 ===================== */

export function getMonitorStats() {
  return request.get('/api/ai/monitor/stats')
}

/* ===================== 调用记录 ===================== */

export function pageAiCalls(params: {
  pageNum?: number
  pageSize?: number
  keyword?: string
  model?: string
  status?: number | string
  startTime?: string
  endTime?: string
}) {
  return request.get('/api/ai/monitor/calls/page', { params })
}

/* ===================== 成本报表 ===================== */

export function getCostStatistics(params: {
  dimension?: string
  startDate?: string
  endDate?: string
}) {
  return request.get('/api/ai/monitor/cost/report', { params })
}

/* ===================== 以下为原有接口，保持兼容 ===================== */

export function listAiTraces(limit?: number) {
  return request.get('/api/ai/monitor/traces', { params: { limit } })
}

export function getAiTrace(traceId: string) {
  return request.get(`/api/ai/monitor/traces/${traceId}`)
}

export function clearAiTraces() {
  return request.delete('/api/ai/monitor/traces')
}

export function getAiDailyCost(tenantId: number, date?: string) {
  return request.get('/api/ai/monitor/cost/daily', { params: { tenantId, date } })
}

export function getAiRangeCost(tenantId: number, days?: number) {
  return request.get('/api/ai/monitor/cost/range', { params: { tenantId, days } })
}
