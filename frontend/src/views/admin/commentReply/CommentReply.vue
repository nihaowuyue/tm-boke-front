<template>
  <div class="admin-page">
    <h1 class="page-title">后台回复评论</h1>
    <p class="page-desc">选择评论输入回复内容，回复将以管理员身份直接展示。</p>
    <BaseSearch>
      <el-select v-model="selectedId" placeholder="选择要回复的评论" filterable class="select-wide">
        <el-option v-for="item in comments" :key="item.id" :label="`#${item.id} ${item.nickname || '用户'}：${item.content.slice(0, 30)}`" :value="item.id" />
      </el-select>
    </BaseSearch>
    <div v-if="selectedComment" class="glass-card quote-box">
      <div class="quote-label">原评论</div>
      <p>{{ selectedComment.content }}</p>
    </div>
    <div class="glass-card form-box">
      <el-input v-model="content" type="textarea" :rows="4" placeholder="输入回复内容" />
      <div class="op-row">
        <el-button type="primary" :loading="loading" :disabled="!selectedId" @click="handleReply">发送回复</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * @file CommentReply 后台回复评论
 * @desc 选择评论并以管理员身份回复
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminComments } from '@/api/commentApi'
import { replyComment } from '@/api/manageApi'
import BaseSearch from '@/components/BaseSearch.vue'

const comments = ref([])
const selectedId = ref(null)
const content = ref('')
const loading = ref(false)

/** 当前选中的评论 */
const selectedComment = computed(() => comments.value.find((c) => c.id === selectedId.value))

onMounted(() => {
  getAdminComments({}).then((res) => {
    if (res?.code == 1) comments.value = res.data || []
  }).catch(() => {})
})

/** 提交回复 */
function handleReply() {
  if (!content.value.trim()) { ElMessage.warning('请输入回复内容'); return }
  loading.value = true
  replyComment(selectedId.value, content.value.trim()).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '回复失败'); return }
    ElMessage.success('回复已发布')
    content.value = ''
  }).catch(() => { ElMessage.error('回复失败') }).finally(() => { loading.value = false })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 860px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.quote-box, .form-box { padding: 20px; margin-bottom: 14px; }
.quote-label { font-size: 12px; color: var(--blog-text-muted); }
.quote-box p { margin: 8px 0 0; }
.op-row { margin-top: 12px; }
</style>