import request from '../utils/request'

export function loginApi(data) {
  return request.post('/auth/login', data)
}

export function registerApi(data) {
  return request.post('/auth/register', data)
}

export function sendCodeApi(phone) {
  return request.post('/auth/send-code', null, { params: { phone } })
}

export function getUserInfoApi() {
  return request.get('/auth/info')
}

export function updateNickname(nickname) {
  return request.put('/auth/nickname', null, { params: { nickname } })
}
