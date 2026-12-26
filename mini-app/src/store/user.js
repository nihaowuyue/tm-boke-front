/**
 * @file 用户状态
 * @desc 维护登录态、个人信息与后端核实的 ADMIN 角色
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchProfile, login as doLogin, logout as doLogout, register as doRegister } from '@/api'
import {
  getAccessToken,
  getRefreshToken,
  getSavedUserInfo,
  setAccessToken,
  setRefreshToken,
  setSavedUserInfo,
  clearAccessToken
} from '@/utils/token'
import { encryptPassword } from '@/utils/crypto'

export const useUserStore = defineStore('user', () => {
  const token = ref(getAccessToken())
  const refreshToken = ref(getRefreshToken())
  const userInfo = ref(getSavedUserInfo())
  const profileVerified = ref(false)

  const isLogin = computed(() => Boolean(token.value))
  const isAdmin = computed(() => String(userInfo.value?.role || '') === 'ADMIN')
  const verifiedAdmin = computed(() => profileVerified.value && isAdmin.value)

  /**
   * 保存登录或注册返回的令牌与用户信息
   * @param {Object} data 后端认证数据
   * @returns {void}
   */
  function saveAuth(data) {
    token.value = data?.accessToken || ''
    refreshToken.value = data?.refreshToken || ''
    userInfo.value = data?.userInfo || null
    setAccessToken(token.value)
    setRefreshToken(refreshToken.value)
    setSavedUserInfo(userInfo.value)
  }

  /**
   * 登录（密码 RSA 加密后提交）
   * @param {Object} params 登录参数（明文密码）
   * @returns {Promise<boolean>} 是否成功
   */
  function login(params) {
    return encryptPassword(params.password)
      .then((cipher) => doLogin({
        username: params.username,
        password: cipher,
        captchaId: params.captchaId,
        captchaCode: params.captchaCode
      }))
      .then((res) => {
        if (res?.code != 1) {
          ElMessage.error(res?.message || res?.msg || '登录失败')
          return false
        }
        saveAuth(res.data)
        profileVerified.value = true
        return true
      })
      .catch((error) => {
        ElMessage.error(error?.message || '登录失败')
        return false
      })
  }

  /**
   * 注册（密码 RSA 加密后提交）
   * @param {Object} params 注册参数（明文密码）
   * @returns {Promise<boolean>} 是否成功
   */
  function register(params) {
    return encryptPassword(params.password)
      .then((cipher) => doRegister({ ...params, password: cipher }))
      .then((res) => {
        if (res?.code != 1) {
          ElMessage.error(res?.message || res?.msg || '注册失败')
          return false
        }
        saveAuth(res.data)
        profileVerified.value = true
        return true
      })
      .catch((error) => {
        ElMessage.error(error?.message || '注册失败')
        return false
      })
  }

  /**
   * 拉取后端用户信息
   * @returns {Promise<boolean>} 是否成功
   */
  function loadProfile() {
    return fetchProfile().then((res) => {
      if (res?.code != 1) return false
      userInfo.value = res.data || null
      profileVerified.value = true
      setSavedUserInfo(userInfo.value)
      return true
    }).catch(() => false)
  }

  /**
   * 静默核实后端角色，不弹错误提示
   * @returns {Promise<boolean>} 是否成功
   */
  function verifyProfile() {
    return fetchProfile().then((res) => {
      if (res?.code != 1) return false
      userInfo.value = res.data || null
      profileVerified.value = true
      setSavedUserInfo(userInfo.value)
      return true
    }).catch(() => false)
  }

  /**
   * 退出登录并清理令牌
   * @returns {Promise<void>}
   */
  function logout() {
    const rt = refreshToken.value
    const at = token.value
    return doLogout(rt, at).catch(() => {}).finally(() => {
      clearAuth()
    })
  }

  /**
   * 仅清理本地登录态
   * @returns {void}
   */
  function clearAuth() {
    token.value = ''
    refreshToken.value = ''
    userInfo.value = null
    profileVerified.value = false
    clearAccessToken()
  }

  return {
    token,
    refreshToken,
    userInfo,
    profileVerified,
    isLogin,
    isAdmin,
    verifiedAdmin,
    login,
    register,
    loadProfile,
    verifyProfile,
    logout,
    clearAuth
  }
})
