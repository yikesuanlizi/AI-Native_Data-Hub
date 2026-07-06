import request from './request'
import type { R, PageQuery, PageResult } from './types'

/** 系统租户 */
export interface SysTenant {
  id: number
  tenantCode: string
  tenantName: string
  contact?: string
  phone?: string
  email?: string
  quotaUser?: number
  quotaDatasource?: number
  usedUser?: number
  usedDatasource?: number
  expireTime?: string
  status?: number
  createTime?: string
}

/** 租户新增 / 编辑表单 */
export interface TenantForm {
  id?: number
  tenantCode?: string
  tenantName: string
  contact?: string
  phone?: string
  email?: string
  quotaUser?: number
  quotaDatasource?: number
  expireTime?: string
  status?: number
}

/** 租户分页查询 */
export function pageTenants(params: PageQuery) {
  return request.get<any, R<PageResult<SysTenant>>>('/api/sys/tenant/page', { params })
}

/** 新增租户 */
export function createTenant(data: TenantForm) {
  return request.post<any, R<SysTenant>>('/api/sys/tenant', data)
}

/** 更新租户 */
export function updateTenant(data: TenantForm) {
  return request.put<any, R<SysTenant>>('/api/sys/tenant', data)
}

/** 删除租户 */
export function deleteTenant(id: number) {
  return request.delete<any, R<void>>(`/api/sys/tenant/${id}`)
}
