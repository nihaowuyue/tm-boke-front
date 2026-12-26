<template>
  <div class="page-shell">
    <header class="page-head">
      <button type="button" class="back-btn" @click="router.back()">‹</button>
      <h1 class="page-title">登录会话</h1>
      <span class="page-subtitle">{{ list.length }} 台设备</span>
    </header>

    <div v-for="item in list" :key="item.id" class="session-card glass-card">
      <div class="session-icon">◷</div>
      <div class="session-info">
        <b>{{ item.userAgent || item.device || '未知设备' }}</b>
        <span>{{ item.ip || '未知 IP' }} · {{ formatDate(item.createTime || item.loginTime) }}</span>
      </div>
      <button type="button" class="session-kill" @click="onRemove(item)">下线</button>
    </div>
    <div v-if="!list.length" class="glass-card ma-empty">暂无登录会话</div>
  </div>
</template>

<script setup>
/**
 * @file 登录会话管理页
 * @desc 查看并下线其他设备会话
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getSessions, deleteSession } from '@/api'
import { formatDate } from '@/utils/format'

const router = useRouter()
const list = ref([])

/**
 * 加载会话列表
 * @returns {void}
 */
function fetchList() {
  getSessions().then((res) => {
    if (res?.code == 1) list.value = res.data || []
  }).catch(() => {})
}

/**
 * 下线会话
 * @param {Object} item 会话对象
 * @returns {void}
 */
function onRemove(item) {
  ElMessageBox.confirm('确定下线该设备吗？', '提示', { type: 'warning' }).then(() => {
    return deleteSession(item.id)
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '操作失败')
      return
    }
    ElMessage.success('已下线')
    fetchList()
  }).catch(() => {})
}

onMounted(fetchList)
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

.session-card {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  margin-bottom: 10px;
}

.session-icon {
  width: 36px;
  height: 36px;
  flex: none;
  border-radius: 12px;
  background: rgba(124, 107, 255, 0.2);
  color: var(--ma-primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.session-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;

  b {
    font-size: 12px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  span {
    font-size: 10px;
    color: var(--ma-text-muted);
  }
}

.session-kill {
  padding: 4px 10px;
  border-radius: 8px;
  border: 1px solid rgba(255, 142, 168, 0.35);
  background: rgba(255, 142, 168, 0.1);
  color: #ff8ea8;
  font-size: 11px;
  cursor: pointer;
}
</style>
