// app.ts
import { isLoggedIn, getToken, getUserId, getUserInfo } from './utils/auth'

App({
  globalData: {
    userInfo: null as any,
    token: null as string | null,
    userId: null as number | null
  },

  onLaunch() {
    console.log('=== 小程序启动 ===')
    
    // 检查本地登录状态（包含token过期验证）
    if (isLoggedIn()) {
      const token = getToken()
      const userId = getUserId()
      const userInfo = getUserInfo()
      
      this.globalData.token = token
      this.globalData.userId = userId
      this.globalData.userInfo = userInfo
      
      console.log('检测到有效登录状态')
      console.log('用户ID:', userId)
      console.log('Token有效')
    } else {
      console.log('未登录或token已过期')
    }
    console.log('===================')
    
    // 检查小程序更新
    if (wx.canIUse('getUpdateManager')) {
      const updateManager = wx.getUpdateManager()
      
      updateManager.onUpdateReady(() => {
        wx.showModal({
          title: '更新提示',
          content: '新版本已准备好，是否重启应用？',
          success: (res) => {
            if (res.confirm) {
              updateManager.applyUpdate()
            }
          }
        })
      })
    }
  },

  onShow() {
    console.log('小程序显示')
  },

  onHide() {
    console.log('小程序隐藏')
  }
})