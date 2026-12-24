<template>
  <div class="feature-page">
    <h1 class="page-title">阅读统计上报</h1>
    <p class="page-desc">按文章去重上报阅读行为，同一用户当天重复访问不累加阅读量。</p>
    <div class="glass-card report-box">
      <el-select v-model="articleId" placeholder="选择文章" filterable>
        <el-option v-for="item in articles" :key="item.id" :label="item.title" :value="item.id" />
      </el-select>
      <el-button type="primary" :disabled="!articleId" @click="handleReport">上报阅读</el-button>
      <span class="report-tip">重复点击可验证去重效果</span>
    </div>
  </div>
</template>

<script setup>
/**
 * @file ReadingReport 阅读统计上报
 * @desc 选择文章上报阅读行为，由后端按用户与日期去重
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getArticleList } from '@/api/articleApi'
import { reportView } from '@/api/portalApi'

const articles = ref([])
const articleId = ref(null)

onMounted(() => {
  getArticleList({ page: 1, pageSize: 50 }).then((res) => {
    if (res?.code == 1) {
      articles.value = res.data?.list || []
    }
  }).catch(() => {})
})

/** 上报阅读统计 */
function handleReport() {
  reportView(articleId.value).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '上报失败')
      return
    }
    ElMessage.success('阅读行为已记录（当日重复不累加）')
  }).catch(() => {
    ElMessage.error('上报失败')
  })
}
</script>

<style lang="scss" scoped>
.feature-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 26px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 24px; font-size: 14px; }
.report-box { padding: 24px; display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.report-tip { font-size: 12px; color: var(--blog-text-muted); }
</style>