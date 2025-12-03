/**
 * 设备收费标准相关API
 */
import { get, post, del } from '../utils/request'

/**
 * 根据设备ID获取收费标准
 */
export function getEquipmentFeeList(equipmentId: number) {
  return get(`/equipment/fee/equipment/${equipmentId}`)
}

/**
 * 计算预约费用
 */
export function calculateFee(equipmentId: number, userType: string, duration: number) {
  return get('/equipment/fee/calculate', { equipmentId, userType, duration })
}

/**
 * 保存或更新收费标准
 */
export function saveOrUpdateFee(data: any) {
  return post('/equipment/fee', data)
}

/**
 * 删除收费标准
 */
export function deleteFee(id: number) {
  return del(`/equipment/fee/${id}`)
}

/**
 * 批量保存设备收费标准
 */
export function saveBatchFee(equipmentId: number, fees: any[]) {
  return post(`/equipment/fee/batch/${equipmentId}`, fees)
}
