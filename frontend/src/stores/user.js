/**
 * 用户状态管理 — 登录、登出、用户信息
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  // ---------- 状态 ----------
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  // ---------- 计算属性 ----------
  const isLoggedIn = computed(() => !!token.value)

  // ---------- 模拟登录 ----------
  async function login(credentials) {
    // 模拟异步请求
    return new Promise((resolve, reject) => {
      setTimeout(() => {
        if (credentials.username === 'admin' && credentials.password === 'admin123') {
          const mockToken = 'mock-token-' + Date.now()
          const mockUser = {
            id: 1,
            username: 'admin',
            nickname: '系统管理员',
            avatar: '',
            email: 'admin@example.com',
            phone: '138****8888',
            role: '超级管理员',
            createTime: '2024-01-01'
          }
          token.value = mockToken
          userInfo.value = mockUser
          localStorage.setItem('token', mockToken)
          localStorage.setItem('userInfo', JSON.stringify(mockUser))
          resolve(mockUser)
        } else {
          reject(new Error('用户名或密码错误'))
        }
      }, 800)
    })
  }

  // ---------- 登出 ----------
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  // ---------- 更新用户信息 ----------
  function updateUserInfo(info) {
    userInfo.value = { ...userInfo.value, ...info }
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    login,
    logout,
    updateUserInfo
  }
})
