/**
 * 图片URL处理工具
 */
import { IMAGE_BASE_URL } from './request'

/**
 * 获取完整的图片URL
 * @param imagePath 图片路径（可能是相对路径、完整URL、base64或JSON数组）
 * @returns 完整的图片URL，如果无效返回空字符串
 */
export function getImageUrl(imagePath: string | null | undefined): string {
  if (!imagePath || imagePath.trim() === '') {
    return ''
  }

  const trimmedPath = imagePath.trim()

  // 1. 如果是base64格式（data:image开头），直接返回
  if (trimmedPath.startsWith('data:image/')) {
    return trimmedPath
  }

  // 2. 如果已经是完整的URL（http/https开头）
  if (trimmedPath.startsWith('http://') || trimmedPath.startsWith('https://')) {
    return trimmedPath
  }

  // 3. 如果是JSON数组格式，解析并取第一张图片
  if (trimmedPath.startsWith('[')) {
    try {
      const images = JSON.parse(trimmedPath)
      if (Array.isArray(images) && images.length > 0) {
        const firstImage = images[0]
        if (typeof firstImage === 'string') {
          return getImageUrl(firstImage) // 递归处理第一张图片
        }
      }
    } catch (e) {
      console.error('解析图片JSON失败:', e)
      return ''
    }
  }

  // 4. 相对路径，拼接基础URL
  return IMAGE_BASE_URL + (trimmedPath.startsWith('/') ? '' : '/') + trimmedPath
}

/**
 * 获取图片数组
 * @param imagePath 图片路径（可能是相对路径、完整URL、base64或JSON数组）
 * @returns 图片URL数组
 */
export function getImageList(imagePath: string | null | undefined): string[] {
  if (!imagePath || imagePath.trim() === '') {
    return []
  }

  const trimmedPath = imagePath.trim()

  // 如果是JSON数组格式
  if (trimmedPath.startsWith('[')) {
    try {
      const images = JSON.parse(trimmedPath)
      if (Array.isArray(images)) {
        return images
          .map(img => getImageUrl(img)) // 使用getImageUrl递归处理每张图片
          .filter(url => url !== '') // 过滤掉无效的URL
      }
    } catch (e) {
      console.error('解析图片JSON失败:', e)
      return []
    }
  }

  // 单张图片
  const url = getImageUrl(trimmedPath)
  return url ? [url] : []
}

/**
 * 检查图片路径是否有效
 * @param imagePath 图片路径
 * @returns 是否有效
 */
export function isValidImagePath(imagePath: string | null | undefined): boolean {
  if (!imagePath || imagePath.trim() === '') {
    return false
  }
  
  const trimmedPath = imagePath.trim()
  
  // base64、http/https开头都认为有效
  if (trimmedPath.startsWith('data:image/') || 
      trimmedPath.startsWith('http://') || 
      trimmedPath.startsWith('https://')) {
    return true
  }
  
  // JSON数组格式
  if (trimmedPath.startsWith('[')) {
    try {
      const images = JSON.parse(trimmedPath)
      return Array.isArray(images) && images.length > 0
    } catch {
      return false
    }
  }
  
  // 相对路径
  return trimmedPath.length > 0
}
