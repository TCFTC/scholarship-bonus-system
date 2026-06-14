<template>
  <div class="ai-chat-wrapper">
    <div class="ai-chat-float-btn" @click="toggleChat" :class="{ active: visible }">
      <el-icon :size="24">
        <ChatDotRound v-if="!visible" />
        <Close v-else />
      </el-icon>
      <span v-if="!visible" class="btn-text">AI助手</span>
    </div>

    <transition name="slide-up">
      <div v-if="visible" class="ai-chat-panel">
        <div class="ai-chat-header">
          <div class="header-left">
            <el-icon :size="20"><ChatDotRound /></el-icon>
            <span>智能问答助手</span>
          </div>
          <div class="header-actions">
            <span class="new-chat-btn" @click="startNewChat" title="开始新对话">新对话</span>
            <el-icon class="close-icon" :size="18" @click="visible = false"><Close /></el-icon>
          </div>
        </div>

        <div class="ai-chat-body" ref="chatBody" @click="onChatBodyClick">
          <div class="ai-welcome" v-if="messages.length === 0">
            <div class="welcome-icon">🤖</div>
            <div class="welcome-text">你好！我是校园奖助学金智能助手</div>
            <div class="welcome-sub">可以问我关于审核流程、管理操作等问题</div>
          </div>

          <div v-for="(msg, idx) in messages" :key="idx" :class="['msg-row', msg.role]">
            <div class="msg-avatar">
              <span v-if="msg.role === 'user'">我</span>
              <span v-else>AI</span>
            </div>
            <div class="msg-bubble" v-html="formatMsg(msg.content)"></div>
          </div>

          <div v-if="loading" class="msg-row assistant">
            <div class="msg-avatar"><span>AI</span></div>
            <div class="msg-bubble typing">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>

        <div class="ai-quick-questions" v-if="messages.length === 0">
          <span v-for="q in quickQuestions" :key="q" @click="send(q)" class="quick-tag">{{ q }}</span>
        </div>

        <div class="ai-chat-footer">
          <el-input
            v-model="input"
            placeholder="输入您的问题..."
            @keyup.enter="send()"
            :disabled="loading"
            size="small"
          />
          <el-button type="primary" size="small" @click="send()" :disabled="loading || !input.trim()">
            <el-icon :size="16"><Promotion /></el-icon>
          </el-button>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import http from '@/utils/http'

const visible = ref(false)
const input = ref('')
const loading = ref(false)
const messages = ref([])
const chatBody = ref(null)

function getSessionStorageKey() {
  const token = localStorage.getItem('Token') || 'guest'
  return `aiChatSessionId:${token.slice(0, 16)}`
}

function getOrCreateSessionId() {
  const key = getSessionStorageKey()
  let id = sessionStorage.getItem(key)
  if (!id) {
    id = typeof crypto !== 'undefined' && crypto.randomUUID
      ? crypto.randomUUID()
      : `sess-${Date.now()}-${Math.random().toString(36).slice(2)}`
    sessionStorage.setItem(key, id)
  }
  return id
}

const sessionId = ref(getOrCreateSessionId())

function startNewChat() {
  sessionStorage.removeItem(getSessionStorageKey())
  sessionId.value = getOrCreateSessionId()
  messages.value = []
}

const quickQuestions = [
  '奖学金申请需要什么条件？',
  '审核流程是怎样的？',
  '辅导员如何审核申请？',
  '如何查看统计数据？',
]

function toggleChat() {
  visible.value = !visible.value
  if (visible.value) nextTick(() => scrollBottom())
}

const DOWNLOAD_API_RE = /\/springboot\/ai\/(?:export|transcript)\/download\?[^\s<]+/gi
const DOWNLOAD_UPLOAD_RE = /\/springboot\/upload\/(?:transcript|application|disciplinary|project|class_top|warning)_[^\s<]+\.(xlsx|pdf)/gi

