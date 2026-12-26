/**
 * @file 小程序统一请求封装
 * @desc 共用博客后端 /api 契约：{code,message,data}、401 自动刷新排队、统一错误提示
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { getAccessToken, getRefreshToken, setAccessToken } from '@/utils/token'

/** 已备案 HTTPS 域名（微信不认 IP）；开发者工具本地调试可改为 http://127.0.0.1:8080/api */
export const API_BASE_URL = 'https://wangmh073.icu/api'
const REFRESH_PATH = '/web/auth/refresh'
const NO_RETRY_PATHS = [REFRESH_PATH, '/web/auth/login', '/web/auth/register', '/web/auth/captcha']
let refreshPromise = null
let lastError = ''
let lastErrorTime = 0

/**
 * 统一错误提示去重
 * @param {string} message 错误文案
 * @returns {void}
 */
function toastError(message) {
  const now = Date.now()
  if (message === lastError && now - lastErrorTime < 2000) return
  lastError = message
  lastErrorTime = now
  uni.showToast({ title: message || '请求失败，请稍后重试', icon: 'none', duration: 2200 })
}

/**
 * 不带业务拦截器的原生请求，用于刷新令牌与重放
 * @param {Object} options 请求参数
 * @returns {Promise<Object>} 后端响应
 */
function rawRequest(options) {
  return new Promise((resolve, reject) => {
    uni.request({
      url: API_BASE_URL + options.url,
      method: options.method || 'GET',
      data: options.data,
      timeout: 10000,
      header: options.header || {},
      success: (res) => resolve(res),
      fail: () => reject(new Error('网络异常，请稍后重试'))
    })
  })
}

/**
 * 并发共享令牌刷新
 * @returns {Promise<string>} 新 accessToken
 */
function refreshAccessToken() {
  if (!refreshPromise) {
    refreshPromise = rawRequest({
      url: REFRESH_PATH,
      method: 'POST',
      data: { refreshToken: getRefreshToken() }
    }).then((res) => {
      const data = res.data
      if (res.statusCode !== 200 || data?.code != 1 || !data.data?.accessToken) {
        throw new Error(data?.message || '登录已过期，请重新登录')
      }
      setAccessToken(data.data.accessToken)
      return data.data.accessToken
    }).finally(() => {
      refreshPromise = null
    })
  }
  return refreshPromise
}

/**
 * 业务请求入口
 * @param {Object} options url/method/data/header
 * @returns {Promise<Object>} 后端业务响应 {code,message,data}
 */
function request(options) {
  const token = getAccessToken()
  const header = { ...(options.header || {}) }
  if (token) header.Authorization = `Bearer ${token}`
  return rawRequest({ ...options, header }).then((res) => {
    const body = res.data
    if (res.statusCode === 401 || body?.code == 401) {
      if (options._retry || NO_RETRY_PATHS.some((p) => options.url.includes(p)) || !getRefreshToken()) {
        return { code: 401, message: '登录已过期，请重新登录', data: null }
      }
      return refreshAccessToken().then(
        () => request({ ...options, _retry: true }),
        () => ({ code: 401, message: '登录已过期，请重新登录', data: null })
      )
    }
    if (res.statusCode !== 200) {
      toastError(body?.message || '请求失败，请稍后重试')
      return { code: res.statusCode, message: body?.message || '请求失败', data: null }
    }
    return body
  }).catch((err) => {
    toastError(err?.message)
    throw err
  })
}

request.get = (url, data) => request({ url, method: 'GET', data })
request.post = (url, data) => request({ url, method: 'POST', data })
request.put = (url, data) => request({ url, method: 'PUT', data })
request.delete = (url, data) => request({ url, method: 'DELETE', data })

/**
 * 上传单张图片到后端本地存储
 * @param {string} filePath 本地临时图片路径
 * @returns {Promise<Object>} {code,message,data:{url}}
 */
export function uploadImage(filePath) {
  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: API_BASE_URL + '/web/upload/image',
      filePath,
      name: 'file',
      timeout: 60000,
      header: getAccessToken() ? { Authorization: `Bearer ${getAccessToken()}` } : {},
      success: (res) => {
        let body = {}
        try {
          body = JSON.parse(res.data)
        } catch (e) {
          body = { code: 500, message: '上传响应解析失败' }
        }
        if (body?.code != 1) {
          uni.showToast({ title: body?.message || '图片上传失败', icon: 'none' })
        }
        resolve(body)
      },
      fail: () => {
        uni.showToast({ title: '图片上传失败，请重试', icon: 'none' })
        reject(new Error('图片上传失败'))
      }
    })
  })
}

export default request
