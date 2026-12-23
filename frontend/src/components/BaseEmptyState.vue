<template>
  <el-empty :description="description" />
</template>

<script setup>
/**
 * @file 通用空状态
 * @desc 列表、搜索无结果时的统一提示
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
defineProps({
  description: { type: String, default: '暂无数据' }
})
</script>
