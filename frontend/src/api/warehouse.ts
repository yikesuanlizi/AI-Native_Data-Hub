import request from '@/utils/request'

/* ===================== 数仓模型 ===================== */

/** 数仓模型分页查询 */
export function pageWarehouses(params: any) {
  return request.get('/api/warehouse/model/page', { params })
}

/** 数仓模型详情 */
export function getWarehouseDetail(id: number) {
  return request.get(`/api/warehouse/model/${id}`)
}

/** 新增数仓模型 */
export function createWarehouse(data: any) {
  return request.post('/api/warehouse/model', data)
}

/** 更新数仓模型 */
export function updateWarehouse(data: any) {
  return request.put('/api/warehouse/model', data)
}

/** 删除数仓模型 */
export function deleteWarehouse(id: number) {
  return request.delete(`/api/warehouse/model/${id}`)
}

/** 执行模型 DDL */
export function generateDdl(id: number) {
  return request.post(`/api/warehouse/model/execute/${id}`)
}

/** 按分层查询模型列表 */
export function listWhModelsByLayer(layerType: string) {
  return request.get(`/api/warehouse/model/layer/${layerType}`)
}

/* ===================== 数仓表 ===================== */

/** 按模型查询表列表 */
export function listWhTablesByModel(modelId: number) {
  return request.get(`/api/warehouse/table/model/${modelId}`)
}

/** 数仓表详情 */
export function getWhTableDetail(id: number) {
  return request.get(`/api/warehouse/table/${id}`)
}

/** 新增数仓表 */
export function createWhTable(data: any) {
  return request.post('/api/warehouse/table', data)
}

/** 更新数仓表 */
export function updateWhTable(data: any) {
  return request.put('/api/warehouse/table', data)
}

/** 删除数仓表 */
export function deleteWhTable(id: number) {
  return request.delete(`/api/warehouse/table/${id}`)
}

/** 刷新数仓表元数据 */
export function refreshWhTable(id: number) {
  return request.post(`/api/warehouse/table/refresh/${id}`)
}

/* ===================== 数仓分层 ===================== */

/** 分层列表 */
export function getWhLayerList() {
  return request.get('/api/warehouse/layer/list')
}

/** 分层详情 */
export function getWhLayerDetail(id: number) {
  return request.get(`/api/warehouse/layer/${id}`)
}

/** 新增分层 */
export function createWhLayer(data: any) {
  return request.post('/api/warehouse/layer', data)
}

/** 更新分层 */
export function updateWhLayer(data: any) {
  return request.put('/api/warehouse/layer', data)
}

/** 删除分层 */
export function deleteWhLayer(id: number) {
  return request.delete(`/api/warehouse/layer/${id}`)
}

/* ===================== DDL 执行历史 ===================== */

/** 按模型查询 DDL 执行历史 */
export function listWhDdlHistoriesByModel(modelId: number) {
  return request.get(`/api/warehouse/ddl-history/model/${modelId}`)
}

/** DDL 执行历史分页查询 */
export function pageWarehouseDdlHistory(params: any) {
  return request.get('/api/warehouse/ddl-history/page', { params })
}
