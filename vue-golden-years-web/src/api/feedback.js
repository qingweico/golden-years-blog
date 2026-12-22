import request from '@/utils/request'

const root = process.env.GATEWAY_API + '/user/feedback'
const images = process.env.GATEWAY_API + '/fs/feedback/images'

// 请求只在用户提交时发出, 输入中的图片始终留在浏览器 
export function uploadFeedbackImages(files, onUploadProgress) {
  const data = new FormData()
  files.forEach(file => {
    const suffix = file.type === 'image/png' ? 'png' : 'jpg'
    data.append('files', file, 'screenshot.' + suffix)
  })
  return request({ url: images, method: 'post', data, onUploadProgress, timeout: 120000, returnInvalidSession: true, fullscreenLoading: false })
}

export function submitFeedback(data) {
  return request({ url: root, method: 'post', data, returnInvalidSession: true, fullscreenLoading: false })
}

export function myFeedback(page) {
  return request({ url: root + '/mine', method: 'get', params: { page }, fullscreenLoading: false })
}

export async function feedbackImage(id) {
  const blob = await request({ url: images + '/' + encodeURIComponent(id), method: 'get', responseType: 'blob', background: true })
  if (!['image/png', 'image/jpeg'].includes(blob.type)) {
    throw new Error('截图加载失败')
  }
  return URL.createObjectURL(blob)
}
