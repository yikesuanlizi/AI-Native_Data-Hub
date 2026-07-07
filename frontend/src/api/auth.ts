import request from '@/api/request'

export function login(data: any) {
  return request({
    url: '/api/auth/login',
    method: 'post',
    data
  })
}

export function register(data: any) {
  return request({
    url: '/api/auth/register',
    method: 'post',
    data
  })
}

export function logout() {
  return request({
    url: '/api/auth/logout',
    method: 'post'
  })
}

export function getUserInfo() {
  return request({
    url: '/api/auth/user-info',
    method: 'get'
  })
}
