import request from '@/utils/request'

export function getInventoryPage(params) {
  return request.get('/inventory/page', { params })
}

export function addInventory(data) {
  return request.post('/inventory', data)
}

export function updateInventory(data) {
  return request.put('/inventory', data)
}

export function deleteInventory(id) {
  return request.delete(`/inventory/${id}`)
}

export function deductInventory(id, quantity) {
  return request.post(`/inventory/deduct/${id}`, null, { params: { quantity } })
}

export function checkStockWarnings() {
  return request.post('/inventory/check-warning')
}
