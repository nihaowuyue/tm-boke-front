/**
 * @file Axios 统一请求封装
 * @desc 统一 baseURL、token 请求头、{code,message,data} 响应、401 自动刷新重试、超时与网络错误提示
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 3.0.0
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/store/user'
import { getAccessToken, getRefreshToken, setAccessToken } from '@/utils/token'

/** 未登录响应码，与后端 ResultCode.UNAUTHORIZED 一致 */
const UNAUTHORIZED_CODE = 401
/** 请求超时时间（毫秒） */
const REQUEST_TIMEOUT = 10000
/** 登录页路径 */
const LOGIN_PATH = '/login'
/** 刷新令牌接口路径 */
const REFRESH_PATH = '/web/auth/refresh'
/** 认证类接口 401 不触发刷新重试，避免死循环 */
const NO_RETRY_PATHS = [REFRESH_PATH, '/web/auth/login', '/web/auth/register', '/web/auth/captcha']

/** 相同错误提示去重窗口（毫秒） */
const ERROR_DEDUP_INTERVAL = 2000

const baseURL = import.meta.env.VITE_API_BASE_URL || '/api'

const request = axios.create({
  baseURL,
  timeout: REQUEST_TIMEOUT
})

/** 当前正在进行的刷新 Promise，并发 401 共享同一个刷新结果实现排队 */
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

/** 当前是否处于公开页面，公开页 401 只清理失效 token，不强制踢回登录页 */
function isOnPublicPage() {
  const route = router.currentRoute.value
  return Boolean(route && route.meta && route.meta.public)
}

/**
 * 展示去重后的错误提示，避免并发接口同时失败刷屏
 * @param {string} message 错误提示
 * @returns {void}
 */
function showErrorOnce(message) {
  const now = Date.now()
  if (message === lastErrorMessage && now - lastErrorTime < ERROR_DEDUP_INTERVAL) return
  lastErrorMessage = message
  lastErrorTime = now
  ElMessage.error(message)
}

/**
 * 清理登录态并在非公开页跳转登录页
 * @param {string} message 提示文案
 * @returns {void}
 */
function expireSession(message) {
  useUserStore().clearAuth()
  const current = router.currentRoute.value
  if (isOnPublicPage() || current.path === LOGIN_PATH) return
  router.push({
    path: LOGIN_PATH,
    query: { redirect: current.fullPath, reason: message }
  }).catch(() => {})
}

/**
 * 使用独立 axios 请求刷新令牌，绕过业务拦截器防止 refresh 自身 401 递归触发刷新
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
 * 判断请求是否跳过自动刷新重试
 * @param {Object} config 请求配置
 * @returns {boolean} 是否跳过
 */
function shouldSkipRefresh(config) {
  if (config.skipAuthRetry) return true
  const url = config.url || ''
  return NO_RETRY_PATHS.some((path) => url.includes(path))
}

/**
 * 统一处理业务 401 与 HTTP 401：优先静默刷新并重放原请求，失败再退出登录态
 * @param {Object} config 原请求配置
 * @param {string} message 后端返回的未登录提示
 * @returns {Promise<any>} 重放结果或失败响应
 */
function handleUnauthorized(config, message) {
  if (config._retry) {
    // 已经刷新并重试过一次仍 401，说明账号或权限确实失效
    expireSession(message)
    return isOnPublicPage() ? Promise.resolve({ code: UNAUTHORIZED_CODE, message, data: null }) : Promise.reject(new Error(message))
  }
  if (shouldSkipRefresh(config)) {
    return Promise.resolve({ code: UNAUTHORIZED_CODE, message, data: null })
  }
  if (!getRefreshToken()) {
    expireSession(message)
    return isOnPublicPage() ? Promise.resolve({ code: UNAUTHORIZED_CODE, message, data: null }) : Promise.reject(new Error(message))
  }

  const retryConfig = { ...config, _retry: true }
  return requestRefreshToken().then(
    () => request(retryConfig),
    () => {
      expireSession(message)
      return isOnPublicPage() ? Promise.resolve({ code: UNAUTHORIZED_CODE, message, data: null }) : Promise.reject(new Error(message))
    }
  )
}

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (response.config.responseType === 'blob' || !res || typeof res !== 'object') {
      return res
    }
    if (res.code == UNAUTHORIZED_CODE) {
      return handleUnauthorized(response.config, res.message || '登录已过期，请重新登录')
    }
    return res
  },
  (error) => {
    const config = error?.config || {}
    if (error?.response?.status === UNAUTHORIZED_CODE) {
      const message = error?.response?.data?.message || '登录已过期，请重新登录'
      return handleUnauthorized(config, message)
    }
    if (!config.silent && !axios.isCancel(error)) {
      const isTimeout = error?.code === 'ECONNABORTED'
      const serverMessage = error?.response?.data?.message
      showErrorOnce(serverMessage || (isTimeout ? '请求超时，请稍后重试' : '网络异常，请稍后重试'))
    }
    return Promise.reject(error)
  }
)

/**
 * 创建请求取消控制器，传入 axios 配置的 signal 即可取消请求
 * @returns {AbortController} 取消控制器
 * @example const controller = createAbortController(); request.get('/web/articles', { signal: controller.signal }); controller.abort()
 */
export function createAbortController() {
  return new AbortController()
}

export default request
