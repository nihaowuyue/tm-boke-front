/**
 * @file 前台门户扩展接口
 * @desc 站点配置、公告、友链、展示型内容、点赞收藏、留言、阅读上报
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
import request from './request'

/** 获取站点配置键值表 */
export function getSiteConfigs() {
  return request.get('/web/configs')
}

/** 获取公开热搜榜单前20排行（每3小时更新） */
export function getHotSearch() {
  return request.get('/web/hot-search')
}

/** 按标识查询独立页面 */
export function getPageBySlug(slug) {
  return request.get(`/web/pages/${slug}`)
}

/** 查询生效公告 */
export function getAnnouncements() {
  return request.get('/web/announcements')
}

/** 查询已通过友链 */
export function getWebLinks() {
  return request.get('/web/links')
}

/** 提交友链申请 */
export function applyLink(data) {
  return request.post('/web/links', data)
}

/** 查询展示型内容（moment/gallery/collection/project） */
export function getContent(type) {
  return request.get('/web/content', { params: { type } })
}

/** 查询文章是否已点赞 */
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

/** 查询我的收藏 */
export function getFavorites() {
  return request.get('/web/favorites')
}

/** 阅读统计上报 */
export function reportView(id) {
  return request.post(`/web/articles/${id}/view`)
}

/** 查询留言板 */
export function getGuestbook() {
  return request.get('/web/guestbook')
}

/** 提交留言 */
export function addGuestbook(data) {
  return request.post('/web/guestbook', data)
}
