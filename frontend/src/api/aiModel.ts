import request from '@/api/request'

export interface AiModelConfig {
  id?: number
  provider: string
  modelName: string
  modelType: string  // 'chat' | 'embedding'
  baseUrl: string
  apiKey?: string
  temperature?: number
  maxTokens?: number
  isDefault: number  // 0 | 1
  status: number  // 0 | 1
  lastTestAt?: string
}

export interface AiModelProvider {
  id: number
  providerCode: string
  providerName: string
  defaultBaseUrl: string
}

// 获取供应商列表
export function listProviders(): Promise<AiModelProvider[]> {
  return request.get('/api/ai-model/providers').then((res: any) => res.data)
}

// 分页查询模型配置
export function getModelPage(
  pageNum: number,
  pageSize: number,
  filterType: string,
  filterProvider: string
): Promise<{ records: AiModelConfig[]; total: number }> {
  return request
    .get('/api/ai-model/page', {
      params: {
        pageNum,
        pageSize,
        modelType: filterType || undefined,
        provider: filterProvider || undefined
      }
    })
    .then((res: any) => res.data)
}

// 新增模型配置
export function createModel(data: AiModelConfig) {
  return request.post('/api/ai-model', data)
}

// 更新模型配置
export function updateModel(data: AiModelConfig) {
  return request.put('/api/ai-model', data)
}

// 删除模型配置
export function deleteModel(id: number) {
  return request.delete(`/api/ai-model/${id}`)
}

// 设为默认模型
export function setDefaultModel(id: number) {
  return request.post(`/api/ai-model/${id}/default`)
}

// 测试连接（表单）
export function testModel(
  data: Partial<AiModelConfig>
): Promise<{ success: boolean; message: string }> {
  return request.post('/api/ai-model/test', data).then((res: any) => res.data)
}

// 测试连接（按ID）
export function testModelById(
  id: number
): Promise<{ success: boolean; message: string }> {
  return request
    .post(`/api/ai-model/${id}/test`)
    .then((res: any) => res.data)
}
