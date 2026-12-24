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
      <el-table-column label="操作" min-width="160">
        <template #default="{ row }">
          <el-button text type="primary" @click="goManage(row.id)">管理</el-button>
          <el-button text :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <BasePagination :page="query.page" :page-size="query.pageSize" :total="total" @change="handlePageChange" />
  </div>
</template>

<script setup>
/**
 * @file UserList 用户列表
 * @desc 用户搜索、后端分页展示、角色状态与启停快捷操作
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getUsersAdmin, updateUserStatus } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'
import BasePagination from '@/components/BasePagination.vue'

const router = useRouter()
const query = reactive({ page: 1, pageSize: 10, status: null })
const keywordInput = ref('')
const list = ref([])
const total = ref(0)
const loading = ref(false)

onMounted(fetchList)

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
 * 跳转用户管理页
 * @param {number} id 用户 ID
 * @returns {void}
 */
function goManage(id) { router.push({ path: '/admin/user-manage', query: { id } }) }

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
</style>