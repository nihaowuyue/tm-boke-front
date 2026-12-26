/**
 * @file 后端接口聚合
 * @desc 与门户共用同一套 /api 后端，集中声明移动端所需全部接口
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import request from './request'

/** 获取站点配置 */
export function getSiteConfigs() {
  return request.get('/web/configs')
}

/** 获取公告 */
export function getAnnouncements() {
  return request.get('/web/announcements')
}

/** 获取公开热搜榜 */
export function getHotSearch() {
  return request.get('/web/hot-search')
}

/** 获取独立页面 */
export function getPageBySlug(slug) {
  return request.get(`/web/pages/${slug}`)
}

/** 获取友链 */
export function getWebLinks() {
  return request.get('/web/links')
}

/** 提交友链申请 */
export function applyLink(data) {
  return request.post('/web/links', data)
}

/** 获取展示型内容（moment/gallery/collection/project） */
export function getContent(type) {
  return request.get('/web/content', { params: { type } })
}

/** 获取文章列表 */
export function getArticleList(params) {
  return request.get('/web/articles', { params })
}

/** 获取文章详情 */
export function getArticleDetail(id) {
  return request.get(`/web/articles/${id}`)
}

/** 获取上下篇 */
export function getArticleNeighbors(id) {
  return request.get(`/web/articles/${id}/neighbors`)
}

/** 获取相关推荐 */
export function getRelatedArticles(id) {
  return request.get(`/web/articles/${id}/related`)
}

/** 搜索文章 */
export function searchArticles(params) {
  return request.get('/web/search', { params })
}

/** 获取归档 */
export function getArchiveList() {
  return request.get('/web/archive')
}

/** 获取分类 */
export function getCategories() {
  return request.get('/web/categories')
}

/** 获取标签 */
export function getTags() {
  return request.get('/web/tags')
}

/** 上报阅读 */
export function reportView(id) {
  return request.post(`/web/articles/${id}/view`)
}

/** 查询是否已点赞 */
export function getLiked(id) {
  return request.get(`/web/articles/${id}/liked`)
}

/** 点赞文章 */
export function likeArticle(id) {
  return request.post(`/web/articles/${id}/like`)
}

/** 取消点赞 */
export function unlikeArticle(id) {
  return request.delete(`/web/articles/${id}/like`)
}

/** 收藏文章 */
export function favoriteArticle(id) {
  return request.post(`/web/articles/${id}/favorite`)
}

/** 取消收藏 */
export function unfavoriteArticle(id) {
  return request.delete(`/web/articles/${id}/favorite`)
}

/** 我的收藏 */
export function getFavorites() {
  return request.get('/web/favorites')
}

/** 文章评论 */
export function getComments(articleId) {
  return request.get('/web/comments', { params: { articleId } })
}

/** 发表评论 */
export function createComment(data) {
  return request.post('/web/comments', data)
}

/** 删除我的评论 */
export function deleteMyComment(id) {
  return request.delete(`/web/my-comments/${id}`)
}

/** 我的评论列表 */
export function getMyComments() {
  return request.get('/web/my-comments')
}

/** 获取留言 */
export function getGuestbook() {
  return request.get('/web/guestbook')
}

/** 提交留言 */
export function addGuestbook(data) {
  return request.post('/web/guestbook', data)
}

/** 获取 RSA 公钥 */
export function fetchPublicKey() {
  return request.get('/web/auth/public-key')
}

/** 获取图形验证码 */
export function fetchCaptcha() {
  return request.get('/web/auth/captcha')
}

/** 登录 */
export function login(params) {
  return request.post('/web/auth/login', params)
}

/** 注册 */
export function register(params) {
  return request.post('/web/auth/register', params)
}

/** 退出登录 */
export function logout(refreshTokenValue, accessTokenValue) {
  const headers = accessTokenValue ? { Authorization: `Bearer ${accessTokenValue}` } : {}
  return request.post('/web/auth/logout', refreshTokenValue ? { refreshToken: refreshTokenValue } : {}, { headers })
}

/** 获取当前用户信息 */
export function fetchProfile() {
  return request.get('/web/auth/profile')
}

/** 更新个人资料 */
export function updateProfile(data) {
  return request.put('/web/profile', data)
}

/** 修改密码 */
export function changePassword(data) {
  return request.put('/web/password', data)
}

/** 找回密码 */
export function forgotPassword(data) {
  return request.post('/web/forgot-password', data)
}

/** 申请解锁 */
export function requestUnlock(params) {
  return request.post('/web/auth/unlock-request', params)
}

/** 账号注销 */
export function deleteAccount() {
  return request.post('/web/delete-account')
}

/** 实名状态 */
export function getIdentity() {
  return request.get('/web/identity')
}

/** 提交实名 */
export function submitIdentity(data) {
  return request.post('/web/identity', data)
}

/** 会话列表 */
export function getSessions() {
  return request.get('/web/sessions')
}

/** 下线会话 */
export function deleteSession(id) {
  return request.delete(`/web/sessions/${id}`)
}

/** 订阅邮件 */
export function subscribe(email) {
  return request.post('/web/subscribe', { email })
}

/** 退订邮件 */
export function unsubscribe(email) {
  return request.post('/web/unsubscribe', { email })
}

/** 校验图片 */
export function validateImageFile(file) {
  const maxSize = 5 * 1024 * 1024
  const allowed = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!file) return '请选择图片文件'
  if (!allowed.includes(file.type)) return '仅支持 jpg、png、gif、webp 格式图片'
  if (file.size > maxSize) return '图片大小不能超过 5MB'
  return ''
}

/** 上传图片 */
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/web/upload/image', formData, { timeout: 60000 })
}
