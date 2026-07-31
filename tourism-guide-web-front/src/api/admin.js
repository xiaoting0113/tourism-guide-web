import request from '../utils/request'

export function getDashboard() {
  return request.get('/admin/dashboard')
}

export function getUsers(params) {
  return request.get('/admin/users', { params })
}

export function updateUserStatus(userId, status) {
  return request.put('/admin/user/status/' + userId, null, { params: { status } })
}

export function auditMerchant(userId, status) {
  return request.put('/admin/audit/merchant/' + userId, null, { params: { status } })
}

export function getAdminGuides(params) {
  return request.get('/admin/guides', { params })
}

export function auditGuide(guideId, status) {
  return request.put('/admin/audit/guide/' + guideId, null, { params: { status } })
}

export function getAdminBookings(params) {
  return request.get('/admin/bookings', { params })
}

export function getAdminOrders(params) {
  return request.get('/admin/orders', { params })
}

export function saveDestination(data) {
  return request.post('/admin/destination/save', data)
}

export function deleteDestination(id) {
  return request.delete('/admin/destination/' + id)
}

export function searchAmapPoi(params) {
  return request.get('/admin/amap/pois', { params })
}

export function getAmapPoiDetail(poiId) {
  return request.get('/admin/amap/poi/' + poiId)
}
