<script setup>
/**
 * 评议投票异议申诉：创建/关联异议 + 与辅导员实时对话
 */
import { ref, watch, onMounted, onBeforeUnmount, nextTick } from 'vue'
import { getListAPI, addAPI } from '@/api/list'
import http from '@/utils/http'
import dayjs from 'dayjs'

defineOptions({ inheritAttrs: false })

const visible = defineModel()
const props = defineProps({
  data: {
    type: Object,
    default: () => ({}),
  },
  /** 从「公示与备案」进入时为 true，强制纳入公示期反馈 */
  publicityMode: {
    type: Boolean,
    default: false,
  },
})
const emits = defineEmits(['fetchData'])

const reviewVoteRow = ref(null)
const objectionId = ref(null)
const objectionInfo = ref(null)
const messages = ref([])
const inputText = ref('')
const sending = ref(false)
const loading = ref(false)
const creating = ref(false)
const appealMaterial = ref('')
const chatBoxRef = ref(null)
const activePublicity = ref(null)
let pollTimer = null

const sessionTable = localStorage.getItem('sessionTable') || 'student'
const myName = localStorage.getItem('username') || ''
const myRole = sessionTable

function getStudentNo() {
  try {
    const uf = JSON.parse(localStorage.getItem('userForm') || '{}')
    return uf.studentNo || uf.studentNumber || localStorage.getItem('username') || ''
  } catch (e) {
    return localStorage.getItem('username') || ''
  }
}

async function loadActivePublicity() {
  try {
    const res = await http({ url: 'publicityPeriod/active', method: 'get' })
    activePublicity.value = res.data || null
  } catch {
    activePublicity.value = null
  }
}

async function findObjection() {
  if (!reviewVoteRow.value) return
  loading.value = true
  try {
    const params = {
      page: 1,
      limit: 5,
      studentNo: getStudentNo(),
      sort: 'id',
      order: 'desc',
    }
    if (props.publicityMode && activePublicity.value?.id) {
      params.publicityPeriodId = activePublicity.value.id
      params.feedbackSource = '公示期反馈'
    } else {
      params.title = reviewVoteRow.value.title
    }
    const res = await getListAPI('objectionInfo', params)
    const row = res.data?.list?.[0]
    if (row) {
      objectionId.value = row.id
      objectionInfo.value = row
      await loadChatHistory()
      startPolling()
    } else {
      objectionId.value = null
      objectionInfo.value = null
      messages.value = []
    }
  } catch (e) {
    ElMessage.error(e.msg || e.message || '加载异议信息失败')
  }
  loading.value = false
}

async function createObjection() {
  if (!appealMaterial.value?.trim()) {
    ElMessage.warning('请填写申诉说明')
    return
  }
  if (props.publicityMode && !activePublicity.value?.id) {
    ElMessage.warning('当前不在公示期内，无法提交公示反馈')
    return
  }
  creating.value = true
  try {
    const row = reviewVoteRow.value
    const uf = JSON.parse(localStorage.getItem('userForm') || '{}')
    const payload = {
      title: row.title,
      studentNo: getStudentNo(),
      studentName: row.studentName || uf.studentName || myName,
      department: row.department || uf.department || uf.yuanxi || '',
      className: row.className || uf.className || uf.banji || '',
      avatar: row.avatar || uf.avatar || uf.touxiang || '',
      counselorAccount: row.counselorAccount || uf.counselorAccount || '',
      counselorName: row.counselorName || uf.counselorName || '',
      appealMaterial: appealMaterial.value.trim(),
      appealTime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
    }
    if (props.publicityMode || activePublicity.value?.id) {
      payload.publicityPeriodId = activePublicity.value?.id
      payload.feedbackSource = '公示期反馈'
    }
    await addAPI('objectionInfo', payload)
    await findObjection()
    const tip = payload.feedbackSource === '公示期反馈'
      ? '已提交至公示期反馈，教务处可在「公示与备案」中查看，您也可与辅导员在线沟通'
      : '异议已提交，可与辅导员在线沟通'
    ElMessage.success(tip)
    appealMaterial.value = ''
    emits('fetchData')
  } catch (e) {
    ElMessage.error(e.msg || e.message || '提交失败')
  }
  creating.value = false
}

async function loadChatHistory() {
  if (!objectionId.value) return
  try {
    const res = await http.get(`/objectionChat/chatHistory/${objectionId.value}`)
    messages.value = res.data || []
    await nextTick()
    scrollToBottom()
  } catch (e) {
    console.warn('load chat', e)
  }
}

function scrollToBottom() {
  const el = chatBoxRef.value
  if (el) el.scrollTop = el.scrollHeight
}

async function sendMessage() {
  const text = inputText.value?.trim()
  if (!text) {
    ElMessage.warning('请输入消息')
    return
  }
  if (!objectionId.value) {
    ElMessage.warning('请先提交异议申诉')
    return
  }
  sending.value = true
  try {
    await http.post('/objectionChat/sendMessage', {
      objectionId: objectionId.value,
      message: text,
    })
    inputText.value = ''
    await loadChatHistory()
  } catch (e) {
    ElMessage.error(e.msg || e.message || '发送失败')
  }
  sending.value = false
}

function onWsMessage(event) {
  const data = event.detail
  if (data?.type !== 'OBJECTION_CHAT') return
  if (Number(data.objectionId) !== Number(objectionId.value)) return
  loadChatHistory()
}

