import request from '@/utils/request'

/** 日志记录分页查询 */
export function getLogRecordPage(params: any) {
  return request.get('/api/log/record/page', { params })
}

/** 日志记录详情 */
export function getLogRecordDetail(id: number) {
  return request.get(`/api/log/record/${id}`)
}

/** 按日志类型查询日志列表 */
export function listLogRecordByType(logType: string) {
  return request.get(`/api/log/record/type/${logType}`)
}

/** 按用户查询日志列表 */
export function listLogRecordByUser(userId: number) {
  return request.get(`/api/log/record/user/${userId}`)
}

/** 按模块查询日志列表 */
export function listLogRecordByModule(moduleName: string) {
  return request.get(`/api/log/record/module/${moduleName}`)
}

/** 日志统计（默认近 7 天） */
export function getLogStatistics(days?: number) {
  return request.get('/api/log/record/statistics', { params: { days } })
}

/** 清理指定天数之前的日志 */
export function cleanLogRecord(days?: number) {
  return request.delete('/api/log/record/clean', { params: { days } })
}

/** 导出日志为 Excel */
export function exportLogs(params: any) {
  return request.get('/api/log/record/export', {
    params,
    responseType: 'blob'
  })
}

/** 全文检索日志（ES） */
export function searchLogs(params: any) {
  return request.get('/api/log/search', { params })
}

/** 重建 ES 索引 */
export function reindexEs() {
  return request.post('/api/log/search/reindex')
}

/** 查询 ES 状态 */
export function getLogStatus() {
  return request.get('/api/log/search/status')
}
