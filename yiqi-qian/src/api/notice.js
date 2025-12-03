import request from './request'

/**
 * 分页查询通知
 */
export function getNoticePage(params) {
  return request({
    url: '/notice/page',
    method: 'get',
    params
  })
}

/**
 * 获取通知列表（分页）
 */
export function getNoticeList(params) {
  return request({
    url: '/notice/page',
    method: 'get',
    params
  })
}

/**
 * 获取通知详情
 */
export function getNoticeDetail(id) {
  return request({
    url: `/notice/${id}`,
    method: 'get'
  })
}

/**
 * 获取置顶通知
 */
export function getTopNotices() {
  return request({
    url: '/notice/top',
    method: 'get'
  })
}

/**
 * 创建通知（不自动发布）
 */
export function createNotice(data) {
  return request({
    url: '/notice',
    method: 'post',
    data
  })
}

/**
 * 发布通知（立即发布）
 */
export function publishNotice(data) {
  return request({
    url: '/notice/publish',
    method: 'post',
    data
  })
}

/**
 * 更新通知
 */
export function updateNotice(id, data) {
  return request({
    url: `/notice/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除通知
 */
export function deleteNotice(id) {
  return request({
    url: `/notice/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除通知
 */
export function batchDeleteNotice(ids) {
  return request({
    url: '/notice/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 置顶/取消置顶
 */
export function toggleNoticeTop(id, isTop) {
  return request({
    url: `/notice/top/${id}`,
    method: 'put',
    params: { isTop }
  })
}

/**
 * 标记为已读
 */
export function markAsRead(id) {
  return request({
    url: `/notice/read/${id}`,
    method: 'put'
  })
}
