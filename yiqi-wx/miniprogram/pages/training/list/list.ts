import { getTrainingPage } from '../../../api/training'
import { getImageUrl } from '../../../utils/image'

Page({
  data: {
    trainings: [] as any[],
    loading: false,
    page: { current: 1, size: 10 }
  },

  onLoad() {
    this.loadTrainings()
  },

  async loadTrainings() {
    this.setData({ loading: true })
    try {
      const res = await getTrainingPage(this.data.page)
      const records = (res.data && res.data.records) || []
      
      // 处理图片URL
      const trainings = records.map((item: any) => {
        const imageUrl = getImageUrl(item.images)
        console.log('培训图片处理:', {
          title: item.title || item.trainingName,
          originalImages: item.images,
          processedImageUrl: imageUrl
        })
        return {
          ...item,
          imageUrl
        }
      })
      
      this.setData({ trainings })
      console.log('培训数据加载完成，共', trainings.length, '条')
    } catch (error) {
      console.error('加载培训失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  },

  goToDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({
      url: `/pages/training/detail/detail?id=${id}`
    })
  },

  onPullDownRefresh() {
    this.loadTrainings().then(() => wx.stopPullDownRefresh())
  }
})
