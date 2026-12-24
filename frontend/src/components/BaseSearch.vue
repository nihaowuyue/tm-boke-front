<template>
  <el-card class="base-search" shadow="never">
    <div class="search-fields">
      <slot />
    </div>
    <div class="search-actions">
      <slot name="actions" />
    </div>
  </el-card>
</template>

<script setup>
/**
 * @file 通用查询区
 * @desc 统一查询条件与操作按钮布局，操作按钮放 actions 插槽
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
</script>

<style lang="scss" scoped>
.base-search {
  margin-bottom: 16px;
}

.search-fields,
.search-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 12px;
}

.search-actions {
  margin-top: 12px;
}
</style>
