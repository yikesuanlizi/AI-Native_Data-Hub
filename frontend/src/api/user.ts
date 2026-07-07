import request from './request'
import type { R, PageQuery, PageResult } from './types'

/** 系统用户 */
export interface SysUser {
  id: number
  username: string
  realName?: string
  email?: string
  phone?: string
  status: number
  roleIds?: number[]
  roleNames?: string[]
  tenantId?: number
  createTime?: string
}

/** 用户新增 / 编辑表单 */
export interface UserForm {
  id?: number
  username?: string
  password?: string
  realName?: string
  email?: string
  phone?: string
  roleIds: number[]
  status?: number
}

/** 用户分页查询 */
export function pageUsers(params: PageQuery) {
  return request.get<any, R<PageResult<SysUser>>>('/api/sys/user/page', { params })
}

/** 新增用户 */
export function createUser(data: UserForm) {
  return request.post<any, R<SysUser>>('/api/sys/user', data)
}

/** 更新用户 */
export function updateUser(data: UserForm) {
  return request.put<any, R<SysUser>>('/api/sys/user', data)
}

/** 删除用户 */
export function deleteUser(id: number) {
  return request.delete<any, R<void>>(`/api/sys/user/${id}`)
}

/** 重置密码，返回新密码 */
export function resetPassword(id: number) {
  return request.post<any, R<{ newPassword: string }>>(`/api/sys/user/${id}/reset-password`)
}

/** 启用 / 禁用用户 */
export function updateUserStatus(id: number, status: number) {
  return request.put<any, R<void>>(`/api/sys/user/${id}/status`, { status })
}

/* ==================== 个人中心 ==================== */

/** 获取当前用户信息 */
export function getUserInfo() {
  return request.get<any, R<any>>('/api/auth/user-info')
}

/** 修改个人信息 */
export function updateProfile(data: any) {
  return request.put<any, R<void>>('/api/auth/profile', data)
}

/** 修改密码 */
export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return request.put<any, R<void>>('/api/auth/password', data)
}
