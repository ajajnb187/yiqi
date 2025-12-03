import request from './request'

/**
 * 获取所有分类
 */
export function getCategoryList() {
  return request({
    url: '/equipment-category/list',
    method: 'get'
  })
}

/**
 * 获取一级分类
 */
export function getTopCategories() {
  return request({
    url: '/equipment-category/top',
    method: 'get'
  })
}

/**
 * 获取子分类
 */
export function getChildren(parentId) {
  return request({
    url: `/equipment-category/children/${parentId}`,
    method: 'get'
  })
}

/**
 * 添加分类
 */
export function addCategory(data) {
  return request({
    url: '/equipment-category/add',
    method: 'post',
    data
  })
}

/**
 * 更新分类
 */
export function updateCategory(data) {
  return request({
    url: '/equipment-category/update',
    method: 'put',
    data
  })
}

/**
 * 删除分类
 */
export function deleteCategory(id) {
  return request({
    url: `/equipment-category/${id}`,
    method: 'delete'
  })
}




