/**
 * @file 账号认证相关接口
 * @desc 公钥、图形验证码、密文登录、解锁申请、注册、退出、令牌刷新、个人信息接口
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import request from './request'

/**
 * 获取 RSA 公钥，用于加密登录与注册密码
 * @returns {Promise<Object>} {code,message,data:{publicKey}}
 * @example fetchPublicKey()
 */
export function fetchPublicKey() {
  return request.get('/web/auth/public-key')
}

/**
 * 获取图形验证码
 * @returns {Promise<Object>} {code,message,data:{captchaId,image}}
 * @example fetchCaptcha()
 */
export function fetchCaptcha() {
  return request.get('/web/auth/captcha')
}

/**
 * 用户登录，密码须为 RSA 密文，需携带图形验证码
 * @param {Object} params 登录参数（用户名/邮箱、密文密码、captchaId、captchaCode）
 * @returns {Promise<Object>} {code,message,data}
 * @example login({ username: 'yourUsername', password: 'RSA密文', captchaId, captchaCode })
 */
export function login(params) {
  return request.post('/web/auth/login', params)
}

/**
 * 提交账号解锁申请，后端发邮件通知管理员
 * @param {Object} params 含 username、可选 email
 * @returns {Promise<Object>} {code,message,data}
 * @example requestUnlock({ username: 'wmh', email: 'a@b.com' })
 */
export function requestUnlock(params) {
  return request.post('/web/auth/unlock-request', params)
}

/**
 * 用户注册，密码须为 RSA 密文，可选携带经前端识别核对的身份证实名信息
 * @param {Object} params 注册参数（用户名、邮箱、密文密码、昵称、realName、idCard、frontImage、backImage、confidence）
 * @returns {Promise<Object>} {code,message,data}
 * @example register({ username: 'yourUsername', email: 'you@example.com', password: 'RSA密文', realName: '张三', idCard: '110...', frontImage: '/api/web/uploads/...', backImage: '/api/web/uploads/...', confidence: 85 })
 */
export function register(params) {
  return request.post('/web/auth/register', params)
}

/**
 * 退出登录，传入当前 accessToken 与 refreshToken 供后端一并加入黑名单
 * @param {string} [refreshTokenValue] 当前刷新令牌
 * @param {string} [accessTokenValue] 当前访问令牌
 * @returns {Promise<Object>} {code,message,data}
 * @example logout(refreshTokenValue, accessTokenValue)
 */
export function logout(refreshTokenValue, accessTokenValue) {
  const headers = accessTokenValue ? { Authorization: `Bearer ${accessTokenValue}` } : {}
  return request.post('/web/auth/logout', refreshTokenValue ? { refreshToken: refreshTokenValue } : {}, { headers })
}

/**
 * 刷新访问令牌
 * @param {string} refreshToken 刷新令牌
 * @returns {Promise<Object>} {code,message,data}
 * @example refreshToken('xxx')
 */
export function refreshToken(refreshToken) {
  return request.post('/web/auth/refresh', { refreshToken })
}

/**
 * 获取当前登录用户信息
 * @returns {Promise<Object>} {code,message,data}
 * @example fetchProfile()
 */
export function fetchProfile() {
  return request.get('/web/auth/profile')
}
