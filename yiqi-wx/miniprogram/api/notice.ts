/**
 * 通知公告相关API
 */
import { get, post, put, del } from '../utils/request'

/**
 * 分页查询通知
 */
export function getNoticePage(params: any) {
  return get('/notice/page', params)
}

/**
 * 获取通知列表（分页）
 */
export function getNoticeList(params: any) {
  return get('/notice/page', params)
}

/**
 * 获取通知详情
 */
export function getNoticeDetail(id: number) {
  return get(`/notice/${id}`)
}

/**
 * 获取置顶通知
 */
export function getTopNotices() {
  return get('/notice/top')
}

/**
 * 创建通知（不自动发布）
 */
export function createNotice(data: any) {
  return post('/notice', data)
}

/**
 * 发布通知（立即发布）
 */
export function publishNotice(data: any) {
  return post('/notice/publish', data)
}

/**
 * 更新通知
 */
export function updateNotice(id: number, data: any) {
  return put(`/notice/${id}`, data)
}

/**
 * 删除通知
 */
export function deleteNotice(id: number) {
  return del(`/notice/${id}`)
}

/**
 * 批量删除通知
 */
export function batchDeleteNotice(ids: number[]) {
  return del('/notice/batch', ids)
}

/**
 * 置顶/取消置顶
 */
export function toggleNoticeTop(id: number, isTop: boolean) {
  return put(`/notice/top/${id}`, null, { isTop })
}

/**
 * 标记为已读
 */
export function markAsRead(id: number) {
  return put(`/notice/read/${id}`)
}
