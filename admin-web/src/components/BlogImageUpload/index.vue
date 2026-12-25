<template>
  <div class="blog-image-upload" :class="[`blog-image-upload--${shape}`]">
    <div class="upload-dropzone" :class="{ 'is-dragging': dragging }" @click="triggerSelect"
      @dragover.prevent="dragging = true" @dragleave="dragging = false" @drop.prevent="handleDrop">
      <img v-if="modelValue && !loadError" :src="modelValue" :alt="label" class="upload-preview" @error="loadError = true" />
      <div v-else class="upload-placeholder">
        <span class="placeholder-icon">✧</span>
        <span class="placeholder-title">{{ uploading ? '正在上传...' : `点击或拖拽上传${label}` }}</span>
        <span class="placeholder-tip">JPG / PNG / GIF / WEBP · 最大 5MB</span>
      </div>
      <div v-if="uploading" class="upload-mask">上传中...</div>
    </div>
    <div v-if="modelValue" class="upload-actions">
      <el-button link type="primary" icon="Upload" :loading="uploading" :disabled="!hasPerm" @click.stop="triggerSelect">更换图片</el-button>
      <el-button link type="danger" icon="Delete" @click.stop="clearImage">移除</el-button>
    </div>
    <input ref="inputRef" type="file" accept="image/jpeg,image/png,image/gif,image/webp" class="hidden-input" @change="handleFileChange" />
  </div>
</template>

<script setup name="BlogImageUpload">
/**
 * @file 博客后台通用图片上传组件
 * @desc 点击或拖拽上传本地图片，自动校验并写入 /blog/upload/image，v-model 回填地址，无需手填 URL
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref, watch } from 'vue'
import { uploadBlogImage, validateBlogImage } from '@/api/blog/article'

const props = defineProps({
  modelValue: { type: String, default: '' },
  label: { type: String, default: '图片' },
  shape: { type: String, default: 'cover' },
  hasPerm: { type: Boolean, default: true }
})
const emit = defineEmits(['update:modelValue'])

const { proxy } = getCurrentInstance()
const inputRef = ref(null)
const uploading = ref(false)
const dragging = ref(false)
const loadError = ref(false)

watch(() => props.modelValue, () => { loadError.value = false })

function triggerSelect() {
  if (uploading.value || !props.hasPerm) return
  inputRef.value?.click()
}

function uploadFile(file) {
  if (!file) return
  const errorMsg = validateBlogImage(file)
  if (errorMsg) {
    proxy.$modal.msgError(errorMsg)
    return
  }
  uploading.value = true
  uploadBlogImage(file).then((res) => {
    const url = res.data?.url || ''
    if (!url) {
      proxy.$modal.msgError('图片上传失败，未返回地址')
      return
    }
    loadError.value = false
    emit('update:modelValue', url)
    proxy.$modal.msgSuccess(`${props.label}上传成功`)
  }).catch(() => {
    proxy.$modal.msgError('图片上传失败')
  }).finally(() => {
    uploading.value = false
    if (inputRef.value) inputRef.value.value = ''
  })
}

function handleFileChange(event) {
  uploadFile(event.target.files?.[0])
}

function handleDrop(event) {
  dragging.value = false
  if (!props.hasPerm) {
    proxy.$modal.msgWarning('当前账号无图片上传权限')
    return
  }
  uploadFile(event.dataTransfer?.files?.[0])
}

function clearImage() {
  emit('update:modelValue', '')
}
</script>

<style lang="scss" scoped>
.blog-image-upload {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
  max-width: 420px;
}

.upload-dropzone {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 128px;
  border-radius: 8px;
  border: 1.5px dashed #dcdfe6;
  background: #f8f9fc;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s;

  &:hover,
  &.is-dragging {
    border-color: #409eff;
    background: #ecf5ff;
  }
}

.upload-preview {
  display: block;
  width: 100%;
  height: 100%;
  max-height: 220px;
  object-fit: cover;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 16px 10px;
  text-align: center;
}

.placeholder-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: linear-gradient(120deg, #409eff, #9b59f6);
  color: #fff;
  font-size: 18px;
}

.placeholder-title {
  font-size: 13px;
  font-weight: 600;
  color: #303133;
}

.placeholder-tip {
  font-size: 11px;
  color: #909399;
}

.upload-mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  font-size: 13px;
}

.upload-actions {
  display: flex;
  gap: 8px;
}

.hidden-input {
  display: none;
}

.blog-image-upload--circle {
  max-width: 160px;

  .upload-dropzone {
    width: 128px;
    height: 128px;
    min-height: 0;
    border-radius: 50%;
  }

  .upload-preview {
    max-height: none;
    border-radius: 50%;
  }

  .placeholder {
    padding: 8px;
  }

  .placeholder-icon {
    width: 28px;
    height: 28px;
    font-size: 15px;
  }

  .placeholder-title {
    font-size: 11px;
  }

  .placeholder-tip {
    display: none;
  }
}
</style>
