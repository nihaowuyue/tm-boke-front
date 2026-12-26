/**
 * @file 令牌本地存储
 * @desc 使用小程序隔离存储保存 accessToken、refreshToken 与用户信息
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
const TOKEN_KEY = 'mp_access_token'
const REFRESH_KEY = 'mp_refresh_token'
const USER_KEY = 'mp_user_info'

export function getAccessToken() {
  return uni.getStorageSync(TOKEN_KEY) || ''
}

export function setAccessToken(token) {
  if (token) uni.setStorageSync(TOKEN_KEY, token)
  else uni.removeStorageSync(TOKEN_KEY)
}

export function getRefreshToken() {
  return uni.getStorageSync(REFRESH_KEY) || ''
}

export function setRefreshToken(token) {
  if (token) uni.setStorageSync(REFRESH_KEY, token)
  else uni.removeStorageSync(REFRESH_KEY)
}

export function getSavedUserInfo() {
  return uni.getStorageSync(USER_KEY) || null
}

export function setSavedUserInfo(userInfo) {
  if (userInfo) uni.setStorageSync(USER_KEY, userInfo)
  else uni.removeStorageSync(USER_KEY)
}

export function clearAccessToken() {
  uni.removeStorageSync(TOKEN_KEY)
  uni.removeStorageSync(REFRESH_KEY)
  uni.removeStorageSync(USER_KEY)
}
