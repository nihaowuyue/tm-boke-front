<template>
  <div class="base-pagination">
    <el-pagination
      background
      layout="total, sizes, prev, pager, next, jumper"
      :current-page="page"
      :page-size="pageSize"
      :page-sizes="[10, 20, 50]"
      :total="total"
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
    />
  </div>
</template>

<script setup>
/**
 * @file 通用分页组件
 * @desc 统一分页交互，分页参数由后端分页接口驱动
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
const props = defineProps({
  page: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  total: { type: Number, default: 0 }
})
const emit = defineEmits(['update:page', 'update:pageSize', 'change'])

/**
 * 页码变化
 * @param {number} page 新页码
 * @returns {void}
 */
function handlePageChange(page) {
  emit('update:page', page)
  emit('change', page, props.pageSize)
}

/**
 * 每页条数变化
 * @param {number} size 新每页条数
 * @returns {void}
 */
function handleSizeChange(size) {
  emit('update:pageSize', size)
  emit('change', 1, size)
}
</script>

<style lang="scss" scoped>
.base-pagination {
  display: flex;
  justify-content: center;
  padding: 16px 0;
}
</style>
