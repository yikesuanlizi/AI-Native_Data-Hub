import request from '@/utils/request'

/* ===================== ETL 流水线 ===================== */

/** 流水线分页查询 */
export function pageEtlPipelines(params: any) {
  return request.get('/api/etl/pipeline/page', { params })
}

/** 流水线详情 */
export function getEtlPipelineDetail(id: number) {
  return request.get(`/api/etl/pipeline/${id}`)
}

/** 新增流水线 */
export function createEtlPipeline(data: any) {
  return request.post('/api/etl/pipeline', data)
}

/** 更新流水线 */
export function updateEtlPipeline(data: any) {
  return request.put('/api/etl/pipeline', data)
}

/** 删除流水线 */
export function deleteEtlPipeline(id: number) {
  return request.delete(`/api/etl/pipeline/${id}`)
}

/** 启动流水线 */
export function executeEtlPipeline(id: number) {
  return request.post(`/api/etl/pipeline/start/${id}`)
}

/** 停止流水线 */
export function stopEtlPipeline(id: number) {
  return request.post(`/api/etl/pipeline/stop/${id}`)
}

/* ===================== ETL 节点 ===================== */

/** 按流水线查询节点列表 */
export function listEtlNodesByPipeline(pipelineId: number) {
  return request.get(`/api/etl/node/pipeline/${pipelineId}`)
}

/** 节点详情 */
export function getEtlNodeDetail(id: number) {
  return request.get(`/api/etl/node/${id}`)
}

/** 新增节点 */
export function createEtlNode(data: any) {
  return request.post('/api/etl/node', data)
}

/** 更新节点 */
export function updateEtlNode(data: any) {
  return request.put('/api/etl/node', data)
}

/** 删除节点 */
export function deleteEtlNode(id: number) {
  return request.delete(`/api/etl/node/${id}`)
}

/** 批量保存某流水线的节点 */
export function saveEtlNodes(pipelineId: number, data: any) {
  return request.post(`/api/etl/node/pipeline/${pipelineId}/save`, data)
}

/* ===================== ETL 任务实例 ===================== */

/** 任务实例分页查询 */
export function getEtlTaskPage(params: any) {
  return request.get('/api/etl/task/page', { params })
}

/** 任务实例详情 */
export function getEtlTaskDetail(id: number) {
  return request.get(`/api/etl/task/${id}`)
}

/** 取消任务实例 */
export function cancelEtlTask(id: number) {
  return request.post(`/api/etl/task/cancel/${id}`)
}

/** 重试任务实例 */
export function retryEtlTask(id: number) {
  return request.post(`/api/etl/task/retry/${id}`)
}
