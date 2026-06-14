<script setup>
/**
 * @description 表单项列表（兼容旧引用，逻辑与 register.vue 一致）
 */
import { computed, inject } from 'vue'

const {
  columns = [],
  ruleForm = {},
  disabledColumnNames = [],
  tableName = '',
} = inject('register', {})

const visibleColumns = computed(() =>
  columns.filter(column => column && column.form_hidden !== true)
)
</script>

<template>
  <el-form-item
    v-for="column in visibleColumns"
    :key="column.columnName"
    :prop="column.columnName"
    :label="column.comments"
  >
    <component
      :is="column.form_type"
      :columns="columns"
      :column="column"
      :ruleForm="ruleForm"
      :tableName="tableName"
      :disabled="disabledColumnNames.includes(column.columnName)"
    />
  </el-form-item>
</template>
