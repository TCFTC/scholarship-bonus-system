<script setup>
/**
 * @description 数字输入框
 */
import { computed, onBeforeMount } from 'vue'

const ZERO_AMOUNT_CATEGORIES = ['优秀干部', '其他']

defineOptions({
  inheritAttrs: false,
})
const { column, ruleForm, disabled } = defineProps({
  column: {
    type: Object,
    required: true,
  },
  ruleForm: {
    type: Object,
    required: true,
  },
  disabled: {
    type: Boolean,
    default: false,
  },
})
const inputDisabled = computed(() => {
  if (disabled) return true
  if (column.columnName === 'totalAmount' && ZERO_AMOUNT_CATEGORIES.includes(ruleForm.applicationCategory)) {
    return true
  }
  return false
})

onBeforeMount(() => {
  if (!ruleForm[column.columnName]) {
    ruleForm[column.columnName] = 0
  }
  if (column.columnName === 'totalAmount' && ZERO_AMOUNT_CATEGORIES.includes(ruleForm.applicationCategory)) {
    ruleForm[column.columnName] = 0
  }
})
</script>

<template>
  <el-input-number
    v-if="column.formatValidation == '数'"
    :precision="0"
    v-model="ruleForm[column.columnName]"
    :disabled="inputDisabled"
  />
  <el-input-number v-else v-model="ruleForm[column.columnName]" :disabled="inputDisabled" />
</template>
