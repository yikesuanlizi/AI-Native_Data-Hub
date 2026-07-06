/**
 * API 公共类型定义
 *
 * 说明：
 * - 后端统一响应结构 R<T>：{code, message, data, timestamp}
 * - 业务判断使用 res.code === 200
 * - Vite 代理把 /api 转发到 http://localhost:8080（保留 /api 前缀，匹配后端 context-path）
 * - /ai 转发到 http://localhost:8081
 */

/** 统一响应结构 */
export interface R<T = any> {
  code: number
  message: string
  data: T
  timestamp?: number
}

/** 分页查询参数 */
export interface PageQuery {
  current?: number
  size?: number
  keyword?: string
}

/** 分页结果 */
export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}
