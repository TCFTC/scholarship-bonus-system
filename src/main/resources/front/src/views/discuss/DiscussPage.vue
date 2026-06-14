<script setup>
/**
 * 业务评论专页（评议投票 / 奖助学金项目等，按路由 discuss{tableName} 区分）
 */
import '@/style/list.scss'

import { ref, provide, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import BreadCrumb from '@/views/list/BreadCrumb.vue'
import TabDiscuss from '@/components/TabItem/components/TabDiscuss.vue'

import tableConfigs from '@/utils/tableConfigs'
import { getDetailAPI } from '@/api/list'
import { resolveDiscussSource } from '@/utils/discussPage.js'

const route = useRoute()
const router = useRouter()

const { sourceTableName, listPath, emptyHint, pageDesc, discussPath } = resolveDiscussSource(route)
const refId = route.query.refid

const tableConfig = tableConfigs[sourceTableName]
const { table, comments } = tableConfig
const detailConfig = tableConfig.detailConfig || {}
const titleName = detailConfig.titleName || 'title'

const data = ref({ id: refId })
const itemTitle = ref('')

const homePath = ref('/index/home')
const second = ref({
  path: listPath,
  title: comments,
})
const lastTitle = computed(() =>
  itemTitle.value ? `${itemTitle.value} · 评论` : '查看评论'
)

function backEvent() {
  router.back()
}

async function loadSource() {
  if (!refId) {
    ElMessage.warning('缺少记录 ID')
    return
  }
  try {
    const res = await getDetailAPI(sourceTableName, refId)
    data.value = { ...res.data, id: refId }
    itemTitle.value = res.data[titleName] || res.data.businessName || res.data.title || ''
  } catch (e) {
    ElMessage.error('加载信息失败')
  }
}

onMounted(loadSource)

provide('header', {
  homePath,
  second,
  lastTitle,
  backEvent,
})

provide('detail', {
  tableName: sourceTableName,
  table,
  id: refId,
  data,
  detailEvent: () => {},
  moreEvent: () => {},
})
</script>

<template>
  <div class="discuss-page list-page" :data-key="discussPath">
    <BreadCrumb />

    <div class="discuss-page-card" v-if="refId">
      <div class="discuss-page-head">
        <h2 class="discuss-page-title">{{ itemTitle || '评论' }}</h2>
        <p class="discuss-page-desc">{{ pageDesc }}</p>
      </div>
      <TabDiscuss :data="data" />
    </div>

    <el-empty v-else :description="emptyHint" />
  </div>
</template>

<style scoped>
.discuss-page {
  max-width: 960px;
  margin: 0 auto;
  padding-bottom: 32px;
}

.discuss-page-card {
  margin-top: 16px;
  padding: 24px;
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.06);
}

.discuss-page-head {
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}

.discuss-page-title {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 600;
  color: #0f172a;
}

.discuss-page-desc {
  margin: 0;
  font-size: 14px;
  color: #64748b;
}
</style>
