<script setup>
/**
 * 单条异议的嵌入式聊天框（辅导员/管理端）
 */
import { ref, watch, onMounted, onBeforeUnmount, nextTick } from 'vue'
import http from '@/utils/http'

defineOptions({ inheritAttrs: false })

const props = defineProps({
  objection: {
    type: Object,
    required: true,
  },
  /** 父页面统一刷新计数，用于轮询 */
  refreshTick: {
    type: Number,
    default: 0,
  },
})

const messages = ref([])
const inputText = ref('')
const sending = ref(false)
const loading = ref(false)
const chatBoxRef = ref(null)

const sessionTable = localStorage.getItem('sessionTable') || ''
const myName = localStorage.getItem('username') || ''
const objectionId = () => props.objection?.id

async function loadChatHistory() {
  const id = objectionId()
  if (!id) return
  try {
    const res = await http.get(`/objectionChat/chatHistory/${id}`)
    messages.value = res.data || []
    await nextTick()
    const el = chatBoxRef.value
    if (el) el.scrollTop = el.scrollHeight
  } catch (e) {
    console.warn('load chat', e)
  }
}

async function sendMessage() {
  const text = inputText.value?.trim()
  if (!text) {
    ElMessage.warning('请输入消息')
    return
  }
  const id = objectionId()
  if (!id) return
  sending.value = true
  try {
    await http.post('/objectionChat/sendMessage', {
      objectionId: id,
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
  if (Number(data.objectionId) !== Number(objectionId())) return
  loadChatHistory()
}

async function refresh() {
  loading.value = true
  await loadChatHistory()
  loading.value = false
}

watch(
  () => props.refreshTick,
  () => {
    if (objectionId()) loadChatHistory()
  }
)

watch(
  () => props.objection?.id,
  () => refresh()
)

onMounted(() => {
  refresh()
  window.addEventListener('objection-chat-message', onWsMessage)
})

onBeforeUnmount(() => {
  window.removeEventListener('objection-chat-message', onWsMessage)
})

defineExpose({ refresh })
</script>

<template>
  <div class="objection-chat-panel" v-loading="loading">
    <div class="chat-box" ref="chatBoxRef">
      <div v-if="!messages.length" class="chat-empty">暂无消息，发送第一条回复学生</div>
      <div
        v-for="msg in messages"
        :key="msg.id"
        class="chat-item"
        :class="{ mine: msg.senderRole === sessionTable || msg.senderName === myName }"
      >
        <div class="chat-meta">
          <span class="chat-name">{{ msg.senderName }}</span>
          <span class="chat-role">{{ msg.senderRole === 'counselor' ? '辅导员' : '学生' }}</span>
          <span class="chat-time">{{ msg.sendTime }}</span>
        </div>
        <div class="chat-bubble">{{ msg.message }}</div>
      </div>
    </div>
    <div class="chat-input">
      <el-input
        v-model="inputText"
        type="textarea"
        :rows="2"
        placeholder="回复学生…"
        @keydown.enter.ctrl="sendMessage"
      />
      <el-button type="primary" :loading="sending" @click="sendMessage">发送</el-button>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.objection-chat-panel {
  margin-top: 8px;
}
.chat-box {
  height: 220px;
  overflow-y: auto;
  padding: 10px 12px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  margin-bottom: 10px;
}
.chat-empty {
  text-align: center;
  color: #94a3b8;
  padding: 32px 0;
  font-size: 13px;
}
.chat-item {
  margin-bottom: 10px;
  max-width: 88%;
  &.mine {
    margin-left: auto;
    text-align: right;
    .chat-bubble {
      background: #dcfce7;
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
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.04);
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
