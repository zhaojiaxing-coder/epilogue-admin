// API 封装 — Axios 实例 + 请求/响应拦截器 + 重试
import axios, { type AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'

const SUCCESS_CODE = 200
const HTTP_STATUS = { UNAUTHORIZED: 401, FORBIDDEN: 403, NOT_FOUND: 404, SERVER_ERROR: 500 }

export interface ApiResponse<T = unknown> {
  code?: number
  message?: string
  msg?: string
  data: T
  traceId?: string
  details?: unknown
}

interface ApiError extends Error {
  response?: AxiosResponse<ApiResponse>
  traceId?: string
  details?: unknown
}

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
request.interceptors.response.use(
  (response) => {
    const { data } = response as AxiosResponse<ApiResponse>
    // 根据后端约定的数据结构判断
    if (data.code && data.code !== SUCCESS_CODE) {
      const message = data.message || data.msg || '请求失败'
      const error = new Error(message) as ApiError
      error.response = response
      error.traceId = data.traceId
      error.details = data.details
      ElMessage.error(formatErrorMessage(message, data.traceId))
      return Promise.reject(error)
    }
    // 拦截器解包为业务 data 返回（非标准 AxiosResponse），调用方通过泛型断言消费
    return data as unknown as AxiosResponse
  },
  async error => {
    const { response, config } = error

    if (response) {
      switch (response.status) {
        case HTTP_STATUS.UNAUTHORIZED:
          ElMessage.error('登录已过期，请重新登录')
          sessionStorage.removeItem('token')
          sessionStorage.removeItem('userInfo')
          window.location.href = '/login'
          break
        case HTTP_STATUS.FORBIDDEN:
          ElMessage.error('没有权限访问')
          break
        case HTTP_STATUS.NOT_FOUND:
          ElMessage.error('请求的资源不存在')
          break
        case HTTP_STATUS.SERVER_ERROR:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(formatErrorMessage(response.data?.message || response.data?.msg || '网络错误', response.data?.traceId))
      }
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请重试')
    } else {
      ElMessage.error('网络连接失败，请检查网络')
    }

    return Promise.reject(error)
  }
)

function formatErrorMessage(message: string, traceId?: string) {
  return traceId ? `${message}（追踪ID：${traceId}）` : message
}

export default request
