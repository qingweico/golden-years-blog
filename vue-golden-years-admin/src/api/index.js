import request from '@/utils/request'

export function init() {
  return request({
    url: '/index/init',
    method: 'get'
  })
}

export function getVisitByWeek() {
  return request({
    url: '/index/getVisitByWeek',
    method: 'get'
  })
}

export function getBlogCountByTag() {
  return request({
    url: '/index/getBlogCountByTag',
    method: 'get'
  })
}

export function getBlogCountByBlogCategory() {
  return request({
    url: '/index/getBlogCountByCategory',
    method: 'get'
  })
}

export function getBlogContributeCount() {
  return request({
    url: '/index/getBlogContributeCount',
    method: 'get'
  })
}
