<template>
  <el-dialog :model-value="modelValue" :title="title" width="420px" @update:model-value="handleClose">
    <p>{{ content }}</p>
    <template #footer>
      <el-button @click="handleClose(false)">取消</el-button>
      <el-button type="primary" @click="handleConfirm">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
/**
 * @file 二次确认弹窗
 * @desc 删除、注销等高危操作的统一确认入口
 * @author WorkBuddy
 * @create 2026-12-10
 * @version 1.0.0
 */
const props = defineProps({
  modelValue: { type: Boolean, default: false },
  title: { type: String, default: '操作确认' },
  content: { type: String, default: '确定执行该操作吗？' }
})
const emit = defineEmits(['update:modelValue', 'confirm'])

/**
 * 关闭弹窗
 * @param {boolean} visible 是否可见
 * @returns {void}
 */
function handleClose(visible) {
  emit('update:modelValue', visible)
}

/**
 * 确认操作
 * @returns {void}
 */
function handleConfirm() {
  emit('confirm')
  handleClose(false)
}
</script>
