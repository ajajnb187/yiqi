import { getMyEnrollments } from '../../../api/training'
import { getImageUrl } from '../../../utils/image'

Page({
  data: {
    enrollments: [] as any[]
  },

  onLoad() {
    this.loadEnrollments()
  },

  async loadEnrollments() {
    const userId = wx.getStorageSync('userId')
    if (!userId) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }

    try {
      const res = await getMyEnrollments()
      // 处理图片URL（与设备列表相同的方式）
      const enrollments = (res.data || []).map((item: any) => ({
        ...item,
        imageUrl: getImageUrl(item.images)
      }))
      this.setData({ enrollments })
      console.log('我的报名数据加载完成，共', enrollments.length, '条')
    } catch (error) {
      console.error('加载报名记录失败:', error)
    }
  },

  goToDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({ url: `/pages/training/detail/detail?id=${id}` })
  }
})
