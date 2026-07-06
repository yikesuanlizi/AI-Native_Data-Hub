import request from '@/utils/request'

/* ===================== 调度任务 ===================== */

/** 调度任务分页查询 */
export function pageSchedulerJobs(params: any) {
  return request.get('/api/scheduler/job/page', { params })
}

/** 调度任务详情 */
export function getSchedulerJobDetail(id: number) {
  return request.get(`/api/scheduler/job/${id}`)
}

/** 新增调度任务 */
export function createSchedulerJob(data: any) {
  return request.post('/api/scheduler/job', data)
}

/** 更新调度任务 */
export function updateSchedulerJob(data: any) {
  return request.put('/api/scheduler/job', data)
}

/** 删除调度任务 */
export function deleteSchedulerJob(id: number) {
  return request.delete(`/api/scheduler/job/${id}`)
}

/** 暂停调度任务 */
export function pauseSchedulerJob(id: number) {
  return request.post(`/api/scheduler/job/pause/${id}`)
}

/** 恢复调度任务 */
export function resumeSchedulerJob(id: number) {
  return request.post(`/api/scheduler/job/resume/${id}`)
}

/** 手动触发调度任务 */
export function runSchedulerJobOnce(id: number) {
  return request.post(`/api/scheduler/job/trigger/${id}`)
}

/** 按任务组查询调度任务列表 */
export function listSchedulerJobsByGroup(jobGroup: string) {
  return request.get(`/api/scheduler/job/group/${jobGroup}`)
}

/** 按任务类型查询调度任务列表 */
export function listSchedulerJobsByType(jobType: string) {
  return request.get(`/api/scheduler/job/type/${jobType}`)
}

/** 查询调度任务下次触发时间 */
export function getSchedulerJobNextFireTime(id: number) {
  return request.get(`/api/scheduler/job/next-fire/${id}`)
}

/* ===================== 调度日志 ===================== */

/** 调度日志分页查询 */
export function pageSchedulerLogs(params: any) {
  return request.get('/api/scheduler/log/page', { params })
}

/** 调度日志详情 */
export function getSchedulerLogDetail(id: number) {
  return request.get(`/api/scheduler/log/${id}`)
}

/** 按任务查询调度日志列表 */
export function listSchedulerLogsByJob(jobId: number) {
  return request.get(`/api/scheduler/log/job/${jobId}`)
}

/** 清理指定天数之前的调度日志 */
export function cleanSchedulerLogs(days?: number) {
  return request.delete('/api/scheduler/log/clean', { params: { days } })
}
