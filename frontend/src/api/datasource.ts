import request from '@/utils/request'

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
