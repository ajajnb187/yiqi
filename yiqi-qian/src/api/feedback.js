import request from './request'

/**
 * 提交反馈
 */
export function submitFeedbackApi(data) {
  return request({
    url: '/feedback/submit',
    method: 'post',
    data: {
      title: data.name || '用户留言',
      content: data.content,
      feedbackType: data.type || 'OTHER',
      contactInfo: data.contact
    }
  })
}

/**
 * 获取反馈列表
 */
export function getFeedbackList(params) {
  return request({
    url: '/feedback/list',
    method: 'get',
    params
  })
}

/**
 * 分页查询反馈（管理员）
 */
export function getFeedbackPage(params) {
  return request({
    url: '/feedback/page',
    method: 'get',
    params
  })
}

/**
 * 回复反馈（管理员）
 */
export function replyFeedback(id, reply) {
  return request({
    url: `/feedback/${id}/reply`,
    method: 'put',
    data: { reply }
  })
}

/**
 * 批量删除反馈（管理员）
 */
export function batchDeleteFeedback(ids) {
  return request({
    url: '/feedback/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 更新反馈状态（管理员）
 */
export function updateFeedbackStatus(id, status) {
  return request({
    url: `/feedback/${id}/status`,
    method: 'put',
    params: { status }
  })
}
