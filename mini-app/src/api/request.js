/**
 * @file 统一请求封装
 * @desc 共用门户后端 /api 契约：{code,message,data}、token 自动续期与并发排队、统一错误提示
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/store/user'
import { getAccessToken, getRefreshToken, setAccessToken } from '@/utils/token'

const UNAUTHORIZED_CODE = 401
const REQUEST_TIMEOUT = 10000
const LOGIN_PATH = '/auth/login'
const REFRESH_PATH = '/web/auth/refresh'
const NO_RETRY_PATHS = [REFRESH_PATH, '/web/auth/login', '/web/auth/register', '/web/auth/captcha']
const ERROR_DEDUP_INTERVAL = 2000

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api'
const request = axios.create({ baseURL, timeout: REQUEST_TIMEOUT })

let refreshPromise = null
let lastErrorMessage = ''
let lastErrorTime = 0

request.interceptors.request.use((config) => {
  const token = getAccessToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

/**
 * 判断当前是否在公开页面
 * @returns {boolean} 是否公开页面
 */
function isOnPublicPage() {
  const route = router.currentRoute.value
  return Boolean(route && route.meta && route.meta.public)
}

/**
 * 相同错误提示去重
 * @param {string} message 错误文案
 * @returns {void}
 */
function showErrorOnce(message) {
  const now = Date.now()
  if (message === lastErrorMessage && now - lastErrorTime < ERROR_DEDUP_INTERVAL) return
  lastErrorMessage = message
  lastErrorTime = now
  ElMessage.error(message || '请求失败，请稍后重试')
}

/**
 * 清理登录态并在需登录页跳转登录
 * @param {string} message 失效提示
 * @returns {void}
 */
function expireSession(message) {
  useUserStore().clearAuth()
  const current = router.currentRoute.value
  if (isOnPublicPage() || current.path === LOGIN_PATH) return
  router.push({ path: LOGIN_PATH, query: { redirect: current.fullPath, reason: message } }).catch(() => {})
}

/**
 * 并发共享令牌刷新请求
 * @returns {Promise<string>} 新的 accessToken
 */
function requestRefreshToken() {
  const refreshToken = getRefreshToken()
  if (!refreshPromise) {
    refreshPromise = axios.post(`${baseURL}${REFRESH_PATH}`, { refreshToken }, { timeout: REQUEST_TIMEOUT })
      .then((response) => {
        const res = response.data
        if (res?.code != 1 || !res.data?.accessToken) {
          throw new Error(res?.message || '登录已过期，请重新登录')
        }
        const newAccessToken = res.data.accessToken
        setAccessToken(newAccessToken)
        useUserStore().token = newAccessToken
        return newAccessToken
      })
      .finally(() => {
        refreshPromise = null
      })
  }
  return refreshPromise
}

/**
 * 处理 401：优先静默刷新并重放原请求
 * @param {Object} config 原请求配置
 * @param {string} message 后端提示
 * @returns {Promise<any>} 重放结果
 */
function handleUnauthorized(config, message) {
  if (config._retry) {
    expireSession(message)
    return isOnPublicPage() ? Promise.resolve({ code: UNAUTHORIZED_CODE, message, data: null }) : Promise.reject(new Error(message))
  }
  if (NO_RETRY_PATHS.some((path) => (config.url || '').includes(path))) {
    return Promise.resolve({ code: UNAUTHORIZED_CODE, message, data: null })
  }
  if (!getRefreshToken()) {
    expireSession(message)
    return isOnPublicPage() ? Promise.resolve({ code: UNAUTHORIZED_CODE, message, data: null }) : Promise.reject(new Error(message))
  }
  return requestRefreshToken().then(
    () => request({ ...config, _retry: true }),
    () => {
      expireSession(message)
      return isOnPublicPage() ? Promise.resolve({ code: UNAUTHORIZED_CODE, message, data: null }) : Promise.reject(new Error(message))
    }
  )
}

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (response.config.responseType === 'blob' || !res || typeof res !== 'object') return res
    if (res.code == UNAUTHORIZED_CODE) {
      return handleUnauthorized(response.config, res.message || '登录已过期，请重新登录')
    }
    return res
  },
  (error) => {
    const config = error?.config || {}
    if (error?.response?.status === UNAUTHORIZED_CODE) {
      return handleUnauthorized(config, error?.response?.data?.message || '登录已过期，请重新登录')
    }
    if (!config.silent && !axios.isCancel(error)) {
      const isTimeout = error?.code === 'ECONNABORTED'
      showErrorOnce(error?.response?.data?.message || (isTimeout ? '请求超时，请稍后重试' : '网络异常，请稍后重试'))
    }
    return Promise.reject(error)
  }
)

export default request
