import request from '@/utils/request'

const root = '/fs/admin/files'
const transferTimeout = 120000

const unusedPaths = {
  'article-image': '/unused-article-images',
  'comment-image': '/unused-comment-images',
  'feedback-image': '/unused-feedback-images'
}

export function listFiles({ scope, ...params }) {
  return request({ url: root + (unusedPaths[scope] || ''), method: 'get', params })
}
export const getFileUploadOptions = () => request({ url: root + '/storage', method: 'get' })

export function uploadFile(file, storage, onUploadProgress) {
  const data = new FormData()
  data.append('file', file)
  if (storage) data.append('storage', storage)
  return request({ url: root, method: 'post', data, onUploadProgress, timeout: transferTimeout, headers: { repeatSubmit: false }})
}

export function downloadFile(id) {
  return request({ url: root + '/' + encodeURIComponent(id) + '/download', method: 'get', responseType: 'blob', timeout: transferTimeout })
}

export function removeFile(id) {
  return request({ url: root + '/' + encodeURIComponent(id), method: 'delete', timeout: transferTimeout })
}

const ruleUrl = '/fs/admin/storage-rules'
const typeUrl = '/fs/admin/storage-types'

export const listFileRules = () => request({ url: ruleUrl, method: 'get' })
export const addFileRule = data => request({ url: ruleUrl, method: 'post', data })
export const updateFileRule = data => request({ url: ruleUrl, method: 'put', data })
export const removeFileRule = code => request({ url: ruleUrl + '/' + encodeURIComponent(code), method: 'delete' })

export const listStorageTypes = () => request({ url: typeUrl, method: 'get' })
// Skip the request interceptor's sessionStorage snapshot for credentials.
export const addStorageType = data => request({ url: typeUrl, method: 'post', data, headers: { repeatSubmit: false }})
export const updateStorageType = data => request({ url: typeUrl, method: 'put', data, headers: { repeatSubmit: false }})
export const removeStorageType = code => request({ url: typeUrl + '/' + encodeURIComponent(code), method: 'delete' })
