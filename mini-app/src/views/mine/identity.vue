<template>
  <div class="page-shell">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">实名认证</h1>
      <span />
    </header>

    <div class="status-card glass-card">
      <div class="status-badge" :class="`status-badge--${identity?.status || 0}`">{{ statusText }}</div>
      <p v-if="identity?.status === 1" class="status-desc">认证通过，姓名：{{ identity.realName }}</p>
      <p v-else-if="identity?.status === 2" class="status-desc">驳回原因：{{ identity.rejectReason || '信息不符合要求' }}</p>
      <p v-else-if="identity" class="status-desc">认证信息审核中，请耐心等待</p>
      <p v-else class="status-desc">上传身份证正反面，识别后确认提交审核</p>
    </div>

    <div v-if="!identity || identity.status !== 1" class="form-card glass-card">
      <div class="section-title">证件照上传</div>
      <div class="upload-block">
        <p class="field-label">身份证正面</p>
        <ImageUploadField v-model="form.frontImage" shape="idcard" upload-text="上传身份证正面" />
      </div>
      <div class="upload-block">
        <p class="field-label">身份证反面</p>
        <ImageUploadField v-model="form.backImage" shape="idcard" upload-text="上传身份证反面" />
      </div>
      <button type="button" class="ma-btn-ghost ocr-btn" :disabled="ocrLoading" @click="onRecognize">
        {{ ocrLoading ? '识别中...' : '✦ OCR 自动识别' }}
      </button>
      <el-form label-position="top">
        <el-form-item label="真实姓名"><el-input v-model="form.realName" placeholder="识别后回填或手动填写" /></el-form-item>
        <el-form-item label="身份证号"><el-input v-model="form.idCard" placeholder="识别后回填或手动填写" /></el-form-item>
      </el-form>
      <button type="button" class="ma-btn-primary" :disabled="submitting" @click="onSubmit">
        {{ submitting ? '提交中...' : '提交实名审核' }}
      </button>
    </div>
  </div>
</template>

<script setup>
/**
 * @file 实名认证页
 * @desc 证件照直接上传、OCR 回填与提交审核
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import ImageUploadField from '@/components/ImageUploadField.vue'
import { getIdentity, recognizeOcr, submitIdentity } from '@/api'

const router = useRouter()
const identity = ref(null)
const ocrLoading = ref(false)
const submitting = ref(false)
const form = reactive({ frontImage: '', backImage: '', realName: '', idCard: '', confidence: 0 })
const STATUS_TEXT = { 0: '审核中', 1: '已认证', 2: '已驳回' }
const statusText = computed(() => identity.value ? (STATUS_TEXT[identity.value.status] || '未知') : '未提交')

onMounted(() => {
  getIdentity().then((res) => {
    if (res?.code == 1) identity.value = res.data
  }).catch(() => {})
})

/**
 * 执行 OCR 识别并回填
 * @returns {void}
 */
function onRecognize() {
  if (!form.frontImage || !form.backImage) {
    ElMessage.warning('请先上传身份证正反面照片')
    return
  }
  ocrLoading.value = true
  recognizeOcr({ ...form }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '识别失败')
      return
    }
    form.realName = res.data?.realName || ''
    form.idCard = res.data?.idCard || ''
    form.confidence = res.data?.confidence || 0
    ElMessage.success('识别完成，请核对信息')
  }).catch(() => {}).finally(() => {
    ocrLoading.value = false
  })
}

/**
 * 提交实名审核
 * @returns {void}
 */
function onSubmit() {
  if (!form.frontImage || !form.backImage || !form.realName.trim() || !form.idCard.trim()) {
    ElMessage.warning('请完成证件照上传并填写姓名与身份证号')
    return
  }
  submitting.value = true
  submitIdentity({ ...form }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '提交失败')
      return
    }
    ElMessage.success('已提交审核')
    router.back()
  }).catch(() => {}).finally(() => {
    submitting.value = false
  })
}
</script>

<style scoped lang="scss">
.back-btn {
  width: 34px;
  height: 34px;
  border-radius: 11px;
  border: 1px solid var(--ma-border);
  background: var(--ma-surface-2);
  color: var(--ma-text);
  font-size: 22px;
  cursor: pointer;
}

.status-card {
  padding: 18px;
  text-align: center;
}

.status-badge {
  display: inline-block;
  padding: 4px 14px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
  background: rgba(124, 107, 255, 0.2);
  color: var(--ma-primary);
}

.status-badge--1 {
  background: rgba(75, 227, 160, 0.18);
  color: var(--ma-green);
}

.status-badge--2 {
  background: rgba(255, 142, 168, 0.18);
  color: #ff8ea8;
}

.status-desc {
  margin-top: 10px;
  font-size: 12px;
  color: var(--ma-text-sub);
}

.form-card {
  margin-top: 12px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.upload-block {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.field-label {
  font-size: 12px;
  color: var(--ma-text-sub);
}

.ocr-btn {
  width: 100%;
}
</style>
