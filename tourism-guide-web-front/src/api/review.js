import request from '../utils/request'

export function getReviews(params) {
  return request.get('/review/list', { params })
}

export function addReview(data) {
  return request.post('/review/add', data)
}

export function updateReview(reviewId, rating, content) {
  return request.put('/review/update/' + reviewId, null, { params: { rating, content } })
}

export function deleteReview(reviewId) {
  return request.delete('/review/delete/' + reviewId)
}

export function getAvgRating(params) {
  return request.get('/review/avg', { params })
}
