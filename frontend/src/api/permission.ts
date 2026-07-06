import request from './request'
import type { R } from './types'

/** 权限节点 */
export interface PermissionNode {
  id: number
  parentId: number | null
  name: string
  code: string
  type?: string // menu / button
  children?: PermissionNode[]
}

/** 获取权限树 */
export function getPermissionTree() {
  return request.get<any, R<PermissionNode[]>>('/api/sys/permission/tree')
}
