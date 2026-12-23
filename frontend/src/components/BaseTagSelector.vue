<template>
  <el-select
    :model-value="modelValue"
    multiple
    filterable
    allow-create
    default-first-option
    placeholder="选择或输入标签"
    @update:model-value="handleChange"
  >
    <el-option v-for="item in options" :key="item" :label="item" :value="item" />
  </el-select>
</template>

<script setup>
/**
 * @file 标签选择器
 * @desc 支持选择已有标签与新-tag 录入，统一输出字符串数组
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
const emit = defineEmits(['update:modelValue'])

defineProps({
  modelValue: { type: Array, default: () => [] },
  options: { type: Array, default: () => [] }
})

/**
 * 标签变化
 * @param {string[]} value 新标签数组
 * @returns {void}
 */
function handleChange(value) {
  emit('update:modelValue', value)
}
</script>
