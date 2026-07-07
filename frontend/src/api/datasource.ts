import request from '@/api/request'

// ========== 基础 CRUD ==========
export function getDatasourcePage(params: any) {
  return request.get('/api/datasource/page', { params })
}

export function getDatasourceList() {
  return request.get('/api/datasource/list')
}

export function getDatasourceDetail(id: number) {
  return request.get(`/api/datasource/${id}`)
}

export function createDatasource(data: any) {
  return request.post('/api/datasource', data)
}

export function updateDatasource(data: any) {
  return request.put('/api/datasource', data)
}

export function deleteDatasource(id: number) {
  return request.delete(`/api/datasource/${id}`)
}

export function testDatasource(data: any) {
  return request.post('/api/datasource/test', data)
}

// ========== 数据源分类 ==========
// 获取数据源分类
export function getCategories() {
  return request({ url: '/api/datasource/categories', method: 'get' })
}

// ========== Schema 与表 ==========
// 扫描 Schema
export function scanSchema(id: number) {
  return request({ url: `/api/datasource/${id}/scan`, method: 'post' })
}

// 获取 Schema 列表
export function getSchemas(id: number) {
  return request({ url: `/api/datasource/${id}/schemas`, method: 'get' })
}

// 获取表列表
export function getTables(id: number, schema?: string) {
  return request({ url: `/api/datasource/${id}/tables`, method: 'get', params: { schema } })
}

// 预览数据
export function previewData(id: number, schema: string, table: string, limit = 10) {
  return request({ url: `/api/datasource/${id}/preview`, method: 'get', params: { schema, table, limit } })
}

// ========== 健康检查 ==========
export function healthCheck(id: number) {
  return request({ url: `/api/datasource/${id}/health`, method: 'get' })
}
