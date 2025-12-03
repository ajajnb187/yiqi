import { getMyReservations, cancelReservation } from '../../../api/reservation'

Page({
  data: {
    reservations: [] as any[],
    userId: 0,
    activeTab: 'all', // all, pending, approved, in_use, completed, cancelled
    loading: false
  },

  onLoad() {
    const userId = wx.getStorageSync('userId')
    if (!userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      })
      setTimeout(() => {
        wx.redirectTo({
          url: '/pages/login/login'
        })
      }, 1500)
      return
    }
    this.setData({ userId })
    this.loadReservations()
  },

  onShow() {
    if (this.data.userId) {
      this.loadReservations()
    }
  },

  async loadReservations() {
    this.setData({ loading: true })
    
    try {
      const res = await getMyReservations({
        userId: this.data.userId,
        current: 1,
        size: 100
      })
      
      let reservations = (res.data && res.data.records) || []
      
      // 根据tab过滤
      if (this.data.activeTab !== 'all') {
        reservations = reservations.filter((item: any) => 
          item.status === this.data.activeTab.toUpperCase()
        )
      }
      
      this.setData({ reservations })
    } catch (error) {
      console.error('加载预约失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  },

  // 切换tab
  onTabChange(e: any) {
    const { tab } = e.currentTarget.dataset
    this.setData({ activeTab: tab })
    this.loadReservations()
  },

  // 查看详情
  goToDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({
      url: `/pages/reservation/detail/detail?id=${id}`
    })
  },

  // 取消预约
  async onCancel(e: any) {
    const { id } = e.currentTarget.dataset
    
    const res = await wx.showModal({
      title: '提示',
      content: '确定要取消该预约吗？'
    })
    
    if (res.confirm) {
      try {
        await cancelReservation(id, this.data.userId)
        wx.showToast({
          title: '已取消',
          icon: 'success'
        })
        this.loadReservations()
      } catch (error) {
        console.error('取消预约失败:', error)
      }
    }
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadReservations().then(() => {
      wx.stopPullDownRefresh()
    })
  }
})
