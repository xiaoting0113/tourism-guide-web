import request from '../utils/request'

export function getDestinationList(params) {
  return request.get('/destination/list', { params })
}

export function getDestinationDetail(id) {
  return request.get('/destination/detail/' + id)
}

export function getCategories() {
  return request.get('/destination/categories')
}

export function getRecommend(limit = 10) {
  return request.get('/destination/recommend', { params: { limit } })
}

export function getNearby(id, limit = 5) {
  return request.get('/destination/nearby/' + id, { params: { limit } })
}
