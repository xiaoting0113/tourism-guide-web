import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers['Authorization'] = 'Bearer ' + token
  }
  return config
}, error => Promise.reject(error))

request.interceptors.response.use(response => {
  const data = response.data
  if (data.code === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('roleType')
    window.location.href = '/login'
    return Promise.reject(new Error(data.message || '未登录'))
  }
  if (data.code !== 200) {
    ElMessage.error(data.message || '请求失败')
    return Promise.reject(new Error(data.message))
  }
  return data
}, error => {
  if (error.response && error.response.status === 401) {
    localStorage.removeItem('token')
    localStorage.removeItem('roleType')
    window.location.href = '/login'
    return Promise.reject(error)
  }
  ElMessage.error('网络请求失败')
  return Promise.reject(error)
})

export default request
