<script setup>
/**
 * 后台评论专页（评议投票 / 奖助学金项目等）
 */
import '@/style/list.scss'
import { ref, provide, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import TabDiscuss from '@/components/TabItem/components/TabDiscuss.vue'
import tableConfigs from '@/utils/tableConfigs'
import { getDetailAPI } from '@/api/list'

const route = useRoute()
const router = useRouter()

const segment = (route.path || '').split('/').filter(Boolean).pop() || ''
const sourceTableName = segment.replace(/^discuss/, '') || 'reviewVote'
const meta = {
  reviewVote: { back: '/reviewVote', label: '评议投票' },
  businessInfo: { back: '/businessInfo', label: '奖助学金项目' },
}
const cfg = meta[sourceTableName] || { back: `/${sourceTableName}`, label: '业务' }

const refId = route.query.refid
const tableConfig = tableConfigs[sourceTableName]
const { table } = tableConfig
const detailConfig = tableConfig.detailConfig || {}
const titleName = detailConfig.titleName || 'businessName'

const data = ref({ id: refId })
const itemTitle = ref('')

function backEvent() {
  router.push(cfg.back)
}

async function loadSource() {
  if (!refId) {
    ElMessage.warning('缺少记录 ID')
    return
  }
  try {
    const res = await getDetailAPI(sourceTableName, refId)
    data.value = { ...res.data, id: refId }
    itemTitle.value =
      res.data[titleName] ||
      res.data.businessName ||
      res.data.studentName ||
      res.data.title ||
      cfg.label
  } catch (e) {
    ElMessage.error('加载失败')
  }
}

onMounted(loadSource)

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
  <div class="discuss-page">
    <div class="discuss-page-toolbar">
      <el-button @click="backEvent">返回{{ cfg.label }}</el-button>
    </div>

    <div class="discuss-page-card" v-if="refId">
      <div class="discuss-page-head">
        <h2 class="discuss-page-title">{{ itemTitle }} · 全部评论</h2>
        <p class="discuss-page-desc">共 {{ data.discussCount || 0 }} 条评论，支持回复与点赞</p>
      </div>
      <TabDiscuss :data="data" />
    </div>

    <el-empty v-else :description="`请从${cfg.label}列表点击「查看评论」进入`" />
  </div>
</template>

<style scoped>
.discuss-page {
  max-width: 720px;
  margin: 0 auto;
  padding: 16px;
}
.discuss-page-toolbar {
  margin-bottom: 12px;
}
.discuss-page-card {
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}
.discuss-page-head {
  margin-bottom: 16px;
}
.discuss-page-title {
  margin: 0 0 8px;
  font-size: 18px;
}
.discuss-page-desc {
  margin: 0;
  color: #909399;
  font-size: 13px;
}
</style>
