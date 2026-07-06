import request from './request'

/**
 * 后端数据中台健康检查（代理到 http://localhost:8080）
 */
export function checkBackendHealth() {
  return request.get('/api/health')
}

/**
 * AI 服务健康检查（代理到 http://localhost:8081）
 */
export function checkAiHealth() {
  return request.get('/ai/health')
}
