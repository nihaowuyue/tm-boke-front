<template>
  <el-dialog :model-value="modelValue" title="评论操作历史" width="520px" @update:model-value="handleClose">
    <div v-loading="loading">
      <el-timeline v-if="history.length">
        <el-timeline-item
          v-for="(item, index) in history"
          :key="index"
          :type="actionType(item.action)"
          :timestamp="formatDate(item.createTime)"
          placement="top"
        >
          <div class="history-title">{{ item.actionText }}</div>
          <div class="history-op">操作人：{{ item.operator || '—' }}</div>
          <div v-if="item.detail" class="history-detail">{{ item.detail }}</div>
        </el-timeline-item>
      </el-timeline>
      <BaseEmptyState v-else description="暂无历史记录" />
    </div>
    <template #footer>
      <el-button @click="handleClose(false)">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
/**
 * @file 评论操作历史弹窗
 * @desc 按时间线展示评论的发表、审核、撤回、删除等历史记录，供前台与后台复用
 * @author WorkBuddy
 * @create 2026-12-23
 * @version 1.0.0
 */
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminCommentHistory, getMyCommentHistory } from '@/api/commentApi'
import { formatDate } from '@/utils/format'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

/** 动作对应的时间线节点颜色 */
const ACTION_TYPE = {
  create: 'primary',
  approve: 'success',
  reject: 'danger',
  withdraw: 'warning',
  delete: 'info'
}

const props = defineProps({
  modelValue: { type: Boolean, default: false },
  commentId: { type: [Number, String], default: null },
  /** true 走后台接口，false 走本人接口 */
  admin: { type: Boolean, default: false }
})
const emit = defineEmits(['update:modelValue'])

const history = ref([])
const loading = ref(false)

watch(() => props.modelValue, (visible) => {
  if (visible) loadHistory()
})

/** 加载评论操作历史 */
function loadHistory() {
  if (!props.commentId) return
  loading.value = true
  const api = props.admin ? getAdminCommentHistory : getMyCommentHistory
  return api(props.commentId).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取历史记录失败')
      return
    }
    history.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取历史记录失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 动作对应的时间线节点类型
 * @param {string} action 动作标识
 * @returns {string} el-timeline-item type
 */
function actionType(action) {
  return ACTION_TYPE[action] || 'info'
}

/**
 * 关闭弹窗
 * @param {boolean} visible 是否可见
 * @returns {void}
 */
function handleClose(visible) {
  emit('update:modelValue', visible)
}
</script>

<style lang="scss" scoped>
.history-title { font-weight: 600; }
.history-op { font-size: 12px; color: var(--blog-text-secondary); }
.history-detail { font-size: 12px; color: var(--blog-text-muted); margin-top: 2px; }
</style>
