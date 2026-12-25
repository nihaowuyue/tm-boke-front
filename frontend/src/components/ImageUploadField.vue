<template>
  <div class="image-field" :class="[`image-field--${shape}`, { 'image-field--filled': !!modelValue }]">
    <div class="dropzone" :class="{ 'dropzone--dragging': dragging }" @click="triggerSelect"
      @dragover.prevent="dragging = true" @dragleave="dragging = false" @drop.prevent="handleDrop">
      <img v-if="modelValue && !loadError" class="preview-img" :src="modelValue" :alt="label" @error="loadError = true" />
      <div v-else class="placeholder">
        <span class="placeholder-icon">✧</span>
        <span class="placeholder-title">{{ uploading ? '正在上传...' : `点击或拖拽上传${label}` }}</span>
        <span class="placeholder-tip">{{ tip }}</span>
      </div>
      <div v-if="uploading" class="upload-mask">上传中...</div>
    </div>
    <div v-if="modelValue" class="field-actions">
      <el-button text type="primary" :loading="uploading" @click.stop="triggerSelect">更换图片</el-button>
      <el-button text type="danger" @click.stop="clearImage">移除</el-button>
    </div>
    <input ref="inputRef" type="file" accept="image/jpeg,image/png,image/gif,image/webp" class="hidden-input" @change="handleFileChange" />
  </div>
</template>

<script setup>
/**
 * @file 通用图片上传字段
 * @desc 点击或拖拽上传本地图片，自动校验并调用 /web/upload/image，v-model 回填服务器地址，无需手填 URL
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage, validateImageFile } from '@/api/uploadApi'

const props = defineProps({
  modelValue: { type: String, default: '' },
  label: { type: String, default: '图片' },
  tip: { type: String, default: 'jpg / png / gif / webp · 最大 5MB' },
  shape: { type: String, default: 'cover' }
})
const emit = defineEmits(['update:modelValue', 'uploaded'])

const inputRef = ref(null)
const uploading = ref(false)
const dragging = ref(false)
const loadError = ref(false)

watch(() => props.modelValue, () => { loadError.value = false })

/** 触发文件选择 */
function triggerSelect() {
  if (uploading.value) return
  inputRef.value?.click()
}

/** 上传选中或拖入的图片 */
function uploadFile(file) {
  if (!file) return
  const invalidReason = validateImageFile(file)
  if (invalidReason) {
    ElMessage.warning(invalidReason)
    return
  }
  uploading.value = true
  uploadImage(file).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '图片上传失败')
      return
    }
    const url = res.data?.url || ''
    if (!url) {
      ElMessage.error('上传返回地址为空')
      return
    }
    loadError.value = false
    emit('update:modelValue', url)
    emit('uploaded', url)
    ElMessage.success(`${props.label}上传成功`)
  }).catch(() => {
    ElMessage.error('图片上传失败，请稍后重试')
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
  uploadFile(event.dataTransfer?.files?.[0])
}

function clearImage() {
  emit('update:modelValue', '')
  emit('uploaded', '')
}
</script>

<style lang="scss" scoped>
.image-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
  width: 100%;
}

.dropzone {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: 132px;
  border-radius: 14px;
  border: 1.5px dashed var(--blog-border-strong);
  background: var(--blog-surface-2);
  overflow: hidden;
  cursor: pointer;
  transition: border-color 0.25s var(--blog-ease), background 0.25s var(--blog-ease), box-shadow 0.25s var(--blog-ease);
}

.dropzone:hover,
.dropzone--dragging {
  border-color: var(--blog-primary);
  background: var(--blog-primary-soft);
  box-shadow: 0 0 0 3px var(--blog-primary-soft);
}

.preview-img {
  width: 100%;
  height: 100%;
  max-height: 240px;
  object-fit: cover;
  display: block;
}

.placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 18px 12px;
  text-align: center;
}

.placeholder-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 38px;
  height: 38px;
  border-radius: 12px;
  background: var(--blog-gradient);
  color: #fff;
  font-size: 20px;
  box-shadow: var(--blog-shadow-glow);
}

.placeholder-title {
  font-size: 13px;
  font-weight: 700;
  color: var(--blog-text);
}

.placeholder-tip {
  font-size: 11px;
  color: var(--blog-text-muted);
}

.upload-mask {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(11, 13, 23, 0.55);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
}

.field-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.hidden-input {
  display: none;
}

.image-field--circle {
  align-items: center;

  .dropzone {
    width: 112px;
    height: 112px;
    min-height: 0;
    border-radius: 50%;
  }

  .placeholder {
    padding: 8px;
    gap: 3px;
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

  .preview-img {
    max-height: none;
    border-radius: 50%;
  }
}

.image-field--avatar {
  align-items: center;

  .dropzone {
    width: 132px;
    height: 132px;
    min-height: 0;
    border-radius: 50%;
  }

  .placeholder {
    padding: 8px;
    gap: 3px;
  }

  .placeholder-icon {
    width: 32px;
    height: 32px;
    font-size: 17px;
  }

  .placeholder-title {
    font-size: 11px;
  }

  .placeholder-tip {
    display: none;
  }

  .preview-img {
    max-height: none;
    border-radius: 50%;
  }
}

.image-field--idcard {
  .dropzone {
    min-height: 150px;
  }

  .preview-img {
    max-height: 190px;
  }
}
</style>
