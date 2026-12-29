/**
 * @file 用户状态
 * @desc 登录状态、用户信息、角色判断，accessToken 与 refreshToken 加密持久化到 localStorage
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.1.0
 */
import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'
import { fetchProfile, login as loginApi, logout as logoutApi, register as registerApi } from '@/api/auth'
import {
  clearAccessToken,
  getAccessToken,
  getRefreshToken,
  getSavedUserInfo,
  setAccessToken,
  setRefreshToken,
  setSavedUserInfo
} from '@/utils/token'
import { encryptPassword } from '@/utils/crypto'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(getSavedUserInfo())
  const token = ref(getAccessToken())
  const refreshToken = ref(getRefreshToken())
  /** 本次会话是否已从后端拉取并核实过最新角色，防止本地缓存角色被篡改 */
  const profileVerified = ref(false)
  /** 账号被锁定时保存的响应信息，供登录页弹出联系管理员入口 */
  const lockedInfo = ref(null)

  const isLogin = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')

  /**
   * 将后端返回的令牌与用户信息写入本地状态
   * @param {Object} data 登录或注册成功返回的数据
   * @returns {void}
   * @example saveAuth(res.data)
   */
  function saveAuth(data) {
    token.value = data?.accessToken || ''
    userInfo.value = data?.userInfo || null
    setAccessToken(token.value)
    if (data?.refreshToken) {
      refreshToken.value = data.refreshToken
      setRefreshToken(data.refreshToken)
    }
    setSavedUserInfo(userInfo.value)
  }

  /**
   * 登录并在成功后保存令牌与用户信息，密码经 RSA 加密后传输
   * @param {Object} params 登录参数（明文密码）
   * @returns {Promise<boolean>} 是否登录成功
   * @example userStore.login({ username: 'yourUsername', password: 'yourPassword' }).then(...)
   */
  function login(params) {
    lockedInfo.value = null
    return encryptPassword(params.password)
      .then((cipher) => loginApi({
        username: params.username,
        password: cipher,
        captchaId: params.captchaId,
        captchaCode: params.captchaCode
      }))
      .then((res) => {
        if (res?.code == 423) {
          lockedInfo.value = { username: params.username, message: res.message }
          return false
        }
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
   * 注册并在成功后自动登录，密码经 RSA 加密后传输，可选携带身份证实名信息
   * @param {Object} params 注册参数（用户名、邮箱、明文密码、昵称、realName、idCard、frontImage、backImage、confidence）
   * @returns {Promise<boolean>} 是否注册成功
   * @example userStore.register({ username: 'yourUsername', email: 'you@example.com', password: 'yourPassword', realName: '张三', idCard: '110...', frontImage: '/api/web/uploads/...', backImage: '/api/web/uploads/...' }).then(...)
   */
  function register(params) {
    return encryptPassword(params.password)
      .then((cipher) => registerApi({
        username: params.username,
        email: params.email,
        password: cipher,
        nickname: params.nickname,
        realName: params.realName,
        idCard: params.idCard,
        frontImage: params.frontImage,
        backImage: params.backImage,
        confidence: params.confidence
      }))
      .then((res) => {
        if (res?.code != 1) {
          ElMessage.error(res?.message || res?.msg || '注册失败')
          return false
        }
        saveAuth(res.data)
        profileVerified.value = true
        ElMessage.success('注册成功')
        return true
      })
      .catch((error) => {
        ElMessage.error(error?.message || '注册失败')
        return false
      })
  }

  /**
   * 退出登录并清空本地状态，同时通知后端拉黑访问与刷新令牌
   * @returns {void}
   * @example userStore.logout()
   */
  function logout() {
    const currentAccessToken = token.value
    const currentRefreshToken = refreshToken.value
    token.value = ''
    refreshToken.value = ''
    userInfo.value = null
    profileVerified.value = false
    clearAccessToken()
    if (currentAccessToken || currentRefreshToken) {
      logoutApi(currentRefreshToken, currentAccessToken).catch(() => {})
    }
  }

  /**
   * 清理已失效的本地登录态，由 401 拦截触发
   * @returns {void}
   * @example clearAuth()
   */
  function clearAuth() {
    token.value = ''
    refreshToken.value = ''
    userInfo.value = null
    profileVerified.value = false
    clearAccessToken()
  }

  /**
   * 拉取用户信息，失败时不做状态变更
   * @returns {Promise<boolean>} 是否拉取成功
   * @example userStore.loadProfile().then((ok) => {})
   */
  function loadProfile() {
    return fetchProfile().then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '获取用户信息失败')
        return false
      }
      userInfo.value = res.data || null
      profileVerified.value = true
      setSavedUserInfo(userInfo.value)
      return true
    }).catch(() => false)
  }

  /**
   * 静默向后端核实当前角色与资料，不弹错误提示，用于前台管理入口显隐
   * @returns {Promise<boolean>} 是否核实成功
   * @example userStore.verifyProfile().then((ok) => {})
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

  /** 是否已经由后端核实为管理员，入口显隐与路由守卫统一使用此判断 */
  const verifiedAdmin = computed(() => profileVerified.value && userInfo.value?.role === 'ADMIN')

  return {
    userInfo,
    token,
    refreshToken,
    profileVerified,
    isLogin,
    isAdmin,
    verifiedAdmin,
    lockedInfo,
    login,
    register,
    logout,
    loadProfile,
    verifyProfile,
    clearAuth
  }
})
