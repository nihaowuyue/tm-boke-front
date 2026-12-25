/**
 * @file 后台管理扩展接口
 * @desc 分类标签、独立页面、文章版本回收站、用户审核、敏感词、配置、公告友链、日志看板
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
import request from './request'

// 分类
export function getCategoriesAdmin() { return request.get('/admin/categories') }
export function createCategory(data) { return request.post('/admin/categories', data) }
export function updateCategory(id, data) { return request.put(`/admin/categories/${id}`, data) }
export function deleteCategory(id) { return request.delete(`/admin/categories/${id}`) }

// 标签
export function getTagsAdmin() { return request.get('/admin/tags') }
export function createTag(data) { return request.post('/admin/tags', data) }
export function updateTag(id, data) { return request.put(`/admin/tags/${id}`, data) }
export function deleteTag(id) { return request.delete(`/admin/tags/${id}`) }
export function mergeTag(data) { return request.post('/admin/tags/merge', data) }

// 独立页面
export function getPagesAdmin() { return request.get('/admin/pages') }
export function createPage(data) { return request.post('/admin/pages', data) }
export function updatePage(id, data) { return request.put(`/admin/pages/${id}`, data) }
export function deletePage(id) { return request.delete(`/admin/pages/${id}`) }

// 文章版本与回收站
export function getArticleVersions(id) { return request.get(`/admin/article-versions/${id}`) }
export function saveArticleVersion(id) { return request.post(`/admin/article-versions/${id}`) }
export function rollbackArticle(data) { return request.post('/admin/article-versions/rollback', data) }
export function getArticleTrash() { return request.get('/admin/article-trash') }
export function restoreArticle(id) { return request.put(`/admin/article-trash/${id}/restore`) }
export function purgeArticle(id) { return request.delete(`/admin/article-trash/${id}`) }
export function updateArticleFlags(id, data) { return request.put(`/admin/article-flags/${id}`, data) }
export function exportArticles() { return request.get('/admin/article-export') }
export function importArticles(data) { return request.post('/admin/article-import', data) }

// 展示型内容
export function getContentAdmin(type) { return request.get('/admin/content', { params: { type } }) }
export function createContent(data) { return request.post('/admin/content', data) }
export function updateContent(id, data) { return request.put(`/admin/content/${id}`, data) }
export function deleteContent(id) { return request.delete(`/admin/content/${id}`) }

// 用户与审核
export function getUsersAdmin() { return request.get('/admin/users') }
export function updateUserStatus(id, status) { return request.put(`/admin/users/${id}/status`, { status }) }
export function resetUserPassword(id, password) { return request.put(`/admin/users/${id}/password`, { password }) }
export function getIdentityAudits() { return request.get('/admin/identity-audits') }
export function auditIdentity(id, data) { return request.put(`/admin/identity-audits/${id}`, data) }
export function getIdentityDetail(id) { return request.get(`/admin/identity-audits/${id}/detail`) }
export function replyComment(id, content) { return request.post(`/admin/comments/${id}/reply`, { content }) }

// 敏感词
export function getSensitiveWords() { return request.get('/admin/sensitive-words') }
export function createSensitiveWord(data) { return request.post('/admin/sensitive-words', data) }
export function importSensitiveWords(text) { return request.post('/admin/sensitive-words/import', { text }) }
export function deleteSensitiveWord(id) { return request.delete(`/admin/sensitive-words/${id}`) }

// 留言审核
export function getGuestbookAdmin() { return request.get('/admin/guestbook') }
export function auditGuestbook(id, status) { return request.put(`/admin/guestbook/${id}/audit`, { status }) }

// 站点配置
export function getConfigsAdmin() { return request.get('/admin/configs') }
export function saveConfigs(data) { return request.put('/admin/configs', data) }

// 公告
export function getAnnouncementsAdmin() { return request.get('/admin/announcements') }
export function createAnnouncement(data) { return request.post('/admin/announcements', data) }
export function updateAnnouncement(id, data) { return request.put(`/admin/announcements/${id}`, data) }
export function deleteAnnouncement(id) { return request.delete(`/admin/announcements/${id}`) }

// 账号解锁申请
export function getUnlockRequests() { return request.get('/admin/unlock-requests') }
export function unlockUser(id) { return request.put(`/admin/users/${id}/unlock`) }

// 友链
export function getLinksAdmin() { return request.get('/admin/links') }
export function createLink(data) { return request.post('/admin/links', data) }
export function updateLink(id, data) { return request.put(`/admin/links/${id}`, data) }
export function deleteLink(id) { return request.delete(`/admin/links/${id}`) }

// 日志、看板、运维
export function getLogs(type) { return request.get('/admin/logs', { params: { type } }) }
export function getDashboard() { return request.get('/admin/dashboard') }
export function getHealth() { return request.get('/admin/health') }
export function getBackupInfo() { return request.get('/admin/backup-info') }
export function getServerMonitor() { return request.get('/admin/monitor') }
export function getLoginLocations() { return request.get('/admin/login-locations') }
export function getOverloadStatus() { return request.get('/admin/overload/status') }
export function resetOverload() { return request.post('/admin/overload/reset') }
