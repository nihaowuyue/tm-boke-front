<template>
  <view class="page-shell">
    <PageHeader title="文章" :back="false">
      <template #right>
        <text class="hot-entry" @tap="go('/pages/discover/sub/hot-search')">🔥 热搜</text>
      </template>
    </PageHeader>

    <view class="search-bar glass-card">
      <u-input v-model="keyword" placeholder="搜索文章标题或内容" :clearable="true" border="none" @confirm="reload" />
      <view class="search-btn" @tap="reload">搜索</view>
    </view>

    <scroll-view scroll-x class="filter-row">
      <view class="filter-pill" :class="{ 'filter-pill--active': !categoryId }" @tap="chooseCategory(null)">全部</view>
      <view v-for="cat in categories" :key="cat.id" class="filter-pill"
        :class="{ 'filter-pill--active': categoryId === cat.id }" @tap="chooseCategory(cat.id)">
        {{ cat.name }}
      </view>
    </scroll-view>

    <view class="sort-row">
      <view v-for="s in sorts" :key="s.value" class="sort-btn"
        :class="{ 'sort-btn--active': sort === s.value }" @tap="chooseSort(s.value)">
        {{ s.label }}
      </view>
    </view>

    <ArticleCard v-for="item in list" :key="item.id" :item="item" :liked="!!likedMap[item.id]" @toggle="toggleLike" />

    <view v-if="loading" class="ma-empty">加载中...</view>
    <view v-else-if="!list.length" class="glass-card ma-empty">没有找到相关文章</view>
    <view v-else-if="finished" class="ma-empty">— 已经到底啦 —</view>
    <view v-else class="load-more" @tap="fetchList">加载更多</view>
  </view>
</template>

<script setup>
/**
 * @file 文章列表页
 * @desc 搜索、分类筛选、排序、触底加载与点赞
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { onMounted, reactive, ref } from 'vue'
import { onReachBottom, onShow } from '@dcloudio/uni-app'
import PageHeader from '@/components/PageHeader.vue'
import ArticleCard from '@/components/ArticleCard.vue'
import { getArticleList, getCategories, getLiked, likeArticle, unlikeArticle } from '@/api'
import { userStore } from '@/store/user'

const list = ref([])
const categories = ref([])
const total = ref(0)
const page = ref(1)
const loading = ref(false)
const finished = ref(false)
const keyword = ref('')
const categoryId = ref(null)
const sort = ref('latest')
const likedMap = reactive({})
const sorts = [
  { value: 'latest', label: '最新' },
  { value: 'hot', label: '最热' },
  { value: 'recommend', label: '精选' }
]

/**
 * 加载文章列表
 * @returns {void}
 */
function fetchList() {
  if (loading.value || finished.value) return
  loading.value = true
  const params = { page: page.value, pageSize: 10, sort: sort.value }
  if (categoryId.value) params.categoryId = categoryId.value
  if (keyword.value.trim()) params.keyword = keyword.value.trim()
  getArticleList(params).then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '文章加载失败', icon: 'none' })
      return
    }
    const rows = res.data?.list || []
    list.value = page.value === 1 ? rows : list.value.concat(rows)
    total.value = res.data?.total || 0
    finished.value = list.value.length >= total.value
    page.value += 1
    syncLikedState()
  }).catch(() => {}).finally(() => {
    loading.value = false
  })
}

/**
 * 重置并刷新
 * @returns {void}
 */
function reload() {
  page.value = 1
  finished.value = false
  list.value = []
  fetchList()
}

/**
 * 选择分类
 * @param {number|null} id 分类 ID
 * @returns {void}
 */
function chooseCategory(id) {
  categoryId.value = id
  reload()
}

/**
 * 切换排序
 * @param {string} value 排序值
 * @returns {void}
 */
function chooseSort(value) {
  sort.value = value
  reload()
}

/**
 * 同步点赞状态
 * @returns {void}
 */
function syncLikedState() {
  if (!userStore.isLogin) return
  list.value.forEach((item) => {
    if (item.id in likedMap) return
    getLiked(item.id).then((res) => {
      if (res?.code == 1) likedMap[item.id] = !!res.data
    }).catch(() => {})
  })
}

/**
 * 点赞或取消点赞
 * @param {Object} item 文章对象
 * @returns {void}
 */
function toggleLike(item) {
  if (!userStore.isLogin) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    uni.navigateTo({ url: '/pages/auth/login' })
    return
  }
  const nextLiked = !likedMap[item.id]
  const call = nextLiked ? likeArticle(item.id) : unlikeArticle(item.id)
  call.then((res) => {
    if (res?.code != 1) {
      uni.showToast({ title: res?.message || res?.msg || '操作失败', icon: 'none' })
      return
    }
    likedMap[item.id] = nextLiked
    item.likeCount = res.data
  }).catch(() => {})
}

/**
 * 跳转页面
 * @param {string} path 路径
 * @returns {void}
 */
function go(path) {
  uni.navigateTo({ url: path })
}

onMounted(() => {
  getCategories().then((res) => {
    if (res?.code == 1) categories.value = res.data || []
  }).catch(() => {})
  fetchList()
})

onReachBottom(() => fetchList())

onShow(() => {
  uni.$emit('tabChange', 1)
})
</script>

<style scoped lang="scss">
.hot-entry {
  font-size: 24rpx;
  color: #ff9ad9;
}

.search-bar {
  display: flex;
  align-items: center;
  gap: 16rpx;
  padding: 10rpx 16rpx 10rpx 24rpx;
  margin-bottom: 20rpx;
}

.search-btn {
  padding: 12rpx 26rpx;
  border-radius: 18rpx;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  color: #fff;
  font-size: 24rpx;
  font-weight: 700;
}

.filter-row {
  width: 100%;
  white-space: nowrap;
}

.filter-pill {
  display: inline-block;
  height: 60rpx;
  line-height: 60rpx;
  margin-right: 14rpx;
  padding: 0 26rpx;
  border-radius: 999rpx;
  border: 1rpx solid rgba(140, 160, 255, 0.18);
  background: rgba(14, 19, 42, 0.7);
  color: #aeb8dc;
  font-size: 24rpx;
}

.filter-pill--active {
  border-color: transparent;
  background: linear-gradient(135deg, #7c6bff, #ff6ec7);
  color: #fff;
  font-weight: 700;
}

.sort-row {
  display: flex;
  gap: 36rpx;
  margin: 24rpx 8rpx 28rpx;
}

.sort-btn {
  font-size: 24rpx;
  color: #7b86b0;
  padding-bottom: 8rpx;
}

.sort-btn--active {
  color: #eef1ff;
  font-weight: 700;
  border-bottom: 4rpx solid #7c6bff;
}

.load-more {
  margin: 24rpx auto;
  text-align: center;
  font-size: 26rpx;
  color: #a99bff;
}
</style>
