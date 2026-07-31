import request from '../utils/request'

export function getMyPlans() {
  return request.get('/plan/my')
}

export function getSharedPlans() {
  return request.get('/plan/shared')
}

export function getPlanDetail(planId) {
  return request.get('/plan/detail/' + planId)
}

export function savePlan(data) {
  return request.post('/plan/save', data)
}

export function updatePlan(planId, data) {
  return request.put('/plan/update/' + planId, data)
}

export function deletePlan(planId) {
  return request.delete('/plan/' + planId)
}

export function generatePlan(data) {
  return request.post('/plan/generate', data)
}

export function exportPlan(planId) {
  return request.get('/plan/export/' + planId)
}

export function toggleShare(planId) {
  return request.put('/plan/share/' + planId)
}

export function previewNearby(destinationId) {
  return request.get('/plan/nearby/' + destinationId)
}
