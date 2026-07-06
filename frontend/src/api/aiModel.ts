import request from '@/utils/request'

export function getModelPage(params: any) {
  return request({
    url: '/ai-model/page',
    method: 'get',
    params
  })
}

export function getModelList() {
  return request({
    url: '/ai-model/list',
    method: 'get'
  })
}

export function getModelDetail(id: number) {
  return request({
    url: `/ai-model/${id}`,
    method: 'get'
  })
}

export function getDefaultModel() {
  return request({
    url: '/ai-model/default',
    method: 'get'
  })
}

export function createModel(data: any) {
  return request({
    url: '/ai-model',
    method: 'post',
    data
  })
}

export function updateModel(data: any) {
  return request({
    url: '/ai-model',
    method: 'put',
    data
  })
}

export function deleteModel(id: number) {
  return request({
    url: `/ai-model/${id}`,
    method: 'delete'
  })
}

export function testModel(data: any) {
  return request({
    url: '/ai-model/test',
    method: 'post',
    data
  })
}
