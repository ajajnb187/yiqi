import request from './request'

/**
 * 分页查询培训
 */
export function getTrainingPage(params) {
  return request({
    url: '/training/page',
    method: 'get',
    params
  })
}

/**
 * 获取培训详情
 */
export function getTrainingDetail(id) {
  return request({
    url: `/training/${id}`,
    method: 'get'
  })
}

/**
 * 获取即将开始的培训
 */
export function getUpcomingTrainings() {
  return request({
    url: '/training/upcoming',
    method: 'get'
  })
}

/**
 * 创建培训
 */
export function createTraining(data) {
  return request({
    url: '/training',
    method: 'post',
    data
  })
}

/**
 * 更新培训
 */
export function updateTraining(id, data) {
  return request({
    url: `/training/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除培训
 */
export function deleteTraining(id) {
  return request({
    url: `/training/${id}`,
    method: 'delete'
  })
}

/**
 * 获取培训列表（分页）
 */
export function getTrainingList(params) {
  return request({
    url: '/training/page',
    method: 'get',
    params
  })
}

/**
 * 报名培训
 */
export function enrollTraining(trainingId) {
  return request({
    url: '/training/enroll',
    method: 'post',
    params: { trainingId }
  })
}

/**
 * 取消报名
 */
export function cancelEnrollment(trainingId) {
  return request({
    url: '/training/enroll',
    method: 'delete',
    params: { trainingId }
  })
}

/**
 * 获取我的报名记录
 */
export function getMyEnrollments() {
  return request({
    url: '/training/my-enrollments',
    method: 'get'
  })
}

/**
 * 请假
 */
export function requestLeave(enrollmentId, reason) {
  return request({
    url: `/training/enroll/${enrollmentId}/leave`,
    method: 'post',
    data: { reason }
  })
}

/**
 * 签到
 */
export function checkIn(enrollmentId) {
  return request({
    url: `/training/enroll/${enrollmentId}/checkin`,
    method: 'post'
  })
}

/**
 * 获取培训统计
 */
export function getTrainingStats() {
  return request({
    url: '/training/stats',
    method: 'get'
  })
}

/**
 * 获取培训的学员名单
 */
export function getTrainingEnrollments(trainingId) {
  return request({
    url: `/training/${trainingId}/enrollments`,
    method: 'get'
  })
}

/**
 * 审核通过报名
 */
export function approveEnrollment(enrollmentId) {
  return request({
    url: `/training/enroll/${enrollmentId}/approve`,
    method: 'put'
  })
}

/**
 * 拒绝报名
 */
export function rejectEnrollment(enrollmentId, reason) {
  return request({
    url: `/training/enroll/${enrollmentId}/reject`,
    method: 'put',
    data: { reason }
  })
}
