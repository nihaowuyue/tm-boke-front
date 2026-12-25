<template>
  <div class="admin-page">
    <h1 class="page-title">账号解锁申请</h1>
    <p class="page-desc">密码连续错误 5 次的账号会自动锁定。用户提交解锁申请后会在此展示，审核后点击「解封」即可恢复登录。</p>

    <div class="toolbar glass-card">
      <span class="toolbar-tip">待处理 {{ pendingCount }} 条</span>
      <el-button :loading="loading" @click="fetchList">刷新</el-button>
    </div>

    <div class="glass-card table-box">
      <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
        <el-table-column type="index" width="80" label="序号" align="center" />
        <el-table-column prop="username" label="被锁账号" min-width="120" />
        <el-table-column prop="email" label="联系邮箱" min-width="180">
          <template #default="{ row }">{{ row.email || '未填写' }}</template>
        </el-table-column>
        <el-table-column prop="ip" label="申请 IP" min-width="150" />
        <el-table-column prop="ua" label="设备" min-width="160" />
        <el-table-column label="状态" min-width="120" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'warning'" effect="plain" round>
              {{ row.status === 1 ? '已处理' : '待处理' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" min-width="170" />
        <el-table-column label="操作" min-width="120" align="center">
          <template #default="{ row }">
            <el-button v-if="row.locked === 1" type="primary" link :loading="actingId === row.id" @click="handleUnlock(row)">
              解封
            </el-button>
            <span v-else class="done-tip">已解锁</span>
          </template>
        </el-table-column>
      </el-table>
      <BaseEmptyState v-if="!loading && !list.length" description="暂无解锁申请" />
    </div>
  </div>
</template>

<script setup>
/**
 * @file UnlockRequest 账号解锁申请
 * @desc 展示被锁账号的解锁申请，管理员审核后解封账号
 * @author WorkBuddy
 * @create 2026-12-24
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUnlockRequests, unlockUser } from '@/api/manageApi'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const list = ref([])
const loading = ref(false)
const actingId = ref(null)

const pendingCount = computed(() => list.value.filter((item) => item.locked === 1 && item.status === 0).length)

onMounted(fetchList)

/** 拉取解锁申请列表 */
function fetchList() {
  loading.value = true
  return getUnlockRequests().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取解锁申请失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取解锁申请失败')
  }).finally(() => {
    loading.value = false
  })
}

/** 解封账号 */
function handleUnlock(row) {
  ElMessageBox.confirm(`确认解封账号「${row.username}」？解封后失败次数将清零。`, '解封确认', {
    type: 'warning'
  }).then(() => {
    actingId.value = row.id
    return unlockUser(row.id).then((res) => {
      if (res?.code != 1) {
        ElMessage.error(res?.message || res?.msg || '解封失败')
        return
      }
      ElMessage.success('账号已解封')
      fetchList()
    }).catch(() => {
      ElMessage.error('解封失败')
    }).finally(() => {
      actingId.value = null
    })
  }).catch(() => {})
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 1080px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.toolbar { display: flex; align-items: center; justify-content: space-between; padding: 12px 20px; margin-bottom: 16px; }
.toolbar-tip { font-size: 13px; color: var(--blog-text-secondary); }
.table-box { padding: 20px; }
.done-tip { font-size: 12px; color: var(--blog-text-muted); }
</style>
