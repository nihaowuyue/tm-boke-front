/**
 * @file 访问令牌加密存储
 * @desc token 经 AES 加密后存入 localStorage，读取时解密，避免明文暴露
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import CryptoJS from 'crypto-js'

/** localStorage 存储键 */
const TOKEN_KEY = 'blog_access_token'
const REFRESH_TOKEN_KEY = 'blog_refresh_token'
const USER_INFO_KEY = 'blog_user_info'
/** AES 加密密钥（前端混淆用途，真正安全依赖 HTTPS 与后端校验） */
const SECRET_KEY = 'blog-token-aes-key-2026-12'

/**
 * 读取并解密指定键的内容
 * @param {string} key localStorage 键名
 * @returns {string} 解密后的字符串，读取或解密失败返回空串
 * @example readEncrypted(TOKEN_KEY)
 */
function readEncrypted(key) {
  const cipher = localStorage.getItem(key)
  if (!cipher) return ''
  try {
    return CryptoJS.AES.decrypt(cipher, SECRET_KEY).toString(CryptoJS.enc.Utf8)
  } catch (error) {
    localStorage.removeItem(key)
    return ''
  }
}

/**
 * 加密并写入指定键
 * @param {string} key localStorage 键名
 * @param {string} value 明文内容
 * @returns {void}
 * @example writeEncrypted(TOKEN_KEY, 'xxx')
 */
function writeEncrypted(key, value) {
  if (!value) {
    localStorage.removeItem(key)
    return
  }
  localStorage.setItem(key, CryptoJS.AES.encrypt(value, SECRET_KEY).toString())
}

/**
 * 读取并解密当前访问令牌
 * @returns {string} 访问令牌，未登录或解密失败返回空串
 * @example getAccessToken()
 */
export function getAccessToken() {
  return readEncrypted(TOKEN_KEY)
}

/**
 * 加密并保存访问令牌到 localStorage
 * @param {string} token 后端签发的 accessToken
 * @returns {void}
 * @example setAccessToken('xxx')
 */
export function setAccessToken(token) {
  writeEncrypted(TOKEN_KEY, token)
}

/**
 * 读取并解密用户信息
 * @returns {Object|null} 用户信息对象，无记录返回 null
 * @example getSavedUserInfo()
 */
export function getSavedUserInfo() {
  const text = readEncrypted(USER_INFO_KEY)
  if (!text) return null
  try {
    return JSON.parse(text)
  } catch (error) {
    localStorage.removeItem(USER_INFO_KEY)
    return null
  }
}

/**
 * 加密并保存用户信息
 * @param {Object|null} userInfo 用户信息对象
 * @returns {void}
 * @example setSavedUserInfo({ id: 1, username: 'yourUsername', role: 'ADMIN' })
 */
export function setSavedUserInfo(userInfo) {
  writeEncrypted(USER_INFO_KEY, userInfo ? JSON.stringify(userInfo) : '')
}

/**
 * 读取刷新令牌
 * @returns {string} 刷新令牌，不存在返回空串
 * @example getRefreshToken()
 */
export function getRefreshToken() {
  return readEncrypted(REFRESH_TOKEN_KEY)
}

/**
 * 保存刷新令牌
 * @param {string} token 后端签发的 refreshToken
 * @returns {void}
 * @example setRefreshToken('xxx')
 */
export function setRefreshToken(token) {
  writeEncrypted(REFRESH_TOKEN_KEY, token)
}

/**
 * 清除当前访问令牌、刷新令牌与用户信息
 * @returns {void}
 * @example clearAccessToken()
 */
export function clearAccessToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(REFRESH_TOKEN_KEY)
  localStorage.removeItem(USER_INFO_KEY)
}
