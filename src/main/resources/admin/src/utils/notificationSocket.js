/**
 * @description 通知WebSocket，连接 /ws/notification?role=ROLE&userId=USERID
 */
import base from '@/utils/base'

let ws = null
let reconnectTimer = null
let reconnectAttempts = 0
const MAX_RECONNECT = 10
const RECONNECT_INTERVAL = 3000

let messageHandler = null
let currentRole = null
let currentUserId = null

const roleMap = {
  counselor: 'counselor',
  academicAffairs: 'academic_affairs',
  academic_affairs: 'academic_affairs',
  student: 'student',
  xuesheng: 'student',
  users: 'users',
}

function getWsUrl(role, userId) {
  let baseUrl = base.get().url
  baseUrl = baseUrl.replace(/^http/, 'ws')
  if (baseUrl.endsWith('/')) {
    baseUrl = baseUrl.slice(0, -1)
  }
  const wsRole = roleMap[role] || role
  let url = `${baseUrl}/ws/notification?role=${wsRole}`
  if (userId) {
    url += `&userId=${encodeURIComponent(userId)}`
  }
  return url
}

function connect(role, onMessage, userId) {
  messageHandler = onMessage
  currentRole = role
  currentUserId = userId || null
  const url = getWsUrl(role, userId)

  try {
    ws = new WebSocket(url)
    ws.onopen = () => {
      console.log('[通知] WebSocket 连接成功, role:', role, userId ? ', userId:' + userId : '')
      reconnectAttempts = 0
    }
    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        if (messageHandler) {
          messageHandler(data)
        }
      } catch (e) {
        console.warn('[通知] 消息解析失败:', e)
      }
    }
    ws.onerror = () => {
      console.error('[通知] WebSocket 错误')
    }
    ws.onclose = () => {
      console.log('[通知] WebSocket 关闭')
      ws = null
      scheduleReconnect()
    }
  } catch (e) {
    console.error('[通知] WebSocket 连接失败:', e)
    scheduleReconnect()
  }
}

function scheduleReconnect() {
  if (reconnectAttempts >= MAX_RECONNECT) {
    console.warn('[通知] 重连次数已达上限，停止重连')
    return
  }
  reconnectTimer = setTimeout(() => {
    reconnectAttempts++
    console.log(`[通知] 尝试重连 (${reconnectAttempts}/${MAX_RECONNECT})`)
    connect(currentRole, messageHandler, currentUserId)
  }, RECONNECT_INTERVAL)
}

function disconnect() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
  if (ws) {
    ws.close(1000)
    ws = null
  }
  messageHandler = null
  currentRole = null
  currentUserId = null
}

export { connect, disconnect }
