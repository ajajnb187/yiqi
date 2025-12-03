import request from './request'

/**
 * 获取平台概况统计
 */
export function getOverview() {
  return request({
    url: '/statistics/overview',
    method: 'get'
  })
}

/**
 * 设备预约排行榜
 */
export function getEquipmentRanking(limit = 10) {
  return request({
    url: '/statistics/equipment-ranking',
    method: 'get',
    params: { limit }
  })
}

/**
 * 设备使用率统计
 */
export function getEquipmentUsage() {
  return request({
    url: '/statistics/equipment-usage',
    method: 'get'
  })
}

/**
 * 预约状态统计
 */
export function getReservationStatus() {
  return request({
    url: '/statistics/reservation-status',
    method: 'get'
  })
}

/**
 * 预约趋势统计
 * @param {number} days - 天数
 */
export function getReservationTrend(days = 7) {
  return request({
    url: '/statistics/reservation-trend',
    method: 'get',
    params: { days }
  })
}

/**
 * 用户活跃度统计
 */
export function getUserActivity(limit = 10) {
  return request({
    url: '/statistics/user-activity',
    method: 'get',
    params: { limit }
  })
}

/**
 * 设备状态分布统计
 */
export function getEquipmentStatus() {
  return request({
    url: '/statistics/equipment-status',
    method: 'get'
  })
}

/**
 * 获取最新预约列表
 */
export function getRecentReservations(limit = 10) {
  return request({
    url: '/statistics/recent-reservations',
    method: 'get',
    params: { limit }
  })
}

/**
 * 同步排行榜数据到Redis
 */
export function syncRanking() {
  return request({
    url: '/statistics/sync-ranking',
    method: 'post'
  })
}




