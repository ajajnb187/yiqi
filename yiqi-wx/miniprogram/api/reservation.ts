/**
 * 预约相关API
 */
import { get, post, put } from '../utils/request'

/**
 * 分页查询预约
 */
export function getReservationPage(params: any) {
  return get('/reservation/page', params)
}

/**
 * 获取预约详情
 */
export function getReservationDetail(id: number) {
  return get(`/reservation/${id}`)
}

/**
 * 创建预约
 */
export function createReservation(data: any) {
  return post('/reservation/create', data)
}

/**
 * 审核预约（通过）
 */
export function approveReservation(id: number, approverId: number, opinion: string, approved: boolean) {
  return put('/reservation/approve', null, { id, approverId, opinion, approved })
}

/**
 * 拒绝预约（通过 approve 接口实现，approved=false）
 */
export function rejectReservation(id: number, approverId: number, reason: string) {
  return put('/reservation/approve', null, { id, approverId, opinion: reason, approved: false })
}

/**
 * 获取我的预约
 */
export function getMyReservations(params: any) {
  return get('/reservation/page', params)
}

/**
 * 取消预约
 */
export function cancelReservation(id: number, userId: number) {
  return put('/reservation/cancel', null, { id, userId })
}

/**
 * 开始使用
 */
export function startReservation(id: number) {
  return put(`/reservation/start/${id}`)
}

/**
 * 结束使用
 */
export function finishReservation(id: number) {
  return put(`/reservation/finish/${id}`)
}

/**
 * 获取用户预约列表
 */
export function getUserReservations(userId: number) {
  return get(`/reservation/user/${userId}`)
}

/**
 * 获取设备预约列表
 */
export function getEquipmentReservations(equipmentId: number) {
  return get(`/reservation/equipment/${equipmentId}`)
}

/**
 * 检查时间冲突
 */
export function checkTimeConflict(equipmentId: number, startTime: string, endTime: string, excludeId?: number) {
  return get('/reservation/checkConflict', { equipmentId, startTime, endTime, excludeId })
}

/**
 * 获取某天某设备的已预约时间段
 */
export function getOccupiedTimes(equipmentId: number, date: string) {
  return get('/reservation/occupiedTimes', { equipmentId, date })
}

/**
 * 获取设备未来N天的所有预约时间段
 */
export function getOccupiedTimesByRange(equipmentId: number, days: number = 30) {
  return get('/reservation/occupiedTimesByRange', { equipmentId, days })
}
