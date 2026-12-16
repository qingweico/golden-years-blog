import request from '@/utils/request'

const root = '/system/feedback'

export function listFeedback(params) {
  return request({ url: root + '/list', method: 'get', params })
}

export function getFeedback(id) {
  return request({ url: root + '/' + encodeURIComponent(id), method: 'get' })
}

export function handleFeedback(id, data) {
  return request({
    url: root + '/' + encodeURIComponent(id),
    method: 'put',
    data,
    // 服务端使用版本号校验，不在浏览器会话中保存管理员的回复。
    headers: { repeatSubmit: false }
  })
}

export async function fetchFeedbackImage(id) {
  const blob = await request({ url: '/fs/feedback/images/' + encodeURIComponent(id), method: 'get', responseType: 'blob' })
  if (!['image/png', 'image/jpeg'].includes(blob.type)) {
    throw new Error('截图加载失败')
  }
  return URL.createObjectURL(blob)
}
