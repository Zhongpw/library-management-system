import axios from 'axios'
import { ElMessage } from 'element-plus'
import { clearAuthStorage, getToken } from '@/utils/auth'

// 统一 Axios 实例：基础地址来自环境变量，默认走 Vite 代理的 /api
const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000
})

let redirectingToLogin = false

// 请求拦截器：自动携带 JWT Token
request.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一解包 { code, message, data }，并统一提示错误
request.interceptors.response.use(
  (response) => {
    const result = response.data
    if (result && result.code === 200) {
      return result.data
    }
    const message = result?.message || '请求失败'
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  },
  (error) => {
    const status = error.response?.status
    const isLoginRequest = (error.config?.url || '').includes('/auth/login')
    let message = error.response?.data?.message || ''

    // 登录失效：清理 Token 并跳转登录页
    if (status === 401 && !isLoginRequest) {
      clearAuthStorage()
      if (!redirectingToLogin && window.location.pathname !== '/login') {
        redirectingToLogin = true
        ElMessage.error('登录已过期，请重新登录')
        const current = window.location.pathname + window.location.search
        window.location.href = `/login?redirect=${encodeURIComponent(current)}`
      }
      return Promise.reject(new Error(message || '登录已过期，请重新登录'))
    }

    if (!message) {
      if (error.code === 'ECONNABORTED') {
        message = '请求超时，请稍后重试'
      } else if (!error.response) {
        message = '网络异常，请检查后端服务是否启动'
      } else {
        const statusMessageMap = {
          400: '请求参数有误，请检查输入内容',
          403: '无权限访问该页面',
          404: '请求的资源不存在',
          405: '请求方法不支持',
          409: '数据冲突，请刷新后重试',
          500: '服务器内部错误，请稍后重试',
          502: '服务暂时不可用，请稍后重试',
          503: '服务暂时不可用，请稍后重试'
        }
        message = statusMessageMap[status] || '请求失败，请稍后重试'
      }
    }
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  }
)

export default request
