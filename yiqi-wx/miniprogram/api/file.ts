/**
 * 文件上传相关API
 */

/**
 * 上传单个文件
 * @param filePath 本地文件路径
 */
export function uploadFile(filePath: string): Promise<any> {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token') || ''
    
    wx.uploadFile({
      url: 'http://localhost:8080/api/file/upload',
      filePath,
      name: 'file',
      header: {
        'satoken': token
      },
      success: (res) => {
        const data = JSON.parse(res.data)
        if (data.code === 200) {
          resolve(data)
        } else {
          wx.showToast({
            title: data.message || '上传失败',
            icon: 'none'
          })
          reject(new Error(data.message))
        }
      },
      fail: (error) => {
        wx.showToast({
          title: '上传失败',
          icon: 'none'
        })
        reject(error)
      }
    })
  })
}

/**
 * 上传多个文件
 * @param filePaths 本地文件路径数组
 */
export function uploadFiles(filePaths: string[]): Promise<any> {
  const token = wx.getStorageSync('token') || ''
  
  // 微信小程序需要逐个上传文件
  const uploadPromises = filePaths.map(filePath => {
    return new Promise((resolve, reject) => {
      wx.uploadFile({
        url: 'http://localhost:8080/api/file/upload',
        filePath,
        name: 'file',
        header: {
          'satoken': token
        },
        success: (res) => {
          const data = JSON.parse(res.data)
          if (data.code === 200) {
            resolve(data.data)
          } else {
            reject(new Error(data.message))
          }
        },
        fail: reject
      })
    })
  })
  
  return Promise.all(uploadPromises)
}
