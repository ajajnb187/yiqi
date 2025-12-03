/**
 * 培训相关API
 */
import { get, post, put, del } from '../utils/request'

/**
 * 分页查询培训
 */
export function getTrainingPage(params: any) {
  return get('/training/page', params)
}

/**
 * 获取培训详情
 */
export function getTrainingDetail(id: number) {
  return get(`/training/${id}`)
}

/**
 * 获取即将开始的培训
 */
export function getUpcomingTrainings() {
  return get('/training/upcoming')
}

/**
 * 创建培训
 */
export function createTraining(data: any) {
  return post('/training', data)
}

/**
 * 更新培训
 */
export function updateTraining(id: number, data: any) {
  return put(`/training/${id}`, data)
}

/**
 * 删除培训
 */
export function deleteTraining(id: number) {
  return del(`/training/${id}`)
}

/**
 * 获取培训列表（分页）
 */
export function getTrainingList(params: any) {
  return get('/training/page', params)
}

/**
 * 报名培训
 */
export function enrollTraining(trainingId: number) {
  return post('/training/enroll', null, { params: { trainingId } })
}

/**
 * 取消报名
 */
export function cancelEnrollment(trainingId: number) {
  return del('/training/enroll', { trainingId })
}

/**
 * 获取我的报名记录
 */
export function getMyEnrollments() {
  return get('/training/my-enrollments')
}

/**
 * 请假
 */
export function requestLeave(enrollmentId: number, reason: string) {
  return post(`/training/enroll/${enrollmentId}/leave`, { reason })
}

/**
 * 签到
 */
export function checkIn(enrollmentId: number) {
  return post(`/training/enroll/${enrollmentId}/checkin`)
}

/**
 * 获取培训统计
 */
export function getTrainingStats() {
  return get('/training/stats')
}

/**
 * 获取培训的学员名单
 */
export function getTrainingEnrollments(trainingId: number) {
  return get(`/training/${trainingId}/enrollments`)
}

/**
 * 审核通过报名
 */
export function approveEnrollment(enrollmentId: number) {
  return put(`/training/enroll/${enrollmentId}/approve`)
}

/**
 * 拒绝报名
 */
export function rejectEnrollment(enrollmentId: number, reason: string) {
  return put(`/training/enroll/${enrollmentId}/reject`, { reason })
}
