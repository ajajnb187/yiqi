import request from './request'

/**
 * 分页查询设备
 */
export function getEquipmentPage(params) {
  return request({
    url: '/equipment/page',
    method: 'get',
    params
  })
}

/**
 * 获取设备详情
 */
export function getEquipmentDetail(id) {
  return request({
    url: `/equipment/${id}`,
    method: 'get'
  })
}

/**
 * 根据分类查询设备
 */
export function getEquipmentByCategory(categoryId) {
  return request({
    url: `/equipment/category/${categoryId}`,
    method: 'get'
  })
}

/**
 * 搜索设备
 */
export function searchEquipment(keyword) {
  return request({
    url: '/equipment/search',
    method: 'get',
    params: { keyword }
  })
}

/**
 * 添加设备
 */
export function addEquipment(data) {
  return request({
    url: '/equipment/add',
    method: 'post',
    data
  })
}

/**
 * 创建设备
 */
export function createEquipment(data) {
  return request({
    url: '/equipment',
    method: 'post',
    data
  })
}

/**
 * 更新设备
 */
export function updateEquipment(id, data) {
  return request({
    url: `/equipment/${id}`,
    method: 'put',
    data
  })
}

/**
 * 根据ID获取设备
 */
export function getEquipmentById(id) {
  return request({
    url: `/equipment/${id}`,
    method: 'get'
  })
}

/**
 * 删除设备
 */
export function deleteEquipment(id) {
  return request({
    url: `/equipment/${id}`,
    method: 'delete'
  })
}

/**
 * 更新设备状态
 */
export function updateEquipmentStatus(id, status, reason) {
  return request({
    url: '/equipment/status',
    method: 'put',
    params: { id, status, reason }
  })
}
