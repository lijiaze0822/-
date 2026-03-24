import request from '@/utils/request'

export function getOverview() {
  return request.get('/dashboard/overview')
}

export function getOrderStatus() {
  return request.get('/dashboard/order-status')
}

export function getStationMap() {
  return request.get('/dashboard/station-map')
}

export function getCarbonTrend() {
  return request.get('/dashboard/carbon-trend')
}

export function getVehicleStatus() {
  return request.get('/dashboard/vehicle-status')
}
