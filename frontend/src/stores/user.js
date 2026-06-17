// 用户状态管理 — 登录、登出、用户信息
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/api'

export const useUserStore = defineStore('user', () => {
  // ---------- 状态 ----------
  // 使用 sessionStorage 替代 localStorage，降低 XSS 风险
  const token = ref(sessionStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(sessionStorage.getItem('userInfo') || 'null'))

  // ---------- 计算属性 ----------
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === '超级管理员')

  // ---------- 登录 ----------
  async function login(credentials) {
    const res = await request.post('/login', credentials)
    const { token: newToken, userInfo: newUserInfo } = res.data
    token.value = newToken
    userInfo.value = newUserInfo
    sessionStorage.setItem('token', newToken)
    sessionStorage.setItem('userInfo', JSON.stringify(newUserInfo))
    return newUserInfo
  }

  // ---------- 登出 ----------
  async function logout() {
    try {
      await request.post('/logout')
    } catch (e) {
      // 即使后端请求失败，也要清除本地状态
    }
    token.value = ''
    userInfo.value = null
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('userInfo')
  }

  // ---------- 更新用户信息 ----------
  function updateUserInfo(info) {
    userInfo.value = { ...userInfo.value, ...info }
    sessionStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    login,
    logout,
    updateUserInfo
  }
})
