import axios from 'axios'
import { ElMessage } from 'element-plus'
import { clearSession, getSession } from './auth'

const service = axios.create({
  baseURL: 'http://localhost:8080', // 您的 Spring Boot 地址
  timeout: 5000
})

service.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code !== 0) {
        ElMessage.error(body.message || '请求失败')
        if ((body.message || '').includes('Token')) {
          clearSession()
          window.location.href = '/login'
        }
        return Promise.reject(new Error(body.message || '请求失败'))
      }
      return body.data
    }
    return body
  },
  error => {
    ElMessage.error(error.message || '网络请求失败')
    return Promise.reject(error)
  }
)

service.interceptors.request.use((config) => {
  const session = getSession()
  if (session?.token) {
    config.headers.Authorization = `Bearer ${session.token}`
  }
  return config
})

export default service