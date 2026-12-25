/**
 * @file 用户状态
 * @desc 登录状态、用户信息、角色判断，token 与用户信息加密持久化到 localStorage
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { ElMessage } from 'element-plus'
import { fetchProfile, login as loginApi, logout as logoutApi, register as registerApi } from '@/api/auth'
import { clearAccessToken, getAccessToken, getSavedUserInfo, setAccessToken, setSavedUserInfo } from '@/utils/token'
import { encryptPassword } from '@/utils/crypto'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(getSavedUserInfo())
  const token = ref(getAccessToken())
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
    setSavedUserInfo(userInfo.value)
  }

  /**
   * 登录并在成功后保存令牌与用户信息，密码经 RSA 加密后传输
   * @param {Object} params 登录参数（明文密码）
   * @returns {Promise<boolean>} 是否登录成功
   * @example await userStore.login({ username: 'yourUsername', password: 'yourPassword' })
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
        return true
      })
      .catch((error) => {
        ElMessage.error(error?.message || '登录失败')
        return false
      })
  }

  /**
   * 注册并在成功后自动登录，密码经 RSA 加密后传输
   * @param {Object} params 注册参数（用户名、邮箱、明文密码、昵称）
   * @returns {Promise<boolean>} 是否注册成功
   * @example await userStore.register({ username: 'yourUsername', email: 'you@example.com', password: 'yourPassword' })
   */
  function register(params) {
    return encryptPassword(params.password)
      .then((cipher) => registerApi({
        username: params.username,
        email: params.email,
        password: cipher,
        nickname: params.nickname
      }))
      .then((res) => {
        if (res?.code != 1) {
          ElMessage.error(res?.message || res?.msg || '注册失败')
          return false
        }
        saveAuth(res.data)
        ElMessage.success('注册成功')
        return true
      })
      .catch((error) => {
        ElMessage.error(error?.message || '注册失败')
        return false
      })
  }

  /**
   * 退出登录并清空本地状态
   * @returns {void}
   * @example userStore.logout()
   */
  function logout() {
    logoutApi().catch(() => {})
    token.value = ''
    userInfo.value = null
    clearAccessToken()
  }

  /**
   * 清理已失效的本地登录态，由 401 拦截触发
   * @returns {void}
   * @example clearAuth()
   */
  function clearAuth() {
    token.value = ''
    userInfo.value = null
    clearAccessToken()
  }

  /**
   * 拉取用户信息，失败时不做状态变更
   * @returns {Promise<boolean>} 是否拉取成功
   * @example await userStore.loadProfile()
   */
  function loadProfile() {
    return fetchProfile().then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '获取用户信息失败')
        return false
      }
      userInfo.value = res.data || null
      setSavedUserInfo(userInfo.value)
      return true
    }).catch(() => false)
  }

  return { userInfo, token, isLogin, isAdmin, lockedInfo, login, register, logout, loadProfile, clearAuth }
})
