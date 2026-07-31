import request from '../utils/request'

export function getProducts(params) {
  return request.get('/order/products', { params })
}

export function getProductDetail(id) {
  return request.get('/order/product/' + id)
}

export function createOrder(data) {
  return request.post('/order/create', null, { params: data })
}

export function getMyOrders(params) {
  return request.get('/order/my', { params })
}

export function cancelOrder(id) {
  return request.put('/order/cancel/' + id)
}

export function payBooking(bookingId) {
  return request.post('/pay/create/booking', null, { params: { bookingId } })
}

export function payOrder(orderId) {
  return request.post('/pay/create/order', null, { params: { orderId } })
}
