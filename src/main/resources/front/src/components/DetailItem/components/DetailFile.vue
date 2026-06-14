<script setup>
import { downloadFile } from '@/utils'
import { inject } from 'vue'

defineOptions({
  inheritAttrs: false,
})
const { value, label, column, data } = defineProps(['value', 'label', 'column', 'data'])
let { centerType } = inject('detail')

function downloadFileEvent(file) {
  let hasAuth = true
  if (column.formatValidation == '会员') {
    let userForm = JSON.parse(localStorage.getItem('userForm'))
    // 未登录
    if (!userForm) {
      hasAuth = false
    }

    // 非会员 + 自己的 + 带支付
    if (userForm.vip != '是' && centerType && data.ispay == '未支付') {
      hasAuth = false
    }

    // 非会员 + 不是自己的
    if (userForm.vip != '是' && !centerType) {
      hasAuth = false
    }
  }
  if (!hasAuth) {
    ElMessage.error('请先开通会员')
    return
  }
  downloadFile(file)
}
</script>

<template>
  <div class="detail-text">
    <span class="label">{{ label }}</span>

    <el-link v-if="value" type="primary" @click="downloadFileEvent(value)">下载</el-link>
    <el-text v-else type="info">没有文件</el-text>
  </div>
</template>
