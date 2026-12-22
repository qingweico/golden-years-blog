import request from '@/utils/request'

const root = process.env.GATEWAY_API + '/inbox'

function get(path, params, extra = {}) {
  return request({ url: root + path, method: 'get', params, background: true, ...extra })
}

function post(path, params, extra = {}) {
  return request({ url: root + path, method: 'post', params, background: true, ...extra })
}

export const getInboxCounts = () => get('/counts')
export const getInboxNotices = (category, before) => get('/notices', { category, before })
export const readInboxNotices = (category, id, through = false) => post('/notices/read', { category, id, through })
export const getInboxThreads = before => get('/threads', { before })
export const getInboxPerson = peer => get('/people/' + encodeURIComponent(peer))
export const getInboxPeople = keyword => get('/people', { keyword })
export const getInboxHistory = (peer, before) => get('/threads/' + encodeURIComponent(peer), { before })
export const readInboxMessages = (peer, through) => post('/threads/' + encodeURIComponent(peer) + '/read', { through })
export const getInboxTicket = () => post('/socket-ticket', undefined, { returnInvalidSession: true })

export function inboxSocketUrl(ticket) {
  const url = new URL(root + '/socket', window.location.href)
  url.protocol = url.protocol === 'https:' ? 'wss:' : 'ws:'
  url.searchParams.set('ticket', ticket)
  return url.href
}
