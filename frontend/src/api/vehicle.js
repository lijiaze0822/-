import request from '@/utils/request'

export function getVehiclePage(params) {
  return request.get('/vehicle/page', { params })
}

export function getVehicleList(params) {
  return request.get('/vehicle/list', { params })
}

export function addVehicle(data) {
  return request.post('/vehicle', data)
}

export function updateVehicle(data) {
  return request.put('/vehicle', data)
}

export function deleteVehicle(id) {
  return request.delete(`/vehicle/${id}`)
}
