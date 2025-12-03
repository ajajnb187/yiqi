import request from './request'

/**
 * 根据类型获取文档列表
 */
export function getDocumentsByType(docType) {
  return request({
    url: '/help/documents',
    method: 'get',
    params: { docType }
  })
}

/**
 * 获取常见问题（按分类）
 */
export function getFaqs(category) {
  return request({
    url: '/help/faqs',
    method: 'get',
    params: { category }
  })
}

/**
 * 搜索文档
 */
export function searchDocuments(keyword) {
  return request({
    url: '/help/search',
    method: 'get',
    params: { keyword }
  })
}

/**
 * 获取文档详情
 */
export function getDocumentDetail(id) {
  return request({
    url: `/help/${id}`,
    method: 'get'
  })
}

/**
 * 获取帮助中心统计数据
 */
export function getHelpStatistics() {
  return request({
    url: '/help/statistics',
    method: 'get'
  })
}

/**
 * 创建文档（管理员）
 */
export function createDocument(data) {
  return request({
    url: '/help',
    method: 'post',
    data
  })
}

/**
 * 更新文档（管理员）
 */
export function updateDocument(id, data) {
  return request({
    url: `/help/${id}`,
    method: 'put',
    data
  })
}

/**
 * 分页查询文档（管理员）
 */
export function getDocumentPage(params) {
  return request({
    url: '/help/page',
    method: 'get',
    params
  })
}

/**
 * 删除文档（管理员）
 */
export function deleteDocument(id) {
  return request({
    url: `/help/${id}`,
    method: 'delete'
  })
}

/**
 * 批量删除文档（管理员）
 */
export function batchDeleteDocuments(ids) {
  return request({
    url: '/help/batch',
    method: 'delete',
    data: ids
  })
}

/**
 * 更新发布状态（管理员）
 */
export function updatePublishStatus(id, isPublished) {
  return request({
    url: `/help/${id}/publish`,
    method: 'put',
    params: { isPublished }
  })
}
