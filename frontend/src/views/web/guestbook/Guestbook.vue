<template>
  <div class="feature-page">
    <h1 class="page-title">留言板</h1>
    <p class="page-desc">留下你想说的话，提交后经审核展示，支持顶层留言与回复。</p>
    <div class="glass-card form-box">
      <el-input v-model="form.content" type="textarea" :rows="3" maxlength="1000" show-word-limit placeholder="请输入留言内容" />
      <div class="form-footer">
        <el-button type="primary" :loading="loading" @click="handleSubmit">发表留言</el-button>
      </div>
    </div>
    <BaseSkeleton v-if="listLoading" :rows="3" />
    <BaseEmptyState v-else-if="list.length === 0" description="暂无留言，来抢第一条吧" />
    <div v-else class="guest-list">
      <div v-for="item in list" :key="item.id" class="glass-card guest-item">
        <div class="guest-head">
          <strong>{{ item.nickname || '匿名访客' }}</strong>
          <span>{{ formatDate(item.createTime) }}</span>
        </div>
        <p>{{ item.content }}</p>
        <el-button text type="primary" @click="replyTo(item)">回复</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file Guestbook 留言板
 * @desc 留言列表展示与留言、回复提交
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { addGuestbook, getGuestbook } from '@/api/portalApi'
import { formatDate } from '@/utils/format'
import BaseSkeleton from '@/components/BaseSkeleton.vue'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const form = reactive({ content: '', parentId: 0 })
const list = ref([])
const loading = ref(false)
const listLoading = ref(false)

onMounted(fetchList)

/** 拉取已通过留言 */
function fetchList() {
  listLoading.value = true
  return getGuestbook().then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取留言失败')
      return
    }
    list.value = res.data || []
  }).catch(() => {
    ElMessage.error('获取留言失败')
  }).finally(() => {
    listLoading.value = false
  })
}

/**
 * 设置回复目标
 * @param {Object} item 留言对象
 * @returns {void}
 */
function replyTo(item) {
  form.parentId = item.id
  form.content = `回复 @${item.nickname || '访客'}：`
}

/** 提交留言 */
function handleSubmit() {
  if (!form.content.trim()) {
    ElMessage.warning('请输入留言内容')
    return
  }
  loading.value = true
  addGuestbook({ content: form.content.trim(), parentId: form.parentId }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '提交失败')
      return
    }
    ElMessage.success('留言已提交，等待审核')
    form.content = ''
    form.parentId = 0
  }).catch(() => {
    ElMessage.error('提交失败')
  }).finally(() => {
    loading.value = false
  })
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.form-box, .guest-item { padding: 20px; margin-bottom: 14px; }
.form-footer { margin-top: 12px; }
.guest-head { display: flex; justify-content: space-between; font-size: 13px; color: var(--blog-text-secondary); }
.guest-item p { margin: 10px 0; }
</style>