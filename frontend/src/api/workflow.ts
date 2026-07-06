import request from '@/utils/request'

/* ===================== 工作流定义 ===================== */

/** 工作流定义分页查询 */
export function pageWorkflows(params: any) {
  return request.get('/api/workflow/definition/page', { params })
}

/** 工作流定义详情 */
export function getWorkflowDetail(id: number) {
  return request.get(`/api/workflow/definition/${id}`)
}

/** 新增工作流定义 */
export function createWorkflow(data: any) {
  return request.post('/api/workflow/definition', data)
}

/** 更新工作流定义 */
export function updateWorkflow(data: any) {
  return request.put('/api/workflow/definition', data)
}

/** 删除工作流定义 */
export function deleteWorkflow(id: number) {
  return request.delete(`/api/workflow/definition/${id}`)
}

/** 发布工作流定义 */
export function publishWorkflow(id: number) {
  return request.post(`/api/workflow/definition/publish/${id}`)
}

/** 复制工作流定义 */
export function copyWfDefinition(id: number) {
  return request.post(`/api/workflow/definition/copy/${id}`)
}

/** 执行工作流 */
export function runWorkflow(id: number) {
  return request.post(`/api/workflow/definition/${id}/run`)
}

/* ===================== 工作流实例 ===================== */

/** 工作流实例分页查询 */
export function pageWorkflowInstances(params: any) {
  return request.get('/api/workflow/instance/page', { params })
}

/** 工作流实例详情 */
export function getWfInstanceDetail(id: number) {
  return request.get(`/api/workflow/instance/${id}`)
}

/** 取消工作流实例 */
export function stopWorkflowInstance(id: number) {
  return request.post(`/api/workflow/instance/cancel/${id}`)
}

/** 重试工作流实例 */
export function retryWfInstance(id: number) {
  return request.post(`/api/workflow/instance/retry/${id}`)
}

/** 查询工作流实例的节点日志 */
export function getWorkflowNodeLogs(instanceId: number) {
  return request.get(`/api/workflow/instance/${instanceId}/nodes`)
}

/* ===================== 节点执行日志 ===================== */

/** 按实例查询节点执行日志 */
export function listWfNodeLogsByInstance(instanceId: number) {
  return request.get(`/api/workflow/node-log/instance/${instanceId}`)
}