function escapeHtml(text) {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
}

function toDownloadLink(url, label) {
  if (!label) {
    label = url.toLowerCase().includes('.pdf') ? '点击下载 PDF 成绩单' : '点击下载成绩单'
  }
  const safe = escapeHtml(url)
  return `<a href="javascript:void(0)" class="ai-download-link" data-download-url="${safe}">${label}</a>`
}

function formatMsg(text) {
  if (!text || typeof text !== 'string') return ''
  let html = escapeHtml(text).replace(/\n/g, '<br>')
  html = html.replace(DOWNLOAD_API_RE, (m) => toDownloadLink(m))
  html = html.replace(DOWNLOAD_UPLOAD_RE, (m) => toDownloadLink(m, '点击下载'))
  return html
}

function onChatBodyClick(e) {
  const link = e.target.closest?.('.ai-download-link')
  if (!link) return
  e.preventDefault()
  const url = link.getAttribute('data-download-url')
  if (url) downloadTranscriptFile(url)
}

async function downloadTranscriptFile(url) {
  try {
    if (url.includes('/ai/transcript/download') || url.includes('/ai/export/download')) {
      const u = new URL(url, window.location.origin)
      const file = u.searchParams.get('file')
      const name = u.searchParams.get('name')
      const apiPath = url.includes('/ai/export/download') ? '/ai/export/download' : '/ai/transcript/download'
      const blob = await http.get(apiPath, {
        params: { file, name },
        responseType: 'blob',
      })
      const fileName = decodeURIComponent(name || file || '成绩单')
      triggerBlobDownload(blob, fileName)
      return
    }
    if (url.includes('/upload/')) {
      window.open(url, '_blank')
      return
    }
    ElMessage.warning('无法识别的下载地址')
  } catch (err) {
    ElMessage.error(err?.msg || '下载失败，请确认已登录且有权限')
  }
}

function triggerBlobDownload(blob, fileName) {
  const objectUrl = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = objectUrl
  a.download = fileName
  a.click()
  URL.revokeObjectURL(objectUrl)
}

function scrollBottom() {
  nextTick(() => {
    if (chatBody.value) chatBody.value.scrollTop = chatBody.value.scrollHeight
  })
}

async function send(msg) {
  const text = (msg || input.value).trim()
  if (!text || loading.value) return

  messages.value.push({ role: 'user', content: text })
  input.value = ''
  loading.value = true
  scrollBottom()

  try {
    const res = await http.post('/ai/chat', { message: text, sessionId: sessionId.value })
    if (res.code === 0) {
      if (res.data?.sessionId) {
        sessionId.value = res.data.sessionId
        sessionStorage.setItem(getSessionStorageKey(), res.data.sessionId)
      }
      const content = typeof res.data === 'string' ? res.data : (res.data.content || JSON.stringify(res.data))
      messages.value.push({ role: 'assistant', content })
    } else {
      messages.value.push({ role: 'assistant', content: '抱歉，AI 服务暂时不可用，请稍后再试。' })
    }
  } catch {
    const faqRes = await http.get('/ai/faq')
    if (faqRes.code === 0) {
      const match = faqRes.data.find(f => text.includes(f.question.substring(0, 6)))
      if (match) {
        messages.value.push({ role: 'assistant', content: match.answer })
        return
      }
    }
    messages.value.push({ role: 'assistant', content: '网络异常，请稍后再试。' })
  } finally {
    loading.value = false
    scrollBottom()
  }
}
</script>

