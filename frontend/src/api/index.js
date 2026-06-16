// API 封装 — Axios 实例 + 请求/响应拦截器 + 重试
import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建 Axios 实例
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: Number(import.meta.env.VITE_API_TIMEOUT) || 15000
})

// 请求拦截器 — 自动附加 Token
request.interceptors.request.use(
  config => {
    const token = sessionStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器 — 统一错误处理
let isRedirectingToLogin = false

request.interceptors.response.use(
  response => {
    const { data } = response
    // 根据后端约定的数据结构判断
    if (data.code && data.code !== 200) {
      ElMessage.error(data.msg || '请求失败')
      return Promise.reject(new Error(data.msg))
    }
    return data
  },
  async error => {
    const { response, config } = error

    if (response) {
      switch (response.status) {
        case 401:
          if (!isRedirectingToLogin) {
            isRedirectingToLogin = true
            ElMessage.error('登录已过期，请重新登录')
            sessionStorage.removeItem('token')
            sessionStorage.removeItem('userInfo')
            // 使用 router 跳转而非 window.location，保持 SPA 状态
            const { useRouter } = await import('vue-router')
            const router = useRouter()
            router.push('/login').finally(() => {
              isRedirectingToLogin = false
            })
          }
          break
        case 403:
          ElMessage.error('没有权限访问')
          break
        case 404:
          ElMessage.error('请求的资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(response.data?.msg || '网络错误')
      }
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请重试')
    } else {
      ElMessage.error('网络连接失败，请检查网络')
    }

    return Promise.reject(error)
  }
)

export default request
