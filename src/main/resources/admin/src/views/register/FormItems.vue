
<script setup>
/**
 * @description 表单项列表
 */
import { computed, inject } from 'vue'

const registerCtx = inject('register', {})
const displayColumns = computed(
  () =>
    registerCtx.displayColumns?.value ??
    registerCtx.columns?.filter(c => c && c.form_hidden !== true) ??
    []
)
const ruleForm = registerCtx.ruleForm ?? {}
const disabledColumnNames = registerCtx.disabledColumnNames ?? []
const tableName = registerCtx.tableName ?? ''
</script>

<template>
  <el-form-item
    v-for="column in displayColumns"
    :key="column.columnName"
    :prop="column.columnName"
    :label="column.comments"
  >
    <component
      :is="column.form_type"
      :columns="displayColumns"
      :column="column"
      :ruleForm="ruleForm"
      :tableName="tableName"
      :disabled="disabledColumnNames.includes(column.columnName)"
    />
  </el-form-item>
</template>
