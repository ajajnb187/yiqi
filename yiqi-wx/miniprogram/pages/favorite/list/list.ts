import { getUserFavorites, removeFavorite } from '../../../api/favorite'
import { getImageUrl } from '../../../utils/image'

Page({
  data: {
    favorites: [] as any[],
    userId: 0
  },

  onLoad() {
    const userId = wx.getStorageSync('userId')
    if (!userId) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }
    this.setData({ userId })
    this.loadFavorites()
  },

  async loadFavorites() {
    try {
      const res = await getUserFavorites(this.data.userId)
      // 处理图片URL（与设备列表相同的方式）
      const favorites = (res.data || []).map((item: any) => ({
        ...item,
        imageUrl: getImageUrl(item.images)
      }))
      this.setData({ favorites })
    } catch (error) {
      console.error('加载收藏失败:', error)
    }
  },

  goToDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({ url: `/pages/equipment/detail/detail?id=${id}` })
  },

  async onRemove(e: any) {
    const { id } = e.currentTarget.dataset
    
    try {
      await removeFavorite(this.data.userId, id)
      wx.showToast({ title: '已取消收藏', icon: 'success' })
      this.loadFavorites()
    } catch (error) {
      console.error('取消收藏失败:', error)
    }
  }
})