<style scoped>
.ai-chat-wrapper { position: fixed; right: 24px; bottom: 24px; z-index: 9999; }
.ai-chat-float-btn {
  width: 56px; height: 56px; border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff; display: flex; flex-direction: column;
  align-items: center; justify-content: center; cursor: pointer;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4); transition: all 0.3s;
}
.ai-chat-float-btn:hover { transform: scale(1.08); box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6); }
.ai-chat-float-btn.active { background: #fff; color: #666; box-shadow: 0 2px 10px rgba(0,0,0,0.15); }
.btn-text { font-size: 10px; margin-top: -2px; }

.ai-chat-panel {
  position: absolute; right: 0; bottom: 68px;
  width: 380px; height: 520px; background: #fff;
  border-radius: 12px; box-shadow: 0 8px 40px rgba(0,0,0,0.15);
  display: flex; flex-direction: column; overflow: hidden;
}
.ai-chat-header {
  display: flex; align-items: center; justify-content: space-between;
  padding: 14px 16px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff;
}
.header-left { display: flex; align-items: center; gap: 8px; font-size: 15px; font-weight: 500; }
.header-actions { display: flex; align-items: center; gap: 10px; }
.new-chat-btn { font-size: 12px; cursor: pointer; opacity: 0.9; }
.new-chat-btn:hover { opacity: 1; text-decoration: underline; }
.close-icon { cursor: pointer; opacity: 0.8; }
.close-icon:hover { opacity: 1; }

.ai-chat-body { flex: 1; overflow-y: auto; padding: 16px; background: #f5f7fa; }
.ai-welcome { text-align: center; padding: 30px 0; }
.welcome-icon { font-size: 48px; margin-bottom: 12px; }
.welcome-text { font-size: 16px; font-weight: 600; color: #333; }
.welcome-sub { font-size: 13px; color: #999; margin-top: 6px; }

.msg-row { display: flex; gap: 8px; margin-bottom: 14px; }
.msg-row.user { flex-direction: row-reverse; }
.msg-avatar {
  width: 32px; height: 32px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  font-size: 12px; font-weight: 600; flex-shrink: 0;
}
.msg-row.user .msg-avatar { background: #667eea; color: #fff; }
.msg-row.assistant .msg-avatar { background: #e8ecf4; color: #666; }

.msg-bubble {
  max-width: 75%; padding: 10px 14px; border-radius: 10px;
  font-size: 14px; line-height: 1.6; word-break: break-all;
}
.msg-row.user .msg-bubble { background: linear-gradient(135deg, #667eea, #764ba2); color: #fff; }
.msg-row.assistant .msg-bubble { background: #fff; color: #333; box-shadow: 0 1px 2px rgba(0,0,0,0.06); }

.msg-bubble :deep(.ai-download-link) {
  display: inline-block;
  margin-top: 6px;
  padding: 4px 12px;
  background: #f0f2ff;
  color: #667eea;
  border-radius: 6px;
  font-weight: 500;
  text-decoration: none;
}
.msg-bubble :deep(.ai-download-link:hover) {
  background: #e0e3ff;
  text-decoration: underline;
}

.msg-bubble.typing span {
  display: inline-block; width: 8px; height: 8px; border-radius: 50%;
  background: #999; margin: 0 2px; animation: typing 1.4s infinite;
}
.msg-bubble.typing span:nth-child(2) { animation-delay: 0.2s; }
.msg-bubble.typing span:nth-child(3) { animation-delay: 0.4s; }
@keyframes typing {
  0%,60%,100% { opacity: 0.3; transform: scale(0.8); }
  30% { opacity: 1; transform: scale(1); }
}

.ai-quick-questions { display: flex; flex-wrap: wrap; gap: 6px; padding: 10px 16px; background: #fff; border-top: 1px solid #eee; }
.quick-tag { padding: 4px 12px; background: #f0f2ff; color: #667eea; border-radius: 14px; font-size: 12px; cursor: pointer; }
.quick-tag:hover { background: #e0e3ff; }

.ai-chat-footer { display: flex; gap: 8px; padding: 10px 16px; background: #fff; border-top: 1px solid #eee; }

.slide-up-enter-active, .slide-up-leave-active { transition: all 0.3s ease; }
.slide-up-enter-from, .slide-up-leave-to { opacity: 0; transform: translateY(20px); }
</style>
