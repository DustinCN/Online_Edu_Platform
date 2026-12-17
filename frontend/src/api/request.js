import axios from 'axios'
import { auth } from '@/store/auth'
import { notify } from '@/composables/useToast'
import router from '@/router'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  timeout: 15000
})

request.interceptors.request.use((config) => {
  if (auth.token) {
    config.headers.Authorization = `Bearer ${auth.token}`
  }
  return config
})

// 后端统一返回 { code, message, data }，code === 0 表示成功
request.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code === 0) {
        return body.data
      }
      // 业务错误
      notify.error(body.message || '请求失败')
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body
  },
  (error) => {
    if (error.response) {
      const status = error.response.status
      const body = error.response.data
      // Vite 代理或网关在后端不可达时返回非 JSON 的 500 文本
      const isProxyError = status >= 500 && (!body || typeof body !== 'object' || !('code' in body))
      const message = isProxyError
        ? '无法连接后端服务，请确认后端已启动并监听 8080 端口'
        : (body && body.message) || error.message
      if (status === 401) {
        auth.logout()
        notify.error(message || '登录已失效，请重新登录')
        const current = router.currentRoute.value
        // 在登录页输错密码时保留原本的目标地址，避免把登录页套进 redirect。
        if (current.name !== 'login') {
          router.replace({ name: 'login', query: { redirect: current.fullPath } })
        }
      } else if (status === 403) {
        notify.error(message || '无权限执行该操作')
      } else if (status === 404) {
        notify.error(message || '资源不存在')
      } else {
        notify.error(message || `请求失败 (${status})`)
      }
    } else if (error.request) {
      notify.error('网络异常，请检查后端服务是否启动')
    } else {
      notify.error(error.message || '请求失败')
    }
    return Promise.reject(error)
  }
)

export default request
