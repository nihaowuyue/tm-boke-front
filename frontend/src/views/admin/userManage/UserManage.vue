<template>
  <div class="admin-page">
    <h1 class="page-title">用户启停 / 重置密码</h1>
    <p class="page-desc">选择用户后执行启用禁用，或输入新密码（RSA 密文传输）重置登录密码。</p>
    <div class="glass-card box">
      <el-form label-position="top">
        <el-form-item label="选择用户">
          <el-select v-model="userId" placeholder="请选择用户" filterable class="fill-width">
            <el-option v-for="item in users" :key="item.id" :label="`${item.username}（${item.nickname || item.email || '无昵称'}）`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="selectedUser" label="当前状态">
          <span>{{ selectedUser.status === 1 ? '启用' : '禁用' }} · 角色 {{ selectedUser.role }}</span>
        </el-form-item>
        <el-form-item label="重置密码（新密码，不少于 6 位）">
          <el-input v-model="newPassword" type="password" show-password placeholder="输入新密码以重置，留空则不修改" />
        </el-form-item>
        <div class="op-row">
          <el-button :disabled="!userId" @click="toggleStatus">{{ selectedUser?.status === 1 ? '禁用账号' : '启用账号' }}</el-button>
          <el-button type="primary" :loading="saving" :disabled="!userId || !newPassword" @click="handleResetPwd">重置密码</el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
/**
 * @file UserManage 用户启停与重置密码
 * @desc 启用禁用用户、RSA 加密重置用户密码
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUsersAdmin, resetUserPassword, updateUserStatus } from '@/api/manageApi'
import { encryptPassword } from '@/utils/crypto'

const route = useRoute()
const users = ref([])
const userId = ref(null)
const newPassword = ref('')
const saving = ref(false)

/** 当前选中用户 */
const selectedUser = computed(() => users.value.find((u) => u.id === userId.value))

onMounted(() => {
  getUsersAdmin({ page: 1, pageSize: 50 }).then((res) => {
    if (res?.code == 1) {
      users.value = res.data?.list || []
      if (route.query.id) userId.value = Number(route.query.id)
    }
  }).catch(() => {})
})

/** 切换启用状态 */
function toggleStatus() {
  updateUserStatus(userId.value, selectedUser.value.status === 1 ? 0 : 1).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '操作失败'); return }
    ElMessage.success('状态已更新')
    return getUsersAdmin({ page: 1, pageSize: 50 }).then((r) => { if (r?.code == 1) users.value = r.data?.list || [] })
  }).catch(() => { ElMessage.error('操作失败') })
}

/** 加密并重置密码 */
function handleResetPwd() {
  if (newPassword.value.length < 6) { ElMessage.warning('新密码不少于 6 位'); return }
  saving.value = true
  encryptPassword(newPassword.value).then((cipher) => {
    return resetUserPassword(userId.value, cipher)
  }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '重置失败'); return }
    ElMessage.success('密码已重置')
    newPassword.value = ''
  }).catch((err) => {
    ElMessage.error(err?.message || '重置失败')
  }).finally(() => { saving.value = false })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 760px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.box { padding: 24px; }
.op-row { display: flex; gap: 12px; }
</style>