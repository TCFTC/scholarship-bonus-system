<script setup>
/**
 * 辅导员异议申诉页：一个异议对应一个聊天框
 */
import '@/style/list.scss'
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { getPageAPI } from '@/api/list'
import ObjectionChatPanel from '@/components/ObjectionChatPanel.vue'

defineOptions({ inheritAttrs: false })

const loading = ref(false)
const objectionList = ref([])
const searchTitle = ref('')
const searchStudent = ref('')
const refreshTick = ref(0)
let pollTimer = null

async function fetchObjections() {
  loading.value = true
  try {
    const params = {
      page: 1,
      limit: 100,
      sort: 'id',
      order: 'desc',
    }
    if (searchTitle.value?.trim()) params.title = `%${searchTitle.value.trim()}%`
    if (searchStudent.value?.trim()) {
      params.studentName = `%${searchStudent.value.trim()}%`
    }
    const res = await getPageAPI('objectionInfo', params)
    objectionList.value = res.data?.list || []
  } catch (e) {
    ElMessage.error(e.msg || e.message || '加载异议列表失败')
  }
  loading.value = false
}

function refreshAllChats() {
  refreshTick.value++
}

function startPolling() {
  stopPolling()
  pollTimer = setInterval(() => {
    refreshTick.value++
  }, 4000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

onMounted(() => {
  fetchObjections()
  startPolling()
})

onBeforeUnmount(() => {
  stopPolling()
})
</script>

<template>
  <div class="objection-appeal-page">
    <div class="page-toolbar">
      <el-input
        v-model="searchTitle"
        clearable
        placeholder="按标题搜索"
        style="width: 200px"
        @keyup.enter="fetchObjections"
      />
      <el-input
        v-model="searchStudent"
        clearable
        placeholder="按学生姓名搜索"
        style="width: 180px"
        @keyup.enter="fetchObjections"
      />
      <el-button type="primary" @click="fetchObjections">查询</el-button>
      <el-button @click="refreshAllChats">刷新对话</el-button>
    </div>

    <div v-loading="loading" class="appeal-list">
      <el-empty v-if="!loading && !objectionList.length" description="暂无学生异议申诉" />

      <el-card
        v-for="item in objectionList"
        :key="item.id"
        class="appeal-card"
        shadow="hover"
      >
        <template #header>
          <div class="card-head">
            <div class="card-title">
              <span class="title-text">{{ item.title || '未命名异议' }}</span>
              <el-tag v-if="item.auditStatus" size="small" type="info">{{ item.auditStatus }}</el-tag>
            </div>
            <div class="card-meta">
              <span>{{ item.studentName }}（{{ item.studentNo }}）</span>
              <span v-if="item.className"> · {{ item.className }}</span>
              <span v-if="item.appealTime"> · {{ item.appealTime }}</span>
            </div>
            <p v-if="item.appealMaterial" class="appeal-material">{{ item.appealMaterial }}</p>
          </div>
        </template>

        <ObjectionChatPanel :objection="item" :refresh-tick="refreshTick" />
      </el-card>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.objection-appeal-page {
  padding: 0 4px 24px;
}
.page-toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 16px;
  align-items: center;
}
.appeal-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.appeal-card {
  :deep(.el-card__header) {
    padding: 12px 16px;
    background: #fafbfc;
  }
}
.card-head {
  .card-title {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 6px;
  }
  .title-text {
    font-size: 15px;
    font-weight: 600;
    color: #0f172a;
  }
  .card-meta {
    font-size: 13px;
    color: #64748b;
  }
  .appeal-material {
    margin: 8px 0 0;
    font-size: 13px;
    color: #475569;
    line-height: 1.5;
    padding: 8px 10px;
    background: #fff;
    border-radius: 6px;
    border: 1px solid #e2e8f0;
  }
}
</style>
