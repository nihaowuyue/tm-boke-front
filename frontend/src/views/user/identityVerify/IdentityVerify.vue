<template>
  <div class="feature-page">
    <h1 class="page-title">实名认证</h1>
    <p class="page-desc">查看当前实名认证状态，未通过可重新提交认证信息。</p>
    <div class="glass-card status-box">
      <el-tag :type="tagType" effect="plain" round>{{ statusText }}</el-tag>
      <template v-if="identity && identity.status === 2">
        <p class="reject">驳回原因：{{ identity.rejectReason || '信息不符合要求' }}</p>
      </template>
      <template v-if="identity && identity.status === 1">
        <p>认证通过，姓名：{{ identity.realName }}</p>
      </template>
      <p v-if="!identity" class="hint">尚未提交实名认证信息</p>
      <div class="actions">
        <router-link v-if="!identity || identity.status !== 1" to="/user/identity/apply">
          <el-button type="primary">{{ identity ? '重新提交认证' : '去认证' }}</el-button>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file IdentityVerify 实名认证入口
 * @desc 展示实名认证状态与驳回原因，引导提交或重新认证
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getIdentity } from '@/api/accountApi'

/** 状态展示文案 */
const STATUS_TEXT = { 0: '待审核', 1: '已通过', 2: '已驳回' }
const identity = ref(null)

onMounted(() => {
  getIdentity().then((res) => {
    if (res?.code == 1) identity.value = res.data
  }).catch(() => {
    ElMessage.error('获取认证状态失败')
  })
})

/** 状态文本 */
const statusText = computed(() => identity.value ? (STATUS_TEXT[identity.value.status] || '未知') : '未提交')

/** 标签类型 */
const tagType = computed(() => {
  const status = identity.value?.status
  return status === 1 ? 'success' : status === 2 ? 'danger' : status === 0 ? 'warning' : 'info'
})
</script>

<style lang="scss" scoped>
.feature-page { max-width: 760px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.status-box { padding: 28px; }
.status-box p { margin: 14px 0; color: var(--blog-text-secondary); }
.reject { color: var(--blog-danger); }
.hint { color: var(--blog-text-muted); }
.actions { margin-top: 16px; }
</style>