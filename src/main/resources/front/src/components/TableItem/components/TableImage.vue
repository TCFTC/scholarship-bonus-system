<script setup>
import { getFilePaths } from '@/utils/getFilePath'
import { computed } from 'vue'

/**
 * @description 图片
 */
defineOptions({
  inheritAttrs: false,
})
const { value } = defineProps(['value'])

let srcList = computed(() => {
  return getFilePaths(value)
})
</script>

<template>
  <el-image
    v-if="srcList.length && srcList[0]"
    class="table-image"
    preview-teleported
    :src="srcList[0]"
    :preview-src-list="srcList"
    show-progress
    fit="cover"
  />
  <span v-else class="table-image-empty">-</span>
</template>

<style scoped>
.table-image {
  width: 56px;
  height: 56px;
  border-radius: 4px;
}
.table-image-empty {
  color: #999;
}
</style>