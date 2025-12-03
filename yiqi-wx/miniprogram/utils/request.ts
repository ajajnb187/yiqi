/**
 * 微信小程序网络请求封装
 */

// API基础地址
const BASE_URL = 'http://localhost:8080/api'

// 图片基础地址（与API同样需要/api前缀）
export const IMAGE_BASE_URL = 'http://localhost:8080/api'

// 响应数据接口
interface ApiResponse<T = any> {
  code: number
  data: T
  message: string
}

// 请求配置接口
interface RequestConfig {
  url: string
  method?: 'GET' | 'POST' | 'PUT' | 'DELETE'
  data?: any
  params?: any
  header?: any
  timeout?: number
}

/**
 * 统一请求方法
 */
function request<T = any>(config: RequestConfig): Promise<ApiResponse<T>> {
  return new Promise((resolve, reject) => {
    // 从本地存储获取token
    const token = wx.getStorageSync('token') || ''
    
    // 处理URL参数
    let url = BASE_URL + config.url
    if (config.params) {
      const queryString = Object.keys(config.params)
        .filter(key => config.params[key] !== undefined && config.params[key] !== null) // 过滤掉undefined和null
        .map(key => `${key}=${encodeURIComponent(config.params[key])}`)
        .join('&')
      if (queryString) {
        url += (url.includes('?') ? '&' : '?') + queryString
      }
    }
    
    // 发起请求
    wx.request({
      url,
      method: config.method || 'GET',
      data: config.data,
      timeout: config.timeout || 10000,
      header: {
        'Content-Type': 'application/json',
        'satoken': token,
        ...config.header
      },
      success: (res: any) => {
        console.log('=== Request Success ===')
        console.log('URL:', config.url)
        console.log('Status:', res.statusCode)
        console.log('Response:', res)
        console.log('======================')
        
        // HTTP状态码不是200，说明服务器错误
        if (res.statusCode !== 200) {
          console.error('=== HTTP错误 ===')
          console.error('URL:', config.url)
          console.error('StatusCode:', res.statusCode)
          console.error('Response Data:', res.data)
          console.error('================')
          wx.showToast({
            title: `服务器错误(${res.statusCode})`,
            icon: 'none',
            duration: 2000
          })
          reject(new Error(`HTTP ${res.statusCode}: ${JSON.stringify(res.data)}`))
          return
        }
        
        const data = res.data as ApiResponse<T>
        
        // 业务响应码不是200，判断为错误
        if (data.code !== 200) {
          console.error('业务失败 - code:', data.code, 'message:', data.message)
          wx.showToast({
            title: data.message || '请求失败',
            icon: 'none',
            duration: 2000
          })
          
          // 401: 未授权，跳转登录页
          if (data.code === 401) {
            console.log('Token失效(401)，清除登录信息并跳转')
            const { clearLoginInfo, navigateToLogin } = require('./auth')
            clearLoginInfo()
            navigateToLogin()
          }
          
          reject(new Error(data.message || '请求失败'))
        } else {
          resolve(data)
        }
      },
      fail: (error) => {
        console.error('请求失败:', error)
        wx.showToast({
          title: '网络错误',
          icon: 'none',
          duration: 2000
        })
        reject(error)
      }
    })
  })
}

// 导出GET请求方法
export function get<T = any>(url: string, params?: any): Promise<ApiResponse<T>> {
  return request<T>({ url, method: 'GET', params })
}

// 导出POST请求方法
export function post<T = any>(url: string, data?: any, config?: { timeout?: number, params?: any }): Promise<ApiResponse<T>> {
  return request<T>({ url, method: 'POST', data, params: config?.params, timeout: config?.timeout })
}

// 导出PUT请求方法
export function put<T = any>(url: string, data?: any, params?: any): Promise<ApiResponse<T>> {
  return request<T>({ url, method: 'PUT', data, params })
}

// 导出DELETE请求方法
export function del<T = any>(url: string, params?: any): Promise<ApiResponse<T>> {
  return request<T>({ url, method: 'DELETE', params })
}

// 导出默认请求方法
export default request
