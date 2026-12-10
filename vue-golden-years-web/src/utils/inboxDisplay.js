function date(value) {
  const parsed = new Date(value)
  return Number.isNaN(parsed.getTime()) ? null : parsed
}

export function inboxTime(value, compact = false) {
  const parsed = date(value)
  if (!parsed) return ''
  const now = new Date()
  const today = parsed.toDateString() === now.toDateString()
  const clock = parsed.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit', hour12: false })
  if (today) return clock
  const day = parsed.toLocaleDateString('zh-CN', {
    month: 'numeric', day: 'numeric', ...(now.getFullYear() !== parsed.getFullYear() ? { year: 'numeric' } : {})
  })
  return compact ? day : day + ' ' + clock
}

export function messageDay(value) {
  const parsed = date(value)
  if (!parsed) return ''
  const now = new Date()
  if (parsed.toDateString() === now.toDateString()) return '今天'
  now.setDate(now.getDate() - 1)
  if (parsed.toDateString() === now.toDateString()) return '昨天'
  return parsed.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
}

export const inboxDestinations = [
  { key: 'likes', label: '点赞', icon: 'el-icon-thumb', to: { name: 'portal-notifications', params: { category: 'likes' } } },
  { key: 'comments', label: '评论', icon: 'el-icon-chat-line-round', to: { name: 'portal-notifications', params: { category: 'comments' } } },
  { key: 'messages', label: '私信', icon: 'el-icon-message', to: { name: 'portal-messages' } }
]