function startPolling() {
  stopPolling()
  pollTimer = setInterval(() => {
    if (visible.value && objectionId.value) loadChatHistory()
  }, 4000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

watch(
  () => props.data?.reviewVoteRow,
  row => {
    reviewVoteRow.value = row || null
    if (visible.value && row) findObjection()
  },
  { immediate: true }
)

watch(visible, async v => {
  if (v) {
    await loadActivePublicity()
    if (reviewVoteRow.value) findObjection()
    window.addEventListener('objection-chat-message', onWsMessage)
  } else {
    stopPolling()
    window.removeEventListener('objection-chat-message', onWsMessage)
  }
})

onBeforeUnmount(() => {
  stopPolling()
  window.removeEventListener('objection-chat-message', onWsMessage)
})
</script>

<template>
  <div class="objection-appeal-dialog" v-loading="loading">
    <div v-if="reviewVoteRow" class="appeal-head">
      <h4>{{ reviewVoteRow.title }}</h4>
      <p class="appeal-meta">
        辅导员：{{ reviewVoteRow.counselorName || reviewVoteRow.counselorAccount || '—' }}
        <span v-if="objectionInfo?.auditStatus"> · 状态：{{ objectionInfo.auditStatus }}</span>
        <el-tag v-if="objectionInfo?.feedbackSource === '公示期反馈' || activePublicity" type="success" size="small" style="margin-left: 6px">
          公示期反馈
        </el-tag>
      </p>
    </div>

    <el-alert
      v-if="activePublicity && !objectionId"
      type="success"
      :closable="false"
      show-icon
      class="publicity-hint"
      :title="`当前公示中：${activePublicity.title}`"
      description="您提交的异议申诉将同步纳入教务处「公示与备案」的公示期反馈列表。"
    />

    <template v-if="!objectionId">
      <el-alert
        v-if="!activePublicity && publicityMode"
        type="warning"
        :closable="false"
        show-icon
        title="当前不在公示期内"
        description="仍可按日常异议提交；公示期开始后由系统自动归类为公示反馈。"
      />
      <el-alert
        v-else-if="!publicityMode"
        type="info"
        :closable="false"
        show-icon
        title="尚未提交异议"
        description="请填写申诉说明后提交，提交后可与辅导员实时对话。"
      />
      <el-form label-width="88px" class="appeal-form">
        <el-form-item label="申诉说明" required>
          <el-input
            v-model="appealMaterial"
            type="textarea"
            :rows="4"
            maxlength="500"
            show-word-limit
            placeholder="请描述异议理由…"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="creating" @click="createObjection">提交异议</el-button>
        </el-form-item>
      </el-form>
    </template>

    <template v-else>
      <div class="chat-box" ref="chatBoxRef">
        <div v-if="!messages.length" class="chat-empty">暂无消息，发送第一条与辅导员沟通</div>
        <div
          v-for="msg in messages"
          :key="msg.id"
          class="chat-item"
          :class="{ mine: msg.senderRole === myRole || msg.senderName === myName }"
        >
          <div class="chat-meta">
            <span class="chat-name">{{ msg.senderName }}</span>
            <span class="chat-role">{{ msg.senderRole === 'counselor' ? '辅导员' : '学生' }}</span>
            <span class="chat-time">{{ msg.sendTime || msg.addTime }}</span>
          </div>
          <div class="chat-bubble">{{ msg.message }}</div>
        </div>
      </div>
      <div class="chat-input">
        <el-input
          v-model="inputText"
          type="textarea"
          :rows="2"
          placeholder="输入消息，与辅导员实时沟通…"
          @keydown.enter.ctrl="sendMessage"
        />
        <el-button type="primary" :loading="sending" @click="sendMessage">发送</el-button>
      </div>
    </template>
  </div>
</template>

<style lang="scss" scoped>
.objection-appeal-dialog {
  min-height: 320px;
}
.appeal-head {
  margin-bottom: 12px;
  h4 {
    margin: 0 0 4px;
    font-size: 16px;
    color: #0f172a;
  }
}
.appeal-meta {
  margin: 0;
  font-size: 13px;
  color: #64748b;
}
.publicity-hint {
  margin-bottom: 12px;
}
.appeal-form {
  margin-top: 16px;
}
.chat-box {
  height: 280px;
  overflow-y: auto;
  padding: 12px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  margin-bottom: 12px;
}
.chat-empty {
  text-align: center;
  color: #94a3b8;
  padding: 40px 0;
  font-size: 14px;
}
.chat-item {
  margin-bottom: 12px;
  max-width: 85%;
  &.mine {
    margin-left: auto;
    text-align: right;
    .chat-bubble {
      background: #dbeafe;
    }
  }
}
.chat-meta {
  font-size: 12px;
  color: #64748b;
  margin-bottom: 4px;
  .chat-name {
    font-weight: 600;
    color: #334155;
    margin-right: 6px;
  }
}
.chat-bubble {
  display: inline-block;
  padding: 8px 12px;
  background: #fff;
  border-radius: 8px;
  text-align: left;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.05);
}
.chat-input {
  display: flex;
  gap: 8px;
  align-items: flex-end;
  .el-textarea {
    flex: 1;
  }
}
</style>
