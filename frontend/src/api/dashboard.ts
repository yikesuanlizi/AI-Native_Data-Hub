import request from '@/api/request'

export function getDashboardStats() {
  return request.get('/api/dashboard/stats')
}
