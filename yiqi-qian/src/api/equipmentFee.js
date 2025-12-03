import request from './request'

/**
 * 根据设备ID获取收费标准
 */
export function getEquipmentFeeList(equipmentId) {
  return request({
    url: `/equipment/fee/equipment/${equipmentId}`,
    method: 'get'
  })
}

/**
 * 计算预约费用
 */
export function calculateFee(equipmentId, userType, duration) {
  return request({
    url: '/equipment/fee/calculate',
    method: 'get',
    params: { equipmentId, userType, duration }
  })
}

/**
 * 保存或更新收费标准
 */
export function saveOrUpdateFee(data) {
  return request({
    url: '/equipment/fee',
    method: 'post',
    data
  })
}

/**
 * 删除收费标准
 */
export function deleteFee(id) {
  return request({
    url: `/equipment/fee/${id}`,
    method: 'delete'
  })
}

/**
 * 批量保存设备收费标准
 */
export function saveBatchFee(equipmentId, fees) {
  return request({
    url: `/equipment/fee/batch/${equipmentId}`,
    method: 'post',
    data: fees
  })
}




