import request from '@/utils/request'

export function optimizeRoute(params) {
  return request.get('/route/optimize', { params })
}

export function getSegments() {
  return request.get('/route/segments')
}

export function addSegment(data) {
  return request.post('/route/segment', data)
}

export function updateSegment(data) {
  return request.put('/route/segment', data)
}

export function deleteSegment(id) {
  return request.delete(`/route/segment/${id}`)
}
