import axios from 'axios'
import { ElMessage, ElLoading } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000
})

// 统一加载提示：计数式，多个并发请求只显示一个 loading
let loadingInstance = null
let loadingCount = 0
function showLoading() {
  if (loadingCount === 0) {
    loadingInstance = ElLoading.service({ lock: true, text: '加载中...', background: 'rgba(255,255,255,0.6)' })
  }
  loadingCount++
}
function hideLoading() {
  loadingCount = Math.max(0, loadingCount - 1)
  if (loadingCount === 0 && loadingInstance) {
    loadingInstance.close()
    loadingInstance = null
  }
}

// 错误提示节流，避免并发请求重复弹窗
let lastMessage = ''
let lastTime = 0
function showError(message) {
  const now = Date.now()
  if (message === lastMessage && now - lastTime < 1500) return
  lastMessage = message
  lastTime = now
  ElMessage.error(message || '请求失败，请稍后重试')
}

// 请求拦截器：统一注入 token
service.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    // Sa‑Token 不要 Bearer!!!
    if (token) config.headers.Authorization = token
    if (config.loading !== false) showLoading()
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理业务码、401、500
service.interceptors.response.use(
  (response) => {
    hideLoading()
    const res = response.data
    if (res.code === 200) return res

    if (res.code === 401) {
      handleUnauthorized()
      return Promise.reject(res)
    }
    if (res.code === 403) {
      showError('没有权限执行该操作')
      return Promise.reject(res)
    }
    showError(res.message || '业务处理失败')
    return Promise.reject(res)
  },
  (error) => {
    hideLoading()
    const status = error.response?.status
    if (status === 401) {
      handleUnauthorized()
    } else if (status === 500) {
      showError('服务器异常，请稍后重试')
    } else if (error.code === 'ECONNABORTED') {
      showError('请求超时，请检查网络')
    } else {
      showError(error.response?.data?.message || '网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

let redirecting = false
function handleUnauthorized() {
  if (redirecting) return
  redirecting = true
  showError('登录已过期，请重新登录')
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  const current = router.currentRoute.value.fullPath
  router.replace({ path: '/login', query: { redirect: current } })
  setTimeout(() => (redirecting = false), 1000)
}

export default service