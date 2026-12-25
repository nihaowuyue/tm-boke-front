<template>
  <div class="admin-page">
    <h1 class="page-title">用户列表</h1>
    <p class="page-desc">搜索、分页查看用户角色与状态、注册时间，支持启停与重置密码操作。</p>
    <BaseSearch>
      <el-input v-model="keywordInput" placeholder="用户名 / 邮箱 / 昵称" clearable @keyup.enter="handleSearch" />
      <el-select v-model="query.status" placeholder="全部状态" clearable @change="handleSearch">
        <el-option label="启用" :value="1" />
        <el-option label="禁用" :value="0" />
      </el-select>
      <template #actions>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </template>
    </BaseSearch>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="username" label="用户名" min-width="140" />
      <el-table-column prop="email" label="邮箱" min-width="180" />
      <el-table-column prop="nickname" label="昵称" min-width="120" />
      <el-table-column prop="role" label="角色" min-width="100" />
      <el-table-column prop="status" label="状态" min-width="90">
        <template #default="{ row }">{{ row.status === 1 ? '启用' : '禁用' }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" min-width="160" />
      <el-table-column label="操作" min-width="200">
        <template #default="{ row }">
          <el-button text type="primary" @click="openResetDialog(row)">重置密码</el-button>
          <el-button text :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination :page="query.page" :page-size="query.pageSize" :total="total" @change="handlePageChange" />

    <el-dialog v-model="resetVisible" title="重置用户密码" width="420px" append-to-body>
      <p class="reset-target">目标用户：{{ resetUser?.username || '' }}</p>
      <el-input v-model="newPassword" type="password" show-password placeholder="请输入新密码，不少于 6 位" />
      <template #footer>
        <el-button @click="resetVisible = false">取消</el-button>
        <el-button type="primary" :loading="resetSaving" @click="handleResetPwd">确认重置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * @file UserList 用户列表
 * @desc 用户搜索、后端分页展示、启停操作与 RSA 加密重置密码（合并原用户管理页能力）
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 2.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUsersAdmin, resetUserPassword, updateUserStatus } from '@/api/manageApi'
import { encryptPassword } from '@/utils/crypto'
import BaseSearch from '@/components/BaseSearch.vue'
import BasePagination from '@/components/BasePagination.vue'

/** 密码最小长度限制 */
const MIN_PASSWORD_LENGTH = 6

const route = useRoute()
const query = reactive({ page: 1, pageSize: 10, status: null })
const keywordInput = ref('')
const list = ref([])
const total = ref(0)
const loading = ref(false)

// 重置密码弹窗状态
const resetVisible = ref(false)
const resetUser = ref(null)
const newPassword = ref('')
const resetSaving = ref(false)

onMounted(() => {
  fetchList()
  if (route.query.id) openResetByUserId(Number(route.query.id))
})

/** 拉取用户列表（后端分页） */
function fetchList() {
  loading.value = true
  return getUsersAdmin({
    page: query.page,
    pageSize: query.pageSize,
    status: query.status,
    keyword: keywordInput.value.trim() || null
  }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '获取用户失败'); return }
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  }).catch(() => { ElMessage.error('获取用户失败') }).finally(() => { loading.value = false })
}

/** 查询 */
function handleSearch() { query.page = 1; fetchList() }

/** 重置 */
function handleReset() { keywordInput.value = ''; query.status = null; handleSearch() }

/**
 * 启用或禁用用户
 * @param {Object} row 用户行
 * @returns {void}
 */
function toggleStatus(row) {
  updateUserStatus(row.id, row.status === 1 ? 0 : 1).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '操作失败'); return }
    ElMessage.success('状态已更新')
    fetchList()
  }).catch(() => { ElMessage.error('操作失败') })
}

/**
 * 打开重置密码弹窗
 * @param {Object} row 用户行
 * @returns {void}
 */
function openResetDialog(row) {
  resetUser.value = row
  newPassword.value = ''
  resetVisible.value = true
}

/**
 * 旧链接携带 id 参数跳转过来时自动打开对应用户重置弹窗
 * @param {number} id 用户 ID
 * @returns {void}
 */
function openResetByUserId(id) {
  getUsersAdmin({ page: 1, pageSize: 50 }).then((res) => {
    if (res?.code != 1) return
    const target = (res.data?.list || []).find((item) => item.id === id)
    if (target) openResetDialog(target)
  }).catch(() => {})
}

/** RSA 加密后提交重置密码 */
function handleResetPwd() {
  if (newPassword.value.length < MIN_PASSWORD_LENGTH) {
    ElMessage.warning('新密码不少于 6 位')
    return
  }
  resetSaving.value = true
  encryptPassword(newPassword.value).then((cipher) => {
    return resetUserPassword(resetUser.value.id, cipher)
  }).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '重置失败'); return }
    ElMessage.success('密码已重置')
    resetVisible.value = false
  }).catch((err) => {
    ElMessage.error(err?.message || '重置失败')
  }).finally(() => { resetSaving.value = false })
}

/**
 * 分页变化
 * @param {number} page 页码
 * @param {number} pageSize 每页条数
 * @returns {void}
 */
function handlePageChange(page, pageSize) { query.page = page; query.pageSize = pageSize || 10; fetchList() }
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1180px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.reset-target { margin-top: 0; color: var(--blog-text-secondary); }
</style>
