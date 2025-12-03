/**
 * 帮助中心相关API
 */
import { get, post, put, del } from '../utils/request'

/**
 * 根据类型获取文档列表
 */
export function getDocumentsByType(docType: string) {
  return get('/help/documents', { docType })
}

/**
 * 获取常见问题（按分类）
 */
export function getFaqs(category?: string) {
  return get('/help/faqs', { category })
}

/**
 * 搜索文档
 */
export function searchDocuments(keyword: string) {
  return get('/help/search', { keyword })
}

/**
 * 获取文档详情
 */
export function getDocumentDetail(id: number) {
  return get(`/help/${id}`)
}

/**
 * 获取帮助中心统计数据
 */
export function getHelpStatistics() {
  return get('/help/statistics')
}

/**
 * 创建文档（管理员）
 */
export function createDocument(data: any) {
  return post('/help', data)
}

/**
 * 更新文档（管理员）
 */
export function updateDocument(id: number, data: any) {
  return put(`/help/${id}`, data)
}

/**
 * 分页查询文档（管理员）
 */
export function getDocumentPage(params: any) {
  return get('/help/page', params)
}

/**
 * 删除文档（管理员）
 */
export function deleteDocument(id: number) {
  return del(`/help/${id}`)
}

/**
 * 批量删除文档（管理员）
 */
export function batchDeleteDocuments(ids: number[]) {
  return del('/help/batch', ids)
}

/**
 * 更新发布状态（管理员）
 */
export function updatePublishStatus(id: number, isPublished: boolean) {
  return put(`/help/${id}/publish`, null, { isPublished })
}
