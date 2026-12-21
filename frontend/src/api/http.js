import axios from 'axios'
import { clearAuth, getToken } from '../stores/auth'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '/api',
  timeout: 15000
})

http.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response.data,
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message
      || (status === 401 ? '请先登录'
        : status === 403 ? '无权限访问'
          : status === 404 ? '资源不存在'
            : '请求失败，请稍后重试')
    if (status === 401 && !window.location.pathname.includes('login')) {
      clearAuth()
      const redirect = encodeURIComponent(window.location.pathname + window.location.search)
      window.location.href = `/login?redirect=${redirect}`
    }
    return Promise.reject(new Error(message))
  }
)

export default http
