<script setup>
/**
 * @description 系统通知铃铛：个人通知列表，支持已读与删除
 */
import { ref, onMounted, onBeforeUnmount, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Bell } from '@element-plus/icons-vue'
import http from '@/utils/http'
import dayjs from 'dayjs'

const notices = ref([])
const loading = ref(false)
const visible = ref(false)
const sessionTable = localStorage.getItem('sessionTable') || ''

function getSessionAccount() {
  try {
    const userForm = JSON.parse(localStorage.getItem('userForm') || '{}')
    if (sessionTable === 'student' || sessionTable === 'xuesheng') {
      return userForm.studentNo || userForm.studentNumber || null
    }
    if (sessionTable === 'counselor') {
      return userForm.counselorAccount || localStorage.getItem('username') || null
    }
    if (sessionTable === 'academicAffairs' || sessionTable === 'academic_affairs') {
      return userForm.academicAccount || localStorage.getItem('username') || null
    }
  } catch (e) {}
  return localStorage.getItem('username') || null
}

function parseNoticeList(res) {
  const d = res?.data
  if (Array.isArray(d)) return d
  if (Array.isArray(d?.data)) return d.data
  return []
}

function getTargetUserId() {
  if (sessionTable === 'users') return null
  return getSessionAccount()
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

let refreshTimer = null
onMounted(() => {
  if (sessionTable) {
    fetchNotices()
    refreshTimer = setInterval(fetchNotices, 30000)
    window.addEventListener('system-notice-refresh', fetchNotices)
  }
})
onBeforeUnmount(() => {
  if (refreshTimer) clearInterval(refreshTimer)
  window.removeEventListener('system-notice-refresh', fetchNotices)
})
</script>

<template>
  <div class="notification-bell" v-if="sessionTable">
    <el-popover
      :visible="visible"
      placement="bottom-end"
      :width="420"
      trigger="click"
      @hide="visible = false"
    >
      <template #reference>
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
          <el-button circle size="small" @click="toggleVisible">
            <el-icon :size="18"><Bell /></el-icon>
          </el-button>
        </el-badge>
      </template>

      <div class="notice-list-wrapper" v-loading="loading">
        <div class="notice-header">
          <span class="notice-title">系统通知</span>
          <el-button text size="small" @click="fetchNotices">刷新</el-button>
        </div>
        <el-scrollbar max-height="360px">
          <div v-if="notices.length === 0" class="notice-empty">暂无通知</div>
          <div
            v-for="item in notices"
            :key="item.id"
            class="notice-item"
            :class="{ 'is-unread': isUnread(item) }"
          >
            <div class="notice-item-title">
              <el-tag size="small" :type="isUnread(item) ? 'warning' : 'info'">
                {{ item.title || '通知' }}
              </el-tag>
              <span class="notice-time">{{ formatTime(item.addTime) }}</span>
            </div>
            <div class="notice-item-content" v-html="item.content"></div>
            <div class="notice-item-actions">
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
          </div>
        </el-scrollbar>
      </div>
    </el-popover>
  </div>
</template>

<style scoped>
.notification-bell {
  display: flex;
  align-items: center;
  margin: 0 6px;
}
.notice-list-wrapper {
  min-height: 100px;
}
.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0 12px;
  border-bottom: 1px solid #eee;
  margin-bottom: 8px;
}
.notice-title {
  font-weight: bold;
  font-size: 15px;
}
.notice-empty {
  text-align: center;
  color: #999;
  padding: 30px 0;
}
.notice-item {
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;
}
.notice-item.is-unread {
  background: #fdf6ec;
  padding: 10px 8px;
  border-radius: 4px;
}
.notice-item:last-child {
  border-bottom: none;
}
.notice-item-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}
.notice-time {
  font-size: 12px;
  color: #999;
}
.notice-item-content {
  font-size: 13px;
  color: #666;
  line-height: 1.6;
}
.notice-item-actions {
  display: flex;
  justify-content: flex-end;
  gap: 4px;
  margin-top: 6px;
}
</style>
