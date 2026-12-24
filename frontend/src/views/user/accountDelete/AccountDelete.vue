<template>
  <div class="feature-page">
    <h1 class="page-title">账号注销</h1>
    <p class="page-desc">注销后账号将被禁用、无法登录，且不可恢复，请谨慎操作。</p>
    <div class="glass-card logout-box">
      <el-alert title="注销后您的账号与登录状态将立即失效，请确认不再需要该账号。" type="error" :closable="false" show-icon />
      <div class="confirm-row">
        <el-checkbox v-model="confirmed">我已了解注销后果，确认注销账号</el-checkbox>
      </div>
      <el-button type="danger" :disabled="!confirmed" :loading="loading" @click="handleDelete">确认注销</el-button>
    </div>
    <BaseConfirmDialog v-model="dialogVisible" title="二次确认" content="确定要永久注销当前账号吗？此操作不可撤销。" @confirm="doDelete" />
  </div>
</template>

<script setup>
/**
 * @file AccountDelete 账号注销
 * @desc 二次确认后禁用账号并清理登录态
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { deleteAccount } from '@/api/accountApi'
import { useUserStore } from '@/store/user'
import BaseConfirmDialog from '@/components/BaseConfirmDialog.vue'

const router = useRouter()
const userStore = useUserStore()
const confirmed = ref(false)
const loading = ref(false)
const dialogVisible = ref(false)

/** 打开二次确认 */
function handleDelete() {
  if (!confirmed.value) return
  dialogVisible.value = true
}

/** 执行注销 */
function doDelete() {
  loading.value = true
  deleteAccount().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '注销失败')
      return
    }
    userStore.clearAuth()
    ElMessage.success('账号已注销')
    router.push('/login')
  }).catch(() => {
    ElMessage.error('注销失败')
  }).finally(() => {
    loading.value = false
  })
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 720px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.logout-box { padding: 24px; }
.confirm-row { margin: 20px 0; }
</style>