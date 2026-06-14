<script setup>
import { downloadFile } from '@/utils'
import { normalizeFileNameForDownload } from '@/utils/getFilePath'
/**
 * @description 文件
 */
defineOptions({
  inheritAttrs: false,
})
const { value } = defineProps(['value'])

function handleDownload() {
  const name = normalizeFileNameForDownload(value)
  if (!name) {
    ElMessage.warning('没有可下载的文件')
    return
  }
  downloadFile(name)
}
</script>

<template>
  <div class="table-file">
    <el-link v-if="value" type="primary" @click="handleDownload">下载</el-link>

    <el-text v-else type="info">没有文件</el-text>
  </div>
</template>

<style></style>
