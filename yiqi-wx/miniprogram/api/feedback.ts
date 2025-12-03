/**
 * 反馈相关API
 */
import { get, post, put, del } from '../utils/request'

/**
 * 提交反馈
 */
export function submitFeedbackApi(data: any) {
  return post('/feedback/submit', {
    title: data.name || '用户留言',
    content: data.content,
    feedbackType: data.type || 'OTHER',
    contactInfo: data.contact
  })
}

/**
 * 获取反馈列表
 */
export function getFeedbackList(params: any) {
  return get('/feedback/list', params)
}

/**
 * 分页查询反馈（管理员）
 */
export function getFeedbackPage(params: any) {
  return get('/feedback/page', params)
}

/**
 * 回复反馈（管理员）
 */
export function replyFeedback(id: number, reply: string) {
  return put(`/feedback/${id}/reply`, { reply })
}

/**
 * 批量删除反馈（管理员）
 */
export function batchDeleteFeedback(ids: number[]) {
  return del('/feedback/batch', ids)
}

/**
 * 更新反馈状态（管理员）
 */
export function updateFeedbackStatus(id: number, status: string) {
  return put(`/feedback/${id}/status`, null, { status })
}
