import request from './request'

/**
 * 分页查询预约
 */
export function getReservationPage(params) {
  return request({
    url: '/reservation/page',
    method: 'get',
    params
  })
}

/**
 * 获取预约详情
 */
export function getReservationDetail(id) {
  return request({
    url: `/reservation/${id}`,
    method: 'get'
  })
}

/**
 * 创建预约
 */
export function createReservation(data) {
  return request({
    url: '/reservation/create',
    method: 'post',
    data
  })
}

/**
 * 审核预约（通过）
 */
export function approveReservation(id, approverId, opinion, approved) {
  return request({
    url: '/reservation/approve',
    method: 'put',
    params: { id, approverId, opinion, approved }
  })
}

/**
 * 拒绝预约（通过 approve 接口实现，approved=false）
 */
export function rejectReservation(id, approverId, reason) {
  return request({
    url: '/reservation/approve',
    method: 'put',
    params: { id, approverId, opinion: reason, approved: false }
  })
}

/**
 * 获取我的预约（通过分页查询实现，传入当前用户ID）
 */
export function getMyReservations(params) {
  return request({
    url: '/reservation/page',
    method: 'get',
    params
  })
}

/**
 * 取消预约
 */
export function cancelReservation(id, userId) {
  return request({
    url: '/reservation/cancel',
    method: 'put',
    params: { id, userId }
  })
}

/**
 * 开始使用
 */
export function startReservation(id) {
  return request({
    url: `/reservation/start/${id}`,
    method: 'put'
  })
}

/**
 * 结束使用
 */
export function finishReservation(id) {
  return request({
    url: `/reservation/finish/${id}`,
    method: 'put'
  })
}

/**
 * 获取用户预约列表
 */
export function getUserReservations(userId) {
  return request({
    url: `/reservation/user/${userId}`,
    method: 'get'
  })
}

/**
 * 获取设备预约列表
 */
export function getEquipmentReservations(equipmentId) {
  return request({
    url: `/reservation/equipment/${equipmentId}`,
    method: 'get'
  })
}

/**
 * 检查时间冲突
 */
export function checkTimeConflict(equipmentId, startTime, endTime, excludeId) {
  return request({
    url: '/reservation/checkConflict',
    method: 'get',
    params: { equipmentId, startTime, endTime, excludeId }
  })
}

/**
 * 获取某天某设备的已预约时间段
 */
export function getOccupiedTimes(equipmentId, date) {
  return request({
    url: '/reservation/occupiedTimes',
    method: 'get',
    params: { equipmentId, date }
  })
}

/**
 * 获取设备未来N天的所有预约时间段
 */
export function getOccupiedTimesByRange(equipmentId, days = 30) {
  return request({
    url: '/reservation/occupiedTimesByRange',
    method: 'get',
    params: { equipmentId, days }
  })
}
