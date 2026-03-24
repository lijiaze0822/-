import request from '@/utils/request'

export function calculateCarbon(orderId) {
  return request.post(`/carbon/calculate/${orderId}`)
}

export function batchCalculateCarbon() {
  return request.post('/carbon/batch-calculate')
}

export function getCarbonPage(params) {
  return request.get('/carbon/page', { params })
}

export function getCarbonByOrder(orderId) {
  return request.get(`/carbon/order/${orderId}`)
}

export function getCarbonStats() {
  return request.get('/carbon/stats')
}

export function getCarbonReport(orderId) {
  return request.get(`/carbon/report/${orderId}`)
}

export function getCarbonMonthlyStats() {
  return request.get('/carbon/monthly-stats')
}
