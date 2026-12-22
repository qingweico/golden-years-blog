export const categories = {
  STYLE: '页面样式问题',
  FUNCTION: '功能问题',
  IMPROVEMENT: '优化建议',
  PERFORMANCE: '性能与加载',
  CONTENT: '内容纠错',
  OTHER: '其他问题'
}

export const levels = [
  { value: 4, name: '非常严重', color: '#cc3644', hint: '完全无法使用, 或可能造成数据丢失' },
  { value: 3, name: '严重', color: '#ce6a1e', hint: '重要功能受阻, 无法完成主要操作' },
  { value: 2, name: '一般', color: '#be8c12', hint: '操作有些不便, 但仍可继续使用' },
  { value: 1, name: '较小影响', color: '#488a76', hint: '细节或体验问题, 不影响正常使用' }
]

export const statuses = { PENDING: '待处理', PROCESSING: '处理中', RESOLVED: '已解决', CLOSED: '已关闭' }
