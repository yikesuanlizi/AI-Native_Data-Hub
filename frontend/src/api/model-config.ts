import request from './request'
import type { R, PageQuery, PageResult } from './types'

/** 模型供应商 */
export type ModelProvider =
  | 'openai'
  | 'deepseek'
  | 'qwen'
  | 'ollama'
  | 'anthropic'
  | 'gemini'

/** 模型类型 */
export type ModelType = 'chat' | 'embedding'

/** 供应商信息（GET /providers 返回） */
export interface ModelProviderInfo {
  code: string
  name: string
  defaultBaseUrl?: string
  defaultModel?: string
}

/** 模型配置 */
export interface ModelConfig {
  id: number
  provider: string
  apiKey?: string
  baseUrl: string
  modelName: string
  modelType: ModelType
  temperature?: number
  maxTokens?: number
  isDefault: number
  status: number
  lastTestTime?: string
  lastTestSuccess?: boolean
}

/** 模型新增 / 编辑表单 */
export interface ModelConfigForm {
  id?: number
  provider: string
  apiKey?: string
  baseUrl: string
  modelName: string
  modelType: ModelType
  temperature?: number
  maxTokens?: number
  isDefault?: number
}

/** 模型测试结果 */
export interface ModelTestResult {
  success: boolean
  message: string
  model: string
  latencyMs: number
}

/** 获取供应商列表 */
export function listModelProviders() {
  return request.get<any, R<ModelProviderInfo[]>>('/api/system/model-config/providers')
}

/** 模型配置分页查询 */
export function pageModelConfigs(params: PageQuery) {
  return request.get<any, R<PageResult<ModelConfig>>>('/api/system/model-config/page', { params })
}

/** 获取模型详情 */
export function getModelConfig(id: number) {
  return request.get<any, R<ModelConfig>>(`/api/system/model-config/${id}`)
}

/** 新增模型 */
export function createModelConfig(data: ModelConfigForm) {
  return request.post<any, R<ModelConfig>>('/api/system/model-config', data)
}

/** 更新模型 */
export function updateModelConfig(data: ModelConfigForm) {
  return request.put<any, R<ModelConfig>>('/api/system/model-config', data)
}

/** 删除模型 */
export function deleteModelConfig(id: number) {
  return request.delete<any, R<void>>(`/api/system/model-config/${id}`)
}

/** 测试模型连通性 */
export function testModelConfig(id: number) {
  return request.post<any, R<ModelTestResult>>(`/api/system/model-config/${id}/test`)
}

/** 设为默认模型 */
export function setDefaultModelConfig(id: number) {
  return request.post<any, R<void>>(`/api/system/model-config/${id}/set-default`)
}
