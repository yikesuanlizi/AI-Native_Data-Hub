import request from '@/utils/request'

/* ===================== BI 仪表盘 ===================== */

/** 仪表盘分页查询 */
export function pageDashboards(params: any) {
  return request.get('/api/bi/dashboard/page', { params })
}

/** 仪表盘详情 */
export function getBiDashboardDetail(id: number) {
  return request.get(`/api/bi/dashboard/${id}`)
}

/** 新增仪表盘 */
export function createBiDashboard(data: any) {
  return request.post('/api/bi/dashboard', data)
}

/** 更新仪表盘 */
export function updateBiDashboard(data: any) {
  return request.put('/api/bi/dashboard', data)
}

/** 删除仪表盘 */
export function deleteBiDashboard(id: number) {
  return request.delete(`/api/bi/dashboard/${id}`)
}

/** 发布仪表盘 */
export function publishBiDashboard(id: number) {
  return request.post(`/api/bi/dashboard/publish/${id}`)
}

/** 查询仪表盘下的图表列表 */
export function listBiDashboardCharts(id: number) {
  return request.get(`/api/bi/dashboard/${id}/charts`)
}

/** 保存仪表盘布局（先删后插） */
export function saveBiDashboardLayout(id: number, data: any) {
  return request.put(`/api/bi/dashboard/${id}/layout`, data)
}

/* ===================== BI 图表 ===================== */

/** 图表分页查询 */
export function pageCharts(params: any) {
  return request.get('/api/bi/chart/page', { params })
}

/** 图表详情 */
export function getBiChartDetail(id: number) {
  return request.get(`/api/bi/chart/${id}`)
}

/** 新增图表 */
export function createBiChart(data: any) {
  return request.post('/api/bi/chart', data)
}

/** 更新图表 */
export function updateBiChart(data: any) {
  return request.put('/api/bi/chart', data)
}

/** 删除图表 */
export function deleteBiChart(id: number) {
  return request.delete(`/api/bi/chart/${id}`)
}

/** 按数据集查询图表列表 */
export function listBiChartsByDataset(datasetId: number) {
  return request.get(`/api/bi/chart/dataset/${datasetId}`)
}

/** 按仪表盘查询图表列表 */
export function listBiChartsByDashboard(dashboardId: number) {
  return request.get(`/api/bi/chart/dashboard/${dashboardId}`)
}

/* ===================== BI 数据集 ===================== */

/** 数据集分页查询 */
export function pageDatasets(params: any) {
  return request.get('/api/bi/dataset/page', { params })
}

/** 数据集详情 */
export function getBiDatasetDetail(id: number) {
  return request.get(`/api/bi/dataset/${id}`)
}

/** 新增数据集 */
export function createBiDataset(data: any) {
  return request.post('/api/bi/dataset', data)
}

/** 更新数据集 */
export function updateBiDataset(data: any) {
  return request.put('/api/bi/dataset', data)
}

/** 删除数据集 */
export function deleteBiDataset(id: number) {
  return request.delete(`/api/bi/dataset/${id}`)
}

/** 预览数据集数据 */
export function previewBiDataset(id: number) {
  return request.get(`/api/bi/dataset/preview/${id}`)
}

/** 获取数据集字段 schema */
export function getBiDatasetSchema(id: number) {
  return request.get(`/api/bi/dataset/schema/${id}`)
}

/* ===================== 智能洞察 ===================== */

/** 对指定数据集生成智能洞察 */
export function generateInsight(datasetId: number) {
  return request.get(`/api/bi/insight/${datasetId}`)
}

/* ===================== 仪表盘-图表关联 ===================== */

/** 查询某仪表盘的全部图表关联 */
export function listBiDashboardChartRelations(dashboardId: number) {
  return request.get(`/api/bi/dashboard-chart/dashboard/${dashboardId}`)
}

/** 绑定图表到仪表盘 */
export function bindBiDashboardChart(data: any) {
  return request.post('/api/bi/dashboard-chart/bind', data)
}

/** 解绑单条关联 */
export function unbindBiDashboardChart(id: number) {
  return request.delete(`/api/bi/dashboard-chart/unbind/${id}`)
}
