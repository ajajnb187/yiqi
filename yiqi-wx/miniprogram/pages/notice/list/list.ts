import { getNoticePage } from '../../../api/notice'

Page({
  data: {
    notices: [] as any[]
  },

  onLoad() {
    this.loadNotices()
  },

  async loadNotices() {
    try {
      const res = await getNoticePage({ current: 1, size: 50 })
      this.setData({ notices: (res.data && res.data.records) || [] })
    } catch (error) {
      console.error('加载通知失败:', error)
    }
  },

  goToDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({ url: `/pages/notice/detail/detail?id=${id}` })
  }
})
