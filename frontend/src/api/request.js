/**
 * @file Axios 统一请求封装
 * @desc 统一 baseURL、token 请求头、{code,message,data} 响应、错误处理、401 跳转、超时与取消
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/store/user'
import { getAccessToken } from '@/utils/token'

/** 未登录响应码，与后端 ResultCode.UNAUTHORIZED 一致 */
const UNAUTHORIZED_CODE = 401
/** 请求超时时间（毫秒） */
const REQUEST_TIMEOUT = 10000
/** 登录页路径 */
const LOGIN_PATH = '/login'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: REQUEST_TIMEOUT
})

request.interceptors.request.use((config) => {
  const token = getAccessToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

/**
 * 处理未登录或令牌失效：清理登录态并跳转登录页，携带后端友好提示
 * @param {string} message 后端返回的错误提示
 * @returns {void}
 */
function handleUnauthorized(message) {
  useUserStore().clearAuth()
  if (router.currentRoute.value.path !== LOGIN_PATH) {
    router.push({
      path: LOGIN_PATH,
      query: { redirect: router.currentRoute.value.fullPath, reason: message }
    })
  }
}

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res?.code == UNAUTHORIZED_CODE) {
      handleUnauthorized(res.message || '请先登录后再操作')
    }
    return res
  },
  (error) => {
    // Security 的 401 走 error 分支，业务体里的 401 走 response 分支
    if (error?.response?.status === UNAUTHORIZED_CODE) {
      const message = error?.response?.data?.message || '请先登录后再操作'
      handleUnauthorized(message)
      return Promise.reject(error)
    }
    const isTimeout = error?.code === 'ECONNABORTED'
    ElMessage.error(isTimeout ? '请求超时，请稍后重试' : '网络异常，请稍后重试')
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
