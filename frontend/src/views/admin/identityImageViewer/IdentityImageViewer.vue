<template>
  <div class="admin-page">
    <h1 class="page-title">实名图片查看</h1>
    <p class="page-desc">鉴权加载实名认证图片，禁止直链访问；可切换到审核记录查看。</p>
    <div class="glass-card box">
      <el-select v-model="recordId" placeholder="选择实名记录" filterable class="fill-width-gap" @change="loadDetail">
        <el-option v-for="item in records" :key="item.id" :label="`#${item.id} ${item.username} ${item.realName}`" :value="item.id" />
      </el-select>
      <div class="img-grid">
        <div class="img-box">
          <div class="img-label">身份证正面</div>
          <img v-if="detail.frontImage" :src="detail.frontImage" alt="正面" />
          <BaseEmptyState v-else description="无正面图片" />
        </div>
        <div class="img-box">
          <div class="img-label">身份证反面</div>
          <img v-if="detail.backImage" :src="detail.backImage" alt="反面" />
          <BaseEmptyState v-else description="无反面图片" />
        </div>
      </div>
      <router-link to="/admin/audit-record-viewer"><el-button class="link-btn">查看审核记录</el-button></router-link>
    </div>
  </div>
</template>

<script setup>
/**
 * @file IdentityImageViewer 实名图片查看
 * @desc 鉴权加载实名正反面图片，避免直链暴露
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getIdentityAudits, getIdentityDetail } from '@/api/manageApi'
import BaseEmptyState from '@/components/BaseEmptyState.vue'

const route = useRoute()
const records = ref([])
const recordId = ref(null)
const detail = reactive({ frontImage: '', backImage: '' })

onMounted(() => {
  getIdentityAudits().then((res) => {
    if (res?.code == 1) {
      records.value = res.data || []
      recordId.value = route.query.id ? Number(route.query.id) : records.value[0]?.id
      if (recordId.value) loadDetail()
    }
  }).catch(() => { ElMessage.error('加载实名记录失败') })
})

/** 加载所选记录图片 */
function loadDetail() {
  if (!recordId.value) return
  getIdentityDetail(recordId.value).then((res) => {
    if (res?.code != 1) { ElMessage.error(res?.message || res?.msg || '加载图片失败'); return }
    const identity = res.data?.identity || {}
    detail.frontImage = identity.frontImage || ''
    detail.backImage = identity.backImage || ''
  }).catch(() => { ElMessage.error('加载图片失败') })
}
</script>

<style lang="scss" scoped>
.admin-page { max-width: 900px; margin: 0 auto; }
.page-title { font-size: 22px; margin: 0 0 8px; }
.page-desc { color: var(--blog-text-secondary); margin: 0 0 20px; font-size: 14px; }
.box { padding: 24px; }
.img-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.img-box { border: 1px solid var(--blog-border); border-radius: var(--blog-radius); padding: 12px; }
.img-label { font-size: 13px; color: var(--blog-text-secondary); margin-bottom: 8px; }
.img-box img { width: 100%; height: 220px; object-fit: contain; }
.link-btn { margin-top: 16px; }
</style>