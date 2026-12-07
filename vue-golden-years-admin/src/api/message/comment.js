import request from '@/utils/request'

export function getCommentList(params) {
  return request({ url: '/comment/admin/list', method: 'get', params })
}

export function deleteComments(ids) {
  return request({ url: '/comment/admin/' + ids.map(encodeURIComponent).join(','), method: 'delete' })
}
