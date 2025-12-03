/**
 * 收藏相关API
 */
import { get, post, del } from '../utils/request'

/**
 * 获取用户收藏列表
 */
export function getUserFavorites(userId: number) {
  return get(`/favorite/user/${userId}`)
}

/**
 * 添加收藏
 */
export function addFavorite(userId: number, equipmentId: number) {
  return post('/favorite/add', null, { params: { userId, equipmentId } })
}

/**
 * 取消收藏
 */
export function removeFavorite(userId: number, equipmentId: number) {
  return del('/favorite/remove', { userId, equipmentId })
}

/**
 * 检查是否已收藏
 */
export function checkFavorite(userId: number, equipmentId: number) {
  return get('/favorite/check', { userId, equipmentId })
}
