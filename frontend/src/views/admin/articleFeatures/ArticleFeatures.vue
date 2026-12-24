<template>
  <div class="admin-page">
    <h1 class="page-title">置顶 / 推荐 / 评论开关</h1>
    <p class="page-desc">按文章配置置顶、首页推荐与是否允许评论。</p>
    <el-table :data="list" v-loading="loading" :header-cell-style="{ textAlign: 'center' }">
      <el-table-column type="index" width="80" label="序号" align="center" />
      <el-table-column prop="title" label="标题" min-width="220" />
      <el-table-column label="置顶" min-width="90" align="center">
        <template #default="{ row }"><el-switch :model-value="!!row.isTop" @change="update(row, 'isTop', $event)" /></template>
      </el-table-column>
      <el-table-column label="推荐" min-width="90" align="center">
        <template #default="{ row }"><el-switch :model-value="!!row.isRecommend" @change="update(row, 'isRecommend', $event)" /></template>
      </el-table-column>
      <el-table-column label="允许评论" min-width="100" align="center">
        <template #default="{ row }"><el-switch :model-value="!!row.allowComment" @change="update(row, 'allowComment', $event)" /></template>
      </el-table-column>
    </el-table>
    <BasePagination :page="query.page" :page-size="query.pageSize" :total="total" @change="handlePageChange" />
  </div>
</template>

<script setup>
/**
 * @file ArticleFeatures 置顶、推荐、评论开关
 * @desc 通过开关配置文章置顶、推荐与评论权限
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminArticleList } from '@/api/articleApi'
import { updateArticleFlags } from '@/api/manageApi'
import BasePagination from '@/components/BasePagination.vue'

const query = reactive({ page: 1, pageSize: 10 })
const list = ref([])
const total = ref(0)
const loading = ref(false)

onMounted(fetchList)

/** 拉取文章列表 */
function fetchList() {
  loading.value = true
  return getAdminArticleList({ ...query }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '获取文章失败')
      return
    }
    list.value = res.data?.list || []
    total.value = res.data?.total || 0
  }).catch(() => {
    ElMessage.error('获取文章失败')
  }).finally(() => {
    loading.value = false
  })
}

/**
 * 更新指定标记
 * @param {Object} row 文章行
 * @param {string} key 字段名
 * @param {boolean} value 新值
 * @returns {void}
 */
function update(row, key, value) {
  updateArticleFlags(row.id, {
    isTop: !!row.isTop,
    isRecommend: !!row.isRecommend,
    allowComment: !!row.allowComment,
    [key]: !!value
  }).then((res) => {
    if (res?.code != 1) {
      ElMessage.error(res?.message || res?.msg || '更新失败')
      fetchList()
      return
    }
    row[key] = value ? 1 : 0
    ElMessage.success('已更新')
  }).catch(() => {
    ElMessage.error('更新失败')
    fetchList()
  })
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
.admin-page { max-width: 1000px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
</style>