import request from '@/utils/request'

export function getStationPage(params) {
  return request.get('/station/page', { params })
}

export function getStationList() {
  return request.get('/station/list')
}

export function addStation(data) {
  return request.post('/station', data)
}

export function updateStation(data) {
  return request.put('/station', data)
}

export function deleteStation(id) {
  return request.delete(`/station/${id}`)
}
