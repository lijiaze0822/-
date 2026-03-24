import request from '@/utils/request'

export function getWarningPage(params) {
  return request.get('/warning/page', { params })
}

export function handleWarning(id, remark) {
  return request.post(`/warning/handle/${id}`, null, { params: { remark } })
}

export function scanWarnings() {
  return request.post('/warning/scan')
}
