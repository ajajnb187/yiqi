import { getUserSessions } from '../../../api/chat'

Page({
  data: {
    sessions: [] as any[],
    userId: 0
  },

  onLoad() {
    const userId = wx.getStorageSync('userId')
    if (!userId) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }
    this.setData({ userId })
    this.loadSessions()
  },

  async loadSessions() {
    try {
      const res = await getUserSessions(this.data.userId)
      this.setData({ sessions: res.data || [] })
    } catch (error) {
      console.error('加载会话列表失败:', error)
    }
  },

  goToDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({ url: `/pages/chat/detail/detail?sessionId=${id}` })
  }
})
