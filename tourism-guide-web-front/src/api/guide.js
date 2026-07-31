import request from '../utils/request'

export function getGuideList(params) {
  return request.get('/guide/list', { params })
}

export function getGuideDetail(id) {
  return request.get('/guide/detail/' + id)
}

export function saveGuide(data) {
  return request.post('/guide/save', data)
}

export function updateGuide(data) {
  return request.put('/guide/update', data)
}

export function deleteGuide(id) {
  return request.delete('/guide/' + id)
}

export function likeGuide(id) {
  return request.post('/guide/like/' + id)
}

export function collectGuide(id) {
  return request.post('/guide/collect/' + id)
}

export function getGuideComments(guideId) {
  return request.get('/guide/comments/' + guideId)
}

export function addGuideComment(guideId, content) {
  return request.post('/guide/comment/' + guideId, null, { params: { content } })
}
