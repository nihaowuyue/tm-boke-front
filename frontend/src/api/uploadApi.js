/**
 * @file 图片上传接口
 * @desc 前端图片类型/大小预校验与本地上传请求
 * @author WorkBuddy
 * @create 2026-12-25
 * @version 1.0.0
 */
import request from './request'

/** 单张图片最大字节数：5MB，与后端限制一致 */
const MAX_IMAGE_SIZE = 5 * 1024 * 1024

/** 允许上传的 MIME 类型 */
const ALLOWED_IMAGE_TYPES = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']

/**
 * 校验图片文件类型与大小
 * @param {File} file 待上传文件
 * @returns {string} 校验失败原因，合法时返回空字符串
 * @example const error = validateImageFile(file); if (error) ElMessage.warning(error)
 */
export function validateImageFile(file) {
  if (!file) return '请选择图片文件'
  if (!ALLOWED_IMAGE_TYPES.includes(file.type)) return '仅支持 jpg、png、gif、webp 格式图片'
  if (file.size > MAX_IMAGE_SIZE) return '图片大小不能超过 5MB'
  return ''
}

/**
 * 上传单张图片到后端本地存储，返回含 url 的响应
 * @param {File} file 图片文件
 * @returns {Promise<Object>} {code,message,data:{url,name,size}}
 * @example uploadImage(file).then((res) => { if (res.code == 1) console.log(res.data.url) })
 */
export function uploadImage(file) {
  const formData = new FormData()
  formData.append('file', file)
  // 不手动设置 Content-Type，由浏览器自动生成 multipart boundary；图片上传超时放宽到 60 秒
  return request.post('/web/upload/image', formData, { timeout: 60000 })
}
