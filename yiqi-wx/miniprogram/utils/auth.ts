/**
 * 认证工具类 - 管理登录状态和token
 */

// Token存储key
const TOKEN_KEY = 'token'
const USER_ID_KEY = 'userId'
const USER_INFO_KEY = 'userInfo'
const TOKEN_EXPIRE_KEY = 'tokenExpireTime'

/**
 * 保存登录信息
 * @param token Token字符串
 * @param userId 用户ID
 * @param userInfo 用户信息
 * @param expireTime token过期时间（秒），默认7天
 */
export function saveLoginInfo(
  token: string, 
  userId: number, 
  userInfo: any,
  expireTime: number = 7 * 24 * 60 * 60 // 默认7天
) {
  try {
    // 计算过期时间戳（当前时间 + 过期秒数）
    const expireTimestamp = Date.now() + expireTime * 1000
    
    wx.setStorageSync(TOKEN_KEY, token)
    wx.setStorageSync(USER_ID_KEY, userId)
    wx.setStorageSync(USER_INFO_KEY, userInfo)
    wx.setStorageSync(TOKEN_EXPIRE_KEY, expireTimestamp)
    
    console.log('=== 保存登录信息 ===')
    console.log('Token:', token)
    console.log('UserId:', userId)
    console.log('过期时间:', new Date(expireTimestamp).toLocaleString())
    console.log('==================')
    
    return true
  } catch (error) {
    console.error('保存登录信息失败:', error)
    return false
  }
}

/**
 * 获取token
 */
export function getToken(): string | null {
  return wx.getStorageSync(TOKEN_KEY) || null
}

/**
 * 获取用户ID
 */
export function getUserId(): number | null {
  return wx.getStorageSync(USER_ID_KEY) || null
}

/**
 * 获取用户信息
 */
export function getUserInfo(): any {
  return wx.getStorageSync(USER_INFO_KEY) || null
}

/**
 * 检查token是否过期
 */
export function isTokenExpired(): boolean {
  const token = getToken()
  if (!token) {
    return true // 没有token，认为已过期
  }
  
  const expireTime = wx.getStorageSync(TOKEN_EXPIRE_KEY)
  if (!expireTime) {
    // 如果没有过期时间记录，认为是旧数据，需要重新登录
    return true
  }
  
  const now = Date.now()
  const isExpired = now >= expireTime
  
  if (isExpired) {
    console.log('Token已过期')
  }
  
  return isExpired
}

/**
 * 检查是否已登录（有token且未过期）
 */
export function isLoggedIn(): boolean {
  return getToken() !== null && !isTokenExpired()
}

/**
 * 清除登录信息
 */
export function clearLoginInfo() {
  wx.removeStorageSync(TOKEN_KEY)
  wx.removeStorageSync(USER_ID_KEY)
  wx.removeStorageSync(USER_INFO_KEY)
  wx.removeStorageSync(TOKEN_EXPIRE_KEY)
  
  console.log('已清除登录信息')
}

/**
 * 跳转到登录页
 */
export function navigateToLogin() {
  // 从首页跳转到登录页，使用reLaunch清空页面栈
  wx.reLaunch({
    url: '/pages/login/login'
  })
}

/**
 * 检查登录状态，未登录则跳转登录页
 * @returns 是否已登录
 */
export function checkLoginStatus(): boolean {
  if (!isLoggedIn()) {
    console.log('未登录或token已过期，跳转登录页')
    clearLoginInfo()
    navigateToLogin()
    return false
  }
  return true
}

/**
 * 刷新token过期时间（延长7天）
 */
export function refreshTokenExpireTime() {
  const token = getToken()
  if (token) {
    const expireTime = 7 * 24 * 60 * 60 // 7天
    const expireTimestamp = Date.now() + expireTime * 1000
    wx.setStorageSync(TOKEN_EXPIRE_KEY, expireTimestamp)
    console.log('Token过期时间已刷新至:', new Date(expireTimestamp).toLocaleString())
  }
}
