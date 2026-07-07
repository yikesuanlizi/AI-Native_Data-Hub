import request from '@/api/request'

export function getMetaTables(params: any) {
  return request({
    url: '/api/metadata/tables',
    method: 'get',
    params
  })
}

export function getMetaTableDetail(id: number) {
  return request({
    url: `/api/metadata/tables/${id}`,
    method: 'get'
  })
}

export function getMetaTableColumns(id: number) {
  return request({
    url: `/api/metadata/tables/${id}/columns`,
    method: 'get'
  })
}

export function getMetaColumns(datasourceId: number, tableName: string) {
  return request({
    url: '/api/metadata/columns',
    method: 'get',
    params: { datasourceId, tableName }
  })
}

export function syncMetadata(datasourceId: number) {
  return request({
    url: `/api/metadata/sync?datasourceId=${datasourceId}`,
    method: 'post'
  })
}

export function updateMetaTable(data: any) {
  return request({
    url: '/api/metadata/tables',
    method: 'put',
    data
  })
}

export function updateMetaColumn(data: any) {
  return request({
    url: '/api/metadata/columns',
    method: 'put',
    data
  })
}
