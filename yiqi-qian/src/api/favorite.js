import request from './request'

/**
 * 获取用户收藏列表
 */
export function getUserFavorites(userId) {
  return request({
    url: `/favorite/user/${userId}`,
    method: 'get'
  })
}

/**
 * 添加收藏
 */
export function addFavorite(userId, equipmentId) {
  return request({
    url: '/favorite/add',
    method: 'post',
    params: { userId, equipmentId }
  })
}

/**
 * 取消收藏
 */
export function removeFavorite(userId, equipmentId) {
  return request({
    url: '/favorite/remove',
    method: 'delete',
    params: { userId, equipmentId }
  })
}

/**
 * 检查是否已收藏
 */
export function checkFavorite(userId, equipmentId) {
  return request({
    url: '/favorite/check',
    method: 'get',
    params: { userId, equipmentId }
  })
}




