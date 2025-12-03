/**
 * 咨询相关API
 */
import { get, post, put } from '../utils/request'

/**
 * 提交咨询
 */
export function submitConsultation(data: any) {
  return post('/consultation/submit', data)
}

/**
 * 获取设备的咨询列表
 */
export function getEquipmentConsultations(equipmentId: number) {
  return get(`/consultation/equipment/${equipmentId}`)
}

/**
 * 获取用户的咨询列表
 */
export function getUserConsultations(userId: number) {
  return get(`/consultation/user/${userId}`)
}

/**
 * 回复咨询
 */
export function replyConsultation(id: number, reply: string, repliedBy: number) {
  return put(`/consultation/reply/${id}`, null, { reply, repliedBy })
}

/**
 * 获取待处理咨询
 */
export function getPendingConsultations() {
  return get('/consultation/pending')
}
