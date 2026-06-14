<script setup>
import { computed, ref, watch, inject } from 'vue'
import { getListAPI, addAPI, updateAPI, deleteAPI } from '@/api/list'

/**
 * @description 标题 + 收藏storeupCount(关注)
 * storeUp:
 * 是 收藏模式
 * 关注 关注模式
 */
defineOptions({
  inheritAttrs: false,
})

const { value, label, data } = defineProps(['data', 'value', 'label'])
const { storeUpConfig, tableName } = inject('detail')
let { storeUp, imgName, titleName, inteltypeName } = storeUpConfig

const storeUpId = ref(null)
// 获取是否已收藏/已关注
async function getIsStoreup(id) {
  let res = await getListAPI('storeup', {
    page: 1,
    limit: 1,
    type: storeUp == '关注' ? '41' : '1',
    refId: id,
    tableName: tableName,
    userId: Number(localStorage.getItem('userid')) || undefined,
  })

  storeUpId.value = res.data.list.length > 0 ? res.data.list[0].id : null
}

watch(
  () => data.id,
  id => {
    if (id) {
      getIsStoreup(id)
    }
  }
)

let name = computed(() => {
  let storeupCount = data.storeupCount || 0
  if (storeUpId.value) {
    return storeUp == '是' ? `已收藏(${storeupCount})` : '已关注'
  }
  return storeUp == '是' ? `点击收藏(${storeupCount})` : '点击关注'
})

// 收藏
async function addStoreUp() {
  try {
    let params = {
      name: data[titleName],
      picture: data[imgName],
      intelType: data[inteltypeName],
      refId: data.id,
      tableName: tableName,
      userId: Number(localStorage.getItem('userid')) || undefined,
      type: storeUp == '是' ? '1' : '41',
    }

    let res = await addAPI('storeup', params)
    storeUpId.value = res.data

    let message = '已关注'
    if (storeUp == '是') {
      if (data.storeupCount !== undefined) {
        data.storeupCount += 1
      }
      await updateAPI(tableName, data)
      message = '已收藏'
    }

    ElMessage({
      type: 'success',
      message,
    })
  } catch (error) {
    ElMessage.error(error.msg || error.message || '收藏失败')
  }
}
async function removeStoreUp() {
  try {
    await deleteAPI('storeup', [storeUpId.value])

    storeUpId.value = null

    let message = '已取消关注'
    if (storeUp == '是') {
      if (data.storeupCount !== undefined) {
        data.storeupCount = Math.max((data.storeupCount || 0) - 1, 0)
      }
      await updateAPI(tableName, data)
      message = '已取消收藏'
    }
    ElMessage({
      type: 'success',
      message,
    })
  } catch (error) {
    ElMessage.error(error.msg || error.message || '取消收藏失败')
  }
}
</script>

<template>
  <div class="detail-title">
    <span class="title">{{ value }}</span>

    <span class="storeup act" v-if="storeUpId" @click="removeStoreUp">{{ name }}</span>
    <span class="storeup" v-else @click="addStoreUp">{{ name }}</span>
  </div>
</template>
