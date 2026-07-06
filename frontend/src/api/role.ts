import request from './request'
import type { R, PageQuery, PageResult } from './types'

/** 系统角色 */
export interface SysRole {
  id: number
  roleCode: string
  roleName: string
  description?: string
  status?: number
  createTime?: string
}

/** 角色新增 / 编辑表单 */
export interface RoleForm {
  id?: number
  roleCode?: string
  roleName: string
  description?: string
  status?: number
}

/** 角色分页查询 */
export function pageRoles(params: PageQuery) {
  return request.get<any, R<PageResult<SysRole>>>('/api/sys/role/page', { params })
}

/** 新增角色 */
export function createRole(data: RoleForm) {
  return request.post<any, R<SysRole>>('/api/sys/role', data)
}

/** 更新角色 */
export function updateRole(data: RoleForm) {
  return request.put<any, R<SysRole>>('/api/sys/role', data)
}

/** 删除角色 */
export function deleteRole(id: number) {
  return request.delete<any, R<void>>(`/api/sys/role/${id}`)
}

/** 获取角色已分配的权限 ID 列表 */
export function getRolePermissions(id: number) {
  return request.get<any, R<number[]>>(`/api/sys/role/${id}/permissions`)
}

/** 更新角色权限 */
export function updateRolePermissions(id: number, permissionIds: number[]) {
  return request.put<any, R<void>>(`/api/sys/role/${id}/permissions`, { permissionIds })
}
