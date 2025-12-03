/**
 * 设备相关API
 */
import { get, post, put, del } from '../utils/request'

/**
 * 分页查询设备列表
 */
export const getEquipmentPage = (params: any) => {
  return get('/equipment/page', params)
}

/**
 * 获取设备详情
 */
export const getEquipmentDetail = (id: number) => {
  return get(`/equipment/${id}`)
}

/**
 * 根据分类查询设备
 */
export const getEquipmentByCategory = (categoryId: number) => {
  return get(`/equipment/category/${categoryId}`)
}

/**
 * 搜索设备
 */
export const searchEquipment = (keyword: string) => {
  return get('/equipment/search', { keyword })
}

/**
 * 增加设备浏览次数
 */
export const increaseViewCount = (id: number) => {
  return post(`/equipment/${id}/view`)
}

/**
 * 添加设备
 */
export const addEquipment = (data: any) => {
  return post('/equipment/add', data)
}

/**
 * 创建设备
 */
export function createEquipment(data: any) {
  return post('/equipment', data)
}

/**
 * 更新设备
 */
export function updateEquipment(id: number, data: any) {
  return put(`/equipment/${id}`, data)
}

/**
 * 根据ID获取设备
 */
export function getEquipmentById(id: number) {
  return get(`/equipment/${id}`)
}

/**
 * 删除设备
 */
export function deleteEquipment(id: number) {
  return del(`/equipment/${id}`)
}

/**
 * 更新设备状态
 */
export function updateEquipmentStatus(id: number, status: string, reason?: string) {
  return put('/equipment/status', null, { id, status, reason })
}
