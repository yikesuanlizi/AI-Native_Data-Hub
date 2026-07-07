import request from '@/api/request'

export function executeSql(datasourceId: number, sql: string, limit = 1000) {
  return request({
    url: `/api/sql-studio/execute?datasourceId=${datasourceId}&limit=${limit}`,
    method: 'post',
    data: sql,
    headers: {
      'Content-Type': 'text/plain'
    }
  })
}

export function getSqlHistory(params: any) {
  return request({
    url: '/api/sql-studio/history',
    method: 'get',
    params
  })
}

export function getSqlHistoryDetail(id: number) {
  return request({
    url: `/api/sql-studio/history/${id}`,
    method: 'get'
  })
}

export function deleteSqlHistory(id: number) {
  return request({
    url: `/api/sql-studio/history/${id}`,
    method: 'delete'
  })
}

export function getTables(datasourceId: number, schemaName?: string) {
  const params: any = { datasourceId }
  if (schemaName) params.schemaName = schemaName
  return request({
    url: '/api/sql-studio/tables',
    method: 'get',
    params
  })
}

export function getColumns(datasourceId: number, tableName: string, schemaName?: string) {
  const params: any = { datasourceId, tableName }
  if (schemaName) params.schemaName = schemaName
  return request({
    url: '/api/sql-studio/columns',
    method: 'get',
    params
  })
}
