import request from '@/utils/request'

export function getOrderPage(params) {
  return request.get('/order/page', { params })
}

export function createOrder(data) {
  return request.post('/order', data)
}

export function updateOrder(data) {
  return request.put('/order', data)
}

export function deleteOrder(id) {
  return request.delete(`/order/${id}`)
}

export function getOrderDetail(id) {
  return request.get(`/order/${id}`)
}

export function assignOrder(id, params) {
  return request.post(`/order/assign/${id}`, null, { params })
}

export function dispatchOrder(id) {
  return request.post(`/order/dispatch/${id}`)
}

export function transitOrder(id) {
  return request.post(`/order/transit/${id}`)
}

export function deliverOrder(id) {
  return request.post(`/order/deliver/${id}`)
}

export function signOrder(id) {
  return request.post(`/order/sign/${id}`)
}

export function cancelOrder(id) {
  return request.post(`/order/cancel/${id}`)
}

export function getOrderStats() {
  return request.get('/order/stats')
}
