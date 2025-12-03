/**
 * 设备分类相关API
 */
import { get, post, put, del } from '../utils/request'

/**
 * 获取所有分类
 */
export function getCategoryList() {
  return get('/equipment-category/list')
}

/**
 * 获取一级分类
 */
export function getTopCategories() {
  return get('/equipment-category/top')
}

/**
 * 获取子分类
 */
export function getChildren(parentId: number) {
  return get(`/equipment-category/children/${parentId}`)
}

/**
 * 添加分类
 */
export function addCategory(data: any) {
  return post('/equipment-category/add', data)
}

/**
 * 更新分类
 */
export function updateCategory(data: any) {
  return put('/equipment-category/update', data)
}

/**
 * 删除分类
 */
export function deleteCategory(id: number) {
  return del(`/equipment-category/${id}`)
}
