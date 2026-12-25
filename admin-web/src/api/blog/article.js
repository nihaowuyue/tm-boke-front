/**
 * @file 博客文章与图片上传接口
 * @desc 对应若依后端 /blog/article 与 /blog/upload 接口，分页参数使用 pageNum/pageSize，成功返回由若依拦截器统一判定
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import request from '@/utils/request'

/**
 * 查询文章分页列表
 * @param {object} params 含 pageNum、pageSize、keyword、status、categoryId
 * @returns {Promise} rows 与 total 响应
 * @example getArticleList({ pageNum: 1, pageSize: 10 })
 */
export function getArticleList(params) {
  return request.get('/blog/article/list', { params })
}

/**
 * 查询回收站（下线文章）分页列表
 * @param {object} params 含 pageNum、pageSize、keyword
 * @returns {Promise} rows 与 total 响应
 */
export function getTrashList(params) {
  return request.get('/blog/article/trash/list', { params })
}

/**
 * 查询文章详情
 * @param {number|string} id 文章 ID
 * @returns {Promise} data 为文章详情（含 tagNames）
 */
export function getArticleDetail(id) {
  return request.get(`/blog/article/${id}`)
}

/**
 * 新建文章
 * @param {object} data 文章字段
 * @returns {Promise} data 为新文章 ID
 */
export function addArticle(data) {
  return request.post('/blog/article', data)
}

/**
 * 修改文章
 * @param {number|string} id 文章 ID
 * @param {object} data 文章字段
 * @returns {Promise} 操作结果
 */
export function updateArticle(id, data) {
  return request.put(`/blog/article/${id}`, data)
}

/**
 * 修改文章状态（0草稿 1发布 2下线移入回收站）
 * @param {number|string} id 文章 ID
 * @param {number} status 目标状态
 * @returns {Promise} 操作结果
 */
export function updateArticleStatus(id, status) {
  return request.put(`/blog/article/${id}/status`, { status })
}

/**
 * 修改置顶/推荐/允许评论开关
 * @param {number|string} id 文章 ID
 * @param {object} data 含 isTop、isRecommend、allowComment
 * @returns {Promise} 操作结果
 */
export function updateArticleFlags(id, data) {
  return request.put(`/blog/article/${id}/flags`, data)
}

/**
 * 从回收站恢复发布文章
 * @param {number|string} id 文章 ID
 * @returns {Promise} 操作结果
 */
export function restoreTrashArticle(id) {
  return request.put(`/blog/article/trash/${id}/restore`)
}

/**
 * 彻底删除回收站文章
 * @param {number|string} id 文章 ID
 * @returns {Promise} 操作结果
 */
export function purgeTrashArticle(id) {
  return request.delete(`/blog/article/trash/${id}`)
}

/**
 * 导出全部文章 JSON 数组
 * @returns {Promise} data 为文章数组
 */
export function exportArticles() {
  return request.get('/blog/article/export')
}

/**
 * 批量导入文章 JSON 数组
 * @param {Array<object>} items 文章数组
 * @returns {Promise} data 为成功导入条数
 */
export function importArticles(items) {
  return request.post('/blog/article/import', items)
}

/**
 * 查询文章版本历史
 * @param {number|string} id 文章 ID
 * @returns {Promise} data 为版本列表
 */
export function getArticleVersions(id) {
  return request.get(`/blog/article/${id}/versions`)
}

/**
 * 保存当前已入库的文章版本快照
 * @param {number|string} id 文章 ID
 * @returns {Promise} data 为新版本 ID
 */
export function saveArticleVersion(id) {
  return request.post(`/blog/article/${id}/versions`)
}

/**
 * 回滚文章到指定版本
 * @param {number|string} versionId 版本记录 ID
 * @returns {Promise} 操作结果
 */
export function rollbackArticleVersion(versionId) {
  return request.post('/blog/article/versions/rollback', { versionId })
}

/**
 * 上传博客图片（落盘到门户同一上传目录）
 * @param {File} file 图片文件
 * @returns {Promise} data 为 { url, fileName, size }
 */
export function uploadBlogImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/blog/upload/image',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data', repeatSubmit: false },
    timeout: 60000
  })
}

/**
 * 校验图片文件扩展名与 5MB 大小（前端预校验）
 * @param {File} file 待上传文件
 * @returns {string} 校验通过返回空字符串，失败返回错误文案
 * @example validateBlogImage(file) // ''
 */
export function validateBlogImage(file) {
  const allowTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!file) {
    return '请选择图片'
  }
  if (!allowTypes.includes(file.type)) {
    return '仅支持 JPG、PNG、GIF、WEBP 格式图片'
  }
  if (file.size > 5 * 1024 * 1024) {
    return '单张图片不能超过 5MB'
  }
  return ''
}
