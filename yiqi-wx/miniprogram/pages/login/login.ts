import { login } from '../../api/user'

Page({
  data: {
    username: '',
    password: '',
    loading: false
  },

  onLoad() {
    console.log('=== 登录页面 onLoad ===')
    console.log('页面数据:', this.data)
  },

  onReady() {
    console.log('=== 登录页面 onReady ===')
  },

  onShow() {
    console.log('=== 登录页面 onShow ===')
  },

  // 输入用户名
  onUsernameInput(e: any) {
    this.setData({
      username: e.detail.value
    })
  },

  // 输入密码
  onPasswordInput(e: any) {
    this.setData({
      password: e.detail.value
    })
  },

  // 登录
  async handleLogin() {
    const { username, password } = this.data

    if (!username) {
      wx.showToast({
        title: '请输入用户名',
        icon: 'none'
      })
      return
    }

    if (!password) {
      wx.showToast({
        title: '请输入密码',
        icon: 'none'
      })
      return
    }

    this.setData({ loading: true })

    try {
      const res = await login(username, password)
      
      console.log('=== 登录响应数据 ===')
      console.log('完整响应:', res)
      console.log('data:', res.data)
      console.log('==================')
      
      // 保存token和用户信息（后端返回格式：{ token, user, roles }）
      const token = (res.data as any).token
      const user = (res.data as any).user
      const roles = (res.data as any).roles || []
      
      console.log('解析后 - token:', token)
      console.log('解析后 - user:', user)
      console.log('解析后 - roles:', roles)
      
      if (!token) {
        wx.showToast({
          title: 'Token获取失败',
          icon: 'none'
        })
        return
      }
      
      // 使用auth工具保存登录信息（包含过期时间）
      const { saveLoginInfo } = require('../../utils/auth')
      saveLoginInfo(token, user.id, user, 7 * 24 * 60 * 60) // 7天有效期
      
      // 额外保存roles
      wx.setStorageSync('roles', roles)

      wx.showToast({
        title: '登录成功',
        icon: 'success'
      })

      // 跳转到首页
      setTimeout(() => {
        wx.reLaunch({
          url: '/pages/index/index'
        })
      }, 1500)

    } catch (error) {
      console.error('登录失败:', error)
      wx.showToast({
        title: '登录失败，请重试',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 跳转注册页面
  goToRegister() {
    wx.navigateTo({
      url: '/pages/register/register'
    })
  }
})
