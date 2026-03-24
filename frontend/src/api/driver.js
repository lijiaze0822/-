import request from '@/utils/request'

export function getDriverPage(params) {
  return request.get('/driver/page', { params })
}

export function getDriverList(params) {
  return request.get('/driver/list', { params })
}

export function addDriver(data) {
  return request.post('/driver', data)
}

export function updateDriver(data) {
  return request.put('/driver', data)
}

export function deleteDriver(id) {
  return request.delete(`/driver/${id}`)
}
