import Vue from 'vue'
import { getInboxCounts, getInboxTicket, inboxSocketUrl } from '@/api/inbox'

const emptyCounts = () => ({ likes: 0, comments: 0, messages: 0 })
export const inboxState = Vue.observable({ status: 'idle', counts: emptyCounts() })

const listeners = new Set()
const pending = new Map()
let active = false
let generation = 0
let socket
let retryTimer
let heartbeat
let countTimer
let attempts = 0
let countSequence = 0
let lastSeen = 0

export function subscribeInbox(listener) {
  listeners.add(listener)
  return () => listeners.delete(listener)
}

export function refreshInboxCounts() {
  if (!active) return
  const version = generation
  const sequence = ++countSequence
  getInboxCounts().then(({ data }) => {
    if (active && generation === version && countSequence === sequence && data) inboxState.counts = data
  }).catch(() => {})
}

function scheduleCounts() {
  if (!active || countTimer) return
  countTimer = setTimeout(() => {
    countTimer = null
    refreshInboxCounts()
  }, 250)
}

function settle(clientId, error, message) {
  const op = pending.get(clientId)
  if (!op) return
  clearTimeout(op.timer)
  pending.delete(clientId)
  if (error) op.reject(new Error(error))
  else op.resolve(message)
}

function failPending(message) {
  pending.forEach((op, id) => settle(id, message))
}

function retry(version) {
  if (!active || version !== generation) return
  inboxState.status = 'offline'
  clearTimeout(retryTimer)
  const delay = Math.min(30000, 1000 * (2 ** Math.min(attempts++, 5)))
  retryTimer = setTimeout(connect, delay)
}

async function connect() {
  if (!active) return
  const version = generation
  inboxState.status = 'connecting'
  try {
    const response = await getInboxTicket()
    if (!active || generation !== version) return
    if (!response.success) {
      inboxState.status = 'expired'
      return
    }
    const ws = new WebSocket(inboxSocketUrl(response.data.ticket))
    socket = ws
    const current = () => active && generation === version && socket === ws
    const opening = setTimeout(() => {
      if (current() && inboxState.status === 'connecting') ws.close()
    }, 10000)
    ws.onmessage = event => {
      if (!current()) return
      let frame
      try { frame = JSON.parse(event.data) } catch (error) { return }
      lastSeen = Date.now()
      if (frame.type === 'ready') {
        clearTimeout(opening)
        inboxState.status = 'online'
        attempts = 0
        refreshInboxCounts()
        clearInterval(heartbeat)
        heartbeat = setInterval(() => {
          if (!current() || ws.readyState !== WebSocket.OPEN) return
          if (Date.now() - lastSeen > 55000) ws.close()
          else ws.send(JSON.stringify({ type: 'ping' }))
        }, 25000)
      } else if (frame.type === 'ack' || frame.type === 'error') {
        settle(frame.clientId, frame.type === 'error' ? frame.error || '发送失败' : null, frame.message)
      } else if (frame.type === 'notice' || frame.type === 'message' || frame.type === 'read') {
        scheduleCounts()
      }
      listeners.forEach(listener => listener(frame))
    }
    ws.onclose = () => {
      clearTimeout(opening)
      if (!current()) return
      clearInterval(heartbeat)
      socket = null
      failPending('连接已断开, 请重试')
      retry(version)
    }
  } catch (error) {
    retry(version)
  }
}

export function startInbox() {
  if (active) return
  active = true
  generation++
  attempts = 0
  refreshInboxCounts()
  connect()
}

export function stopInbox() {
  if (!active) return
  active = false
  generation++
  clearTimeout(retryTimer)
  clearTimeout(countTimer)
  clearInterval(heartbeat)
  countTimer = null
  if (socket) socket.close()
  socket = null
  failPending('消息连接已关闭')
  inboxState.status = 'idle'
  inboxState.counts = emptyCounts()
}

export function newMessageId() {
  const bytes = new Uint8Array(16)
  window.crypto.getRandomValues(bytes)
  return Array.from(bytes, value => ('0' + value.toString(16)).slice(-2)).join('')
}

export function sendInboxMessage(peer, body, clientId) {
  return new Promise((resolve, reject) => {
    if (!socket || socket.readyState !== WebSocket.OPEN || inboxState.status !== 'online') {
      reject(new Error('正在恢复连接, 请稍后重试'))
      return
    }
    if (pending.has(clientId)) {
      reject(new Error('这条消息正在发送'))
      return
    }
    const timer = setTimeout(() => settle(clientId, '发送超时, 请重试'), 10000)
    pending.set(clientId, { resolve, reject, timer })
    try {
      socket.send(JSON.stringify({ type: 'send', peer, body, clientId }))
    } catch (error) {
      settle(clientId, '连接已断开, 请重试')
    }
  })
}
