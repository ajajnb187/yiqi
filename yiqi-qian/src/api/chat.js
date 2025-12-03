import request from './request'

/**
 * 获取用户的会话列表
 */
export const getUserSessions = (userId) => {
  return request.get(`/chat/sessions/user/${userId}`)
}

/**
 * 获取管理员的会话列表
 */
export const getAdminSessions = () => {
  return request.get('/chat/sessions/admin')
}

/**
 * 获取会话的历史消息
 */
export const getSessionMessages = (sessionId, limit = 50) => {
  return request.get(`/chat/messages/${sessionId}`, {
    params: { limit }
  })
}

/**
 * 获取未读消息数量
 */
export const getUnreadCount = (userId, userType = 'USER') => {
  return request.get(`/chat/unread/${userId}`, {
    params: { userType }
  })
}

/**
 * 标记会话消息为已读
 */
export const markAsRead = (sessionId, userId) => {
  return request.post(`/chat/read/${sessionId}`, null, {
    params: { userId }
  })
}

/**
 * 获取会话最新消息
 */
export const getLatestMessage = (sessionId) => {
  return request.get(`/chat/latest/${sessionId}`)
}
