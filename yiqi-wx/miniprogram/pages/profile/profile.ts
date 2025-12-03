import { getUserInfo, logout } from '../../api/user'

Page({
  data: {
    userInfo: null as any,
    userId: 0,
    menuList: [
      { icon: '📅', title: '我的预约', url: '/pages/reservation/list/list' },
      { icon: '🎓', title: '我的培训', url: '/pages/training/my-enrollments/my-enrollments' },
      { icon: '❤️', title: '我的收藏', url: '/pages/favorite/list/list' },
      { icon: '💬', title: '咨询记录', url: '/pages/consultation/list/list' },
      { icon: '💭', title: '意见反馈', url: '/pages/feedback/submit/submit' },
      { icon: '❓', title: '帮助中心', url: '/pages/help/list/list' }
    ]
  },

  onLoad() {
    this.checkLogin()
  },

  onShow() {
    this.checkLogin()
  },

  checkLogin() {
    const token = wx.getStorageSync('token')
    const userId = wx.getStorageSync('userId')
    
    if (!token || !userId) {
      this.setData({ userInfo: null, userId: 0 })
      return
    }
    
    this.setData({ userId })
    this.loadUserInfo()
  },

  async loadUserInfo() {
    try {
      const res = await getUserInfo(this.data.userId)
      const userInfo = res.data
      
      // 添加用户类型信息
      if (userInfo) {
        // 判断是否为校外用户
        userInfo.isExternal = userInfo.identityType === 'EXTERNAL'
        userInfo.userCategory = userInfo.isExternal ? '校外用户' : '校内用户'
        // 获取具体身份类型中文名称
        userInfo.identityTypeName = this.getIdentityTypeName(userInfo.identityType)
      }
      
      this.setData({ userInfo })
    } catch (error) {
      console.error('加载用户信息失败:', error)
    }
  },

  // 获取身份类型中文名称
  getIdentityTypeName(identityType: string): string {
    const typeMap: Record<string, string> = {
      'TEACHER': '教师',
      'STUDENT': '学生',
      'RESEARCHER': '科研人员',
      'POSTDOC': '博士后',
      'ADMIN': '管理员',
      'EXTERNAL': '校外用户'
    }
    return typeMap[identityType] || '未知'
  },

  // 跳转登录
  goToLogin() {
    wx.navigateTo({
      url: '/pages/login/login'
    })
  },

  // 编辑资料
  goToEdit() {
    wx.navigateTo({
      url: '/pages/profile/edit/edit'
    })
  },

  // 修改密码
  goToPassword() {
    wx.navigateTo({
      url: '/pages/profile/password/password'
    })
  },

  // 菜单项点击
  onMenuClick(e: any) {
    const { url } = e.currentTarget.dataset
    
    if (!this.data.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      })
      setTimeout(() => {
        this.goToLogin()
      }, 1500)
      return
    }
    
    wx.navigateTo({ url })
  },

  // 退出登录
  async onLogout() {
    const res = await wx.showModal({
      title: '提示',
      content: '确定要退出登录吗？'
    })
    
    if (res.confirm) {
      try {
        await logout()
      } catch (error) {
        console.error('退出登录失败:', error)
      }
      
      wx.clearStorageSync()
      
      wx.showToast({
        title: '已退出',
        icon: 'success'
      })
      
      this.setData({ userInfo: null, userId: 0 })
    }
  }
})
