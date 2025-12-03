import request from './request'

/**
 * 提交咨询
 */
export function submitConsultation(data) {
  return request({
    url: '/consultation/submit',
    method: 'post',
    data
  })
}

/**
 * 获取设备的咨询列表
 */
export function getEquipmentConsultations(equipmentId) {
  return request({
    url: `/consultation/equipment/${equipmentId}`,
    method: 'get'
  })
}

/**
 * 获取用户的咨询列表
 */
export function getUserConsultations(userId) {
  return request({
    url: `/consultation/user/${userId}`,
    method: 'get'
  })
}

/**
 * 回复咨询
 */
export function replyConsultation(id, reply, repliedBy) {
  return request({
    url: `/consultation/reply/${id}`,
    method: 'put',
    params: { reply, repliedBy }
  })
}

/**
 * 获取待处理咨询
 */
export function getPendingConsultations() {
  return request({
    url: '/consultation/pending',
    method: 'get'
  })
}
