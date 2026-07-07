import request from '@/api/request'

/* ===================== 质量规则 ===================== */

/** 质量规则分页查询 */
export function pageQualityRules(params: any) {
  return request.get('/api/quality/rule/page', { params })
}

/** 质量规则详情 */
export function getQualityRuleDetail(id: number) {
  return request.get(`/api/quality/rule/${id}`)
}

/** 新增质量规则 */
export function createQualityRule(data: any) {
  return request.post('/api/quality/rule', data)
}

/** 更新质量规则 */
export function updateQualityRule(data: any) {
  return request.put('/api/quality/rule', data)
}

/** 删除质量规则 */
export function deleteQualityRule(id: number) {
  return request.delete(`/api/quality/rule/${id}`)
}

/** 按规则类型查询规则列表 */
export function listQualityRulesByType(ruleType: string) {
  return request.get(`/api/quality/rule/type/${ruleType}`)
}

/** 按表名查询规则列表 */
export function listQualityRulesByTable(tableName: string) {
  return request.get(`/api/quality/rule/table/${tableName}`)
}

/* ===================== 质量检查任务 ===================== */

/** 质量任务分页查询 */
export function pageQualityTasks(params: any) {
  return request.get('/api/quality/task/page', { params })
}

/** 质量任务详情 */
export function getQualityTaskDetail(id: number) {
  return request.get(`/api/quality/task/${id}`)
}

/** 新增质量任务 */
export function createQualityTask(data: any) {
  return request.post('/api/quality/task', data)
}

/** 更新质量任务 */
export function updateQualityTask(data: any) {
  return request.put('/api/quality/task', data)
}

/** 删除质量任务 */
export function deleteQualityTask(id: number) {
  return request.delete(`/api/quality/task/${id}`)
}

/** 执行质量检查任务 */
export function executeQualityRule(id: number) {
  return request.post(`/api/quality/task/execute/${id}`)
}

/** 查询任务下的执行日志 */
export function listQualityTaskLogs(taskId: number) {
  return request.get(`/api/quality/task/${taskId}/logs`)
}

/* ===================== 质量报告 ===================== */

/** 质量报告分页查询 */
export function pageQualityReports(params: any) {
  return request.get('/api/quality/report/page', { params })
}

/** 质量报告详情 */
export function getQualityReportDetail(id: number) {
  return request.get(`/api/quality/report/${id}`)
}

/** 按任务查询质量报告列表 */
export function listQualityReportsByTask(taskId: number) {
  return request.get(`/api/quality/report/task/${taskId}`)
}

/** 生成质量报告 */
export function generateQualityReport(taskId: number) {
  return request.post(`/api/quality/report/generate/${taskId}`)
}

/** 按日期范围查询质量报告 */
export function listQualityReportsByDateRange(params: { startDate?: string; endDate?: string }) {
  return request.get('/api/quality/report/date', { params })
}

/* ===================== 质量任务执行日志 ===================== */

/** 执行日志分页查询 */
export function pageQualityTaskLogs(params: any) {
  return request.get('/api/quality/task-log/page', { params })
}

/** 按任务查询执行日志（task-log 控制器） */
export function listQualityTaskLogsByTask(taskId: number) {
  return request.get(`/api/quality/task-log/task/${taskId}`)
}

/** 按规则查询执行日志 */
export function listQualityTaskLogsByRule(ruleId: number) {
  return request.get(`/api/quality/task-log/rule/${ruleId}`)
}

/** 质量汇总统计 */
export function getQualitySummary(days?: number) {
  return request.get('/api/quality/report/summary', { params: { days } })
}
