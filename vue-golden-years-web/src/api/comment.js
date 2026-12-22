import request from '@/utils/request'

/**文章下删除评论**/
export function deleteComment (commentId) {
  return request({
    url: process.env.GATEWAY_API + '/comment/user/delete/' + encodeURIComponent(commentId),
    method: 'post'
  })
}
/**查看文章下评论列表**/
export function getCommentList (params) {
  return request({
    url: process.env.GATEWAY_API + '/comment/list',
    method: 'get',
    params
  })
}
/**发表新列表**/
export function publishComment (params) {
  return request({
    url: process.env.GATEWAY_API + '/comment/publish',
    method: 'post',
    data: params
  })
}


export function setCommentLike (commentId, liked) {
  return request({
    url: process.env.GATEWAY_API + '/comment/like/' + encodeURIComponent(commentId),
    method: 'post',
    params: {liked}
  })
}
