import axios from 'axios'
import { BASE_URL, TOKEN_KEY, CODE } from './config'

// ============ 真实后端请求封装 ============
// 仅在 USE_MOCK = false 时使用。统一处理 token、错误码、登录失效。
const instance = axios.create({
  baseURL: BASE_URL,
  timeout: 10000
})

// 请求拦截：自动带上 Authorization
instance.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers['Authorization'] = token
  }
  return config
})

// 响应拦截：解包统一返回体 { code, message, data }
instance.interceptors.response.use(
  (resp) => {
    const body = resp.data
    if (body.code === CODE.SUCCESS) {
      return body.data
    }
    // 业务错误，向上抛出可读 message
    return Promise.reject(new ApiError(body.code, body.message))
  },
  (error) => {
    // HTTP 层错误（含 401）
    const status = error.response?.status
    const msg = error.response?.data?.message
    if (status === CODE.UNAUTHORIZED) {
      handleUnauthorized()
      return Promise.reject(new ApiError(401, msg || '登录已失效，请重新登录'))
    }
    return Promise.reject(
      new ApiError(status || 500, msg || '网络异常，请稍后再试')
    )
  }
)

export class ApiError extends Error {
  constructor(code, message) {
    super(message)
    this.code = code
  }
}

function handleUnauthorized() {
  localStorage.removeItem(TOKEN_KEY)
  // 交由路由守卫处理跳转
  if (location.pathname !== '/login') {
    location.href = '/login'
  }
}

export default instance
