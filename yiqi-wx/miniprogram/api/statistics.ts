/**
 * 统计相关API
 */
import { get, post } from '../utils/request'

/**
 * 获取平台概况统计
 */
export function getOverview() {
  return get('/statistics/overview')
}

/**
 * 设备预约排行榜
 */
export function getEquipmentRanking(limit: number = 10) {
  return get('/statistics/equipment-ranking', { limit })
}

/**
 * 设备使用率统计
 */
export function getEquipmentUsage() {
  return get('/statistics/equipment-usage')
}

/**
 * 预约状态统计
 */
export function getReservationStatus() {
  return get('/statistics/reservation-status')
}

/**
 * 预约趋势统计
 * @param days - 天数
 */
export function getReservationTrend(days: number = 7) {
  return get('/statistics/reservation-trend', { days })
}

/**
 * 用户活跃度统计
 */
export function getUserActivity(limit: number = 10) {
  return get('/statistics/user-activity', { limit })
}

/**
 * 设备状态分布统计
 */
export function getEquipmentStatus() {
  return get('/statistics/equipment-status')
}

/**
 * 获取最新预约列表
 */
export function getRecentReservations(limit: number = 10) {
  return get('/statistics/recent-reservations', { limit })
}

/**
 * 同步排行榜数据到Redis
 */
export function syncRanking() {
  return post('/statistics/sync-ranking')
}
