import { defineStore } from 'pinia'
import { ref } from 'vue'
import { loginApi, registerApi, getUserInfoApi } from '../api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)
  const roleType = ref(localStorage.getItem('roleType') || '')

  async function login(data) {
    const res = await loginApi(data)
    token.value = res.data.token
    userInfo.value = {
      userId: res.data.userId,
      username: res.data.username,
      nickname: res.data.nickname,
      roleType: res.data.roleType,
      avatar: res.data.avatar
    }
    roleType.value = res.data.roleType
    localStorage.setItem('token', res.data.token)
    localStorage.setItem('roleType', res.data.roleType)
    localStorage.setItem('userId', res.data.userId)
    return res
  }

  async function register(data) {
    return await registerApi(data)
  }

  async function fetchUserInfo() {
    const res = await getUserInfoApi()
    userInfo.value = res.data
    roleType.value = res.data.roleType
    localStorage.setItem('roleType', res.data.roleType)
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    roleType.value = ''
    localStorage.removeItem('token')
    localStorage.removeItem('roleType')
  }

  return { token, userInfo, roleType, login, register, fetchUserInfo, logout }
})
