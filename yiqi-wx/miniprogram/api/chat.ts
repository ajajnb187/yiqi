/**
 * 聊天相关API
 */
import { get, post } from '../utils/request'

/**
 * 获取用户的会话列表
 */
export function getUserSessions(userId: number) {
  return get(`/chat/sessions/user/${userId}`)
}

/**
 * 获取管理员的会话列表
 */
export function getAdminSessions() {
  return get('/chat/sessions/admin')
}

/**
 * 获取会话的历史消息
 */
export function getSessionMessages(sessionId: number, limit: number = 50) {
  return get(`/chat/messages/${sessionId}`, { limit })
}

/**
 * 获取未读消息数量
 */
export function getUnreadCount(userId: number, userType: string = 'USER') {
  return get(`/chat/unread/${userId}`, { userType })
}

/**
 * 标记会话消息为已读
 */
export function markAsRead(sessionId: number, userId: number) {
  return post(`/chat/read/${sessionId}`, null, { userId })
}

/**
 * 获取会话最新消息
 */
export function getLatestMessage(sessionId: number) {
  return get(`/chat/latest/${sessionId}`)
}
