/**
 * @file 用户状态
 * @desc 小程序登录态、用户信息与后端核实的 ADMIN 角色
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { reactive } from 'vue'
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

export const userStore = reactive({
  token: getAccessToken(),
  refreshToken: getRefreshToken(),
  userInfo: getSavedUserInfo(),
  profileVerified: false,

  get isLogin() {
    return Boolean(this.token)
  },

  get isAdmin() {
    return String(this.userInfo?.role || '') === 'ADMIN'
  },

  get verifiedAdmin() {
    return this.profileVerified && this.isAdmin
  },

  saveAuth(data) {
    this.token = data?.accessToken || ''
    this.refreshToken = data?.refreshToken || ''
    this.userInfo = data?.userInfo || null
    this.profileVerified = true
    setAccessToken(this.token)
    setRefreshToken(this.refreshToken)
    setSavedUserInfo(this.userInfo)
  },

  login(params) {
    return encryptPassword(params.password)
      .then((cipher) => doLogin({
        username: params.username,
        password: cipher,
        captchaId: params.captchaId,
        captchaCode: params.captchaCode
      }))
      .then((res) => {
        if (res?.code != 1) {
          uni.showToast({ title: res?.message || res?.msg || '登录失败', icon: 'none' })
          return false
        }
        this.saveAuth(res.data)
        return true
      })
      .catch((error) => {
        uni.showToast({ title: error?.message || '登录失败', icon: 'none' })
        return false
      })
  },

  register(params) {
    return encryptPassword(params.password)
      .then((cipher) => doRegister({ ...params, password: cipher }))
      .then((res) => {
        if (res?.code != 1) {
          uni.showToast({ title: res?.message || res?.msg || '注册失败', icon: 'none' })
          return false
        }
        this.saveAuth(res.data)
        return true
      })
      .catch((error) => {
        uni.showToast({ title: error?.message || '注册失败', icon: 'none' })
        return false
      })
  },

  loadProfile() {
    return fetchProfile().then((res) => {
      if (res?.code != 1) return false
      this.userInfo = res.data || null
      this.profileVerified = true
      setSavedUserInfo(this.userInfo)
      return true
    }).catch(() => false)
  },

  verifyProfile() {
    return fetchProfile().then((res) => {
      if (res?.code != 1) return false
      this.userInfo = res.data || null
      this.profileVerified = true
      setSavedUserInfo(this.userInfo)
      return true
    }).catch(() => false)
  },

  logout() {
    return doLogout(this.refreshToken, this.token).catch(() => {}).finally(() => {
      this.clearAuth()
    })
  },

  clearAuth() {
    this.token = ''
    this.refreshToken = ''
    this.userInfo = null
    this.profileVerified = false
    clearAccessToken()
  }
})
