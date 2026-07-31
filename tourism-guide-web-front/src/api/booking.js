import request from '../utils/request'

export function getGuides() {
  return request.get('/booking/guides')
}

export function getGuideServices(params) {
  return request.get('/booking/services', { params })
}

export function createBooking(data) {
  return request.post('/booking/create', data)
}

export function getMyBookings(params) {
  return request.get('/booking/my', { params })
}

export function getGuideBookings(params) {
  return request.get('/booking/guide', { params })
}

export function getBookingDetail(id) {
  return request.get('/booking/detail/' + id)
}

export function cancelBooking(id) {
  return request.put('/booking/cancel/' + id)
}

export function confirmBooking(id) {
  return request.put('/booking/confirm/' + id)
}

export function completePay(bookingId) {
  return request.post('/pay/complete/booking/' + bookingId)
}

export function deleteBooking(id) {
  return request.delete('/booking/delete/' + id)
}

export function getGuideReviews(guideUserId) {
  return request.get('/booking/guide-reviews', { params: { guideUserId } })
}
