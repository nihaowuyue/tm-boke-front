<template>
  <div class="upload-field" :class="`upload-field--${shape}`">
    <input ref="fileRef" type="file" accept="image/jpeg,image/png,image/gif,image/webp" class="upload-input" @change="onFileChange" />
    <div class="upload-preview" :class="{ 'upload-preview--empty': !modelValue }" @click="pickFile">
      <img v-if="modelValue" :src="modelValue" alt="已上传图片" @error="onImageError" />
      <div v-else class="upload-placeholder">
        <span class="upload-plus">+</span>
        <span class="upload-text">{{ uploadText }}</span>
      </div>
      <div v-if="uploading" class="upload-mask">上传中...</div>
    </div>
    <div class="upload-actions">
      <button type="button" class="upload-btn" @click="pickFile">{{ modelValue ? '更换图片' : '选择图片' }}</button>
      <button v-if="modelValue" type="button" class="upload-btn upload-btn--danger" @click="$emit('update:modelValue', '')">移除</button>
      <span class="upload-tip">jpg / png / gif / webp · ≤ 5MB</span>
    </div>
    <p v-if="errorText" class="upload-error">{{ errorText }}</p>
  </div>
</template>

<script setup>
/**
 * @file 图片上传字段
 * @desc 直接上传本地图片并回填服务器地址，不提供手填 URL 输入框
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage, validateImageFile } from '@/api'

const props = defineProps({
  modelValue: { type: String, default: '' },
  shape: { type: String, default: 'cover' },
  uploadText: { type: String, default: '点击上传图片' }
})

const emit = defineEmits(['update:modelValue'])
const fileRef = ref(null)
const uploading = ref(false)
const errorText = ref('')

/**
 * 触发文件选择
 * @returns {void}
 */
function pickFile() {
  fileRef.value?.click()
}

/**
 * 选择文件后校验并上传
 * @param {Event} event change 事件
 * @returns {void}
 */
function onFileChange(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return
  const reason = validateImageFile(file)
  if (reason) {
    errorText.value = reason
    ElMessage.warning(reason)
    return
  }
  errorText.value = ''
  uploading.value = true
  uploadImage(file).then((res) => {
    if (res?.code != 1) {
      errorText.value = res?.message || res?.msg || '图片上传失败'
      ElMessage.error(errorText.value)
      return
    }
    emit('update:modelValue', res.data?.url || '')
    ElMessage.success('图片上传成功')
  }).catch(() => {
    errorText.value = '图片上传失败，请稍后重试'
    ElMessage.error(errorText.value)
  }).finally(() => {
    uploading.value = false
  })
}

/**
 * 图片地址加载失败提示
 * @returns {void}
 */
function onImageError() {
  errorText.value = '图片加载失败，请重新上传'
}
</script>

<style scoped lang="scss">
.upload-field {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.upload-input {
  display: none;
}

.upload-preview {
  position: relative;
  width: 100%;
  height: 140px;
  border-radius: 14px;
  border: 1px dashed var(--ma-border-strong);
  background: rgba(13, 18, 40, 0.7);
  overflow: hidden;
  cursor: pointer;
}

.upload-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: var(--ma-text-muted);
}

.upload-plus {
  font-size: 28px;
  color: var(--ma-primary);
}

.upload-text {
  font-size: 12px;
}

.upload-mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(6, 9, 22, 0.72);
  color: #fff;
  font-size: 13px;
}

.upload-field--circle .upload-preview,
.upload-field--avatar .upload-preview {
  width: 92px;
  height: 92px;
  border-radius: 50%;
  flex: none;
}

.upload-field--idcard .upload-preview {
  height: 108px;
}

.upload-actions {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: 8px;
}

.upload-btn {
  height: 30px;
  padding: 0 12px;
  border-radius: 10px;
  border: 1px solid var(--ma-border-strong);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 12px;
  cursor: pointer;
}

.upload-btn--danger {
  color: #ff8ea8;
  border-color: rgba(255, 110, 150, 0.35);
}

.upload-tip {
  font-size: 10px;
  color: var(--ma-text-muted);
}

.upload-error {
  font-size: 11px;
  color: #ff8ea8;
}
</style>
