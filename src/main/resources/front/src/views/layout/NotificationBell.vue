<script setup>
/**
 * @description 系统通知铃铛：个人通知列表，支持已读与删除
 */
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import http from '@/utils/http'
import dayjs from 'dayjs'

const notices = ref([])
const loading = ref(false)
const visible = ref(false)
const sessionTable = localStorage.getItem('sessionTable') || ''

function parseNoticeList(res) {
  const d = res?.data
  if (Array.isArray(d)) return d
  if (Array.isArray(d?.data)) return d.data
  return []
}

function getTargetUserId() {
  try {
    const userForm = JSON.parse(localStorage.getItem('userForm') || '{}')
    if (sessionTable === 'student') {
      return userForm.studentNo || userForm.studentNumber || null
    }
    if (sessionTable === 'counselor') {
      return userForm.counselorAccount || localStorage.getItem('username') || null
    }
    if (sessionTable === 'academicAffairs') {
      return userForm.academicAccount || localStorage.getItem('username') || null
    }
  } catch (e) {}
  return localStorage.getItem('username') || null
}

async function fetchNotices() {
  loading.value = true
  try {
    const params = {}
    const userId = getTargetUserId()
    if (userId) params.targetUserId = userId
    const res = await http({
      url: 'systemnotice/myNotices',
      method: 'get',
      params,
    })
    notices.value = parseNoticeList(res)
  } catch (e) {
    console.warn('获取通知失败:', e)
  }
  loading.value = false
}

const unreadCount = computed(() =>
  notices.value.filter((n) => !n.isRead || n.isRead === 0).length
)

function isUnread(item) {
  return !item.isRead || item.isRead === 0
}

async function markRead(item) {
  if (!isUnread(item)) return
  try {
    await http({ url: 'systemnotice/markRead', method: 'post', params: { id: item.id } })
    item.isRead = 1
    ElMessage.success('已标记为已读')
  } catch (e) {
    ElMessage.error('标记已读失败')
  }
}

async function removeNotice(item) {
  try {
    await http({ url: 'systemnotice/deleteNotice', method: 'post', params: { id: item.id } })
    notices.value = notices.value.filter((n) => n.id !== item.id)
    ElMessage.success('已删除')
  } catch (e) {
    ElMessage.error('删除失败')
  }
}

function toggleVisible() {
  visible.value = !visible.value
  if (visible.value) fetchNotices()
}

function formatTime(time) {
  if (!time) return ''
  const d = dayjs(time)
  return d.isValid() ? d.format('MM-DD HH:mm') : String(time)
}

onMounted(() => {
  if (sessionTable) {
    fetchNotices()
    setInterval(fetchNotices, 30000)
  }
})
</script>

<template>
  <div class="notification-bell" v-if="sessionTable">
    <el-popover
      :visible="visible"
      placement="bottom-end"
      :width="420"
      trigger="click"
      popper-class="notice-popover"
      @hide="visible = false"
    >
      <template #reference>
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
          <el-button class="bell-btn" circle @click="toggleVisible">
            <el-icon :size="18"><Bell /></el-icon>
          </el-button>
        </el-badge>
      </template>

      <div class="notice-panel" v-loading="loading">
        <div class="notice-panel-header">
          <span class="notice-panel-title">系统通知</span>
          <el-button text size="small" type="primary" @click="fetchNotices">刷新</el-button>
        </div>
        <el-scrollbar max-height="380px">
          <el-empty v-if="notices.length === 0" description="暂无通知" :image-size="64" />
          <article
            v-for="item in notices"
            :key="item.id"
            class="notice-panel-item"
            :class="{ 'is-unread': isUnread(item) }"
          >
            <div class="notice-panel-item-head">
              <span class="notice-panel-item-title">{{ item.title || '通知' }}</span>
              <span class="notice-panel-item-time">{{ formatTime(item.addTime) }}</span>
            </div>
            <div
              v-if="item.content"
              class="announcement-body notice-panel-item-body"
              v-html="item.content"
            ></div>
            <div class="notice-panel-item-actions">
              <el-button
                v-if="isUnread(item)"
                text
                size="small"
                type="primary"
                @click="markRead(item)"
              >
                已读
              </el-button>
              <el-button text size="small" type="danger" @click="removeNotice(item)">
                删除
              </el-button>
            </div>
          </article>
        </el-scrollbar>
      </div>
    </el-popover>
  </div>
</template>

<style scoped>
.notification-bell {
  display: flex;
  align-items: center;
}

.bell-btn {
  background: transparent !important;
  border: none !important;
  color: var(--btn-bg-color-, #2563eb) !important;
}

.bell-btn:hover {
  background: rgba(37, 99, 235, 0.08) !important;
}

.notice-panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  margin-bottom: 8px;
  border-bottom: 1px solid #e2e8f0;
}

.notice-panel-title {
  font-weight: 600;
  font-size: 15px;
  color: #0f172a;
}

.notice-panel-item {
  padding: 14px 0;
  border-bottom: 1px solid #f1f5f9;
}

.notice-panel-item.is-unread {
  background: #f8fafc;
  margin: 0 -8px;
  padding: 14px 8px;
  border-radius: 6px;
}

.notice-panel-item:last-child {
  border-bottom: none;
}

.notice-panel-item-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 8px;
}

.notice-panel-item-title {
  font-weight: 600;
  font-size: 14px;
  color: #1e293b;
  flex: 1;
}

.notice-panel-item-time {
  font-size: 12px;
  color: #94a3b8;
  flex: none;
}

.notice-panel-item-body {
  font-size: 13px;
  max-height: 120px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 4;
}

.notice-panel-item-actions {
  display: flex;
  justify-content: flex-end;
  gap: 4px;
  margin-top: 8px;
}
</style>
