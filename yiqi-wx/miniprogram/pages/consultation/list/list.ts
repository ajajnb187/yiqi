Page({
  data: {
    sessions: [] as any[],
    userId: 0,
    loading: false
  },

  onLoad() {
    const userId = wx.getStorageSync('userId')
    if (!userId) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
      return
    }
    this.setData({ userId })
    this.loadSessions()
  },

  onShow() {
    if (this.data.userId) {
      this.loadSessions()
    }
  },

  async loadSessions() {
    this.setData({ loading: true })
    try {
      const token = wx.getStorageSync('token')
      const res: any = await new Promise((resolve, reject) => {
        wx.request({
          url: `http://localhost:8080/api/chat/sessions/user/${this.data.userId}`,
          method: 'GET',
          header: {
            'Content-Type': 'application/json',
            'satoken': token || ''
          },
          success: resolve,
          fail: reject
        })
      })

      console.log('聊天会话列表:', res)
      
      if (res.statusCode === 200 && res.data) {
        this.setData({ sessions: res.data || [] })
      } else {
        this.setData({ sessions: [] })
      }
    } catch (error) {
      console.error('加载聊天会话失败:', error)
      this.setData({ sessions: [] })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 查看会话详情（跳转到设备详情页打开聊天）
  goToChat(e: any) {
    const { equipmentid } = e.currentTarget.dataset
    if (equipmentid) {
      wx.navigateTo({
        url: `/pages/equipment/detail/detail?id=${equipmentid}`
      })
    }
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadSessions().then(() => {
      wx.stopPullDownRefresh()
    })
  }
})
