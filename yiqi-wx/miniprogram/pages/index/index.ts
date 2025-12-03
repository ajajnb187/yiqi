import { getEquipmentPage } from '../../api/equipment'
import { getTrainingList } from '../../api/training'
import { getImageUrl } from '../../utils/image'
import { checkLoginStatus } from '../../utils/auth'

Page({
  data: {
    equipments: [],
    notices: [],
    trainings: []
  },

  onLoad() {
    if (!checkLoginStatus()) {
      return
    }
    this.loadData()
  },

  onShow() {
    if (this.data.equipments.length === 0) {
      this.loadData()
    }
  },

  async loadData() {
    // 加载设备数据
    try {
      console.log('开始加载设备数据...')
      const eqRes = await getEquipmentPage({ current: 1, size: 3 })
      const equipments = (eqRes.data?.records || []).slice(0, 3).map((item: any) => {
        console.log('设备项:', item.equipmentName, 'images字段:', item.images)
        const imageUrl = getImageUrl(item.images)
        console.log('设备处理后的imageUrl:', imageUrl)
        return {
          ...item,
          imageUrl
        }
      })
      this.setData({ equipments })
      console.log('设备数据加载成功:', equipments.length)
    } catch (error) {
      console.error('设备数据加载失败:', error)
    }

    // 加载培训数据
    try {
      console.log('开始加载培训数据...')
      const trainingRes = await getTrainingList({ current: 1, size: 3 })
      const trainings = (trainingRes.data?.records || []).slice(0, 3).map((item: any) => {
        console.log('首页培训项:', item.trainingName, 'images字段:', item.images)
        const imageUrl = this.getTrainingImage(item)
        console.log('首页处理后的imageUrl:', imageUrl)
        return {
          ...item,
          imageUrl
        }
      })
      this.setData({ trainings })
      console.log('培训数据加载成功:', trainings.length)
    } catch (error) {
      console.error('培训数据加载失败:', error)
      this.setData({ trainings: [] })
    }

    // 通知暂不加载
    this.setData({ notices: [] })
  },

  getTrainingImage(training: any): string {
    if (training && training.images) {
      const url = getImageUrl(training.images)
      return url || ''
    }
    return ''
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  onSearch() {
    wx.switchTab({
      url: '/pages/equipment/list/list'
    })
  },

  goToEquipmentList() {
    wx.switchTab({
      url: '/pages/equipment/list/list'
    })
  },

  goToReservationList() {
    wx.navigateTo({
      url: '/pages/reservation/list/list'
    })
  },

  goToTrainingList() {
    wx.switchTab({
      url: '/pages/training/list/list'
    })
  },

  goToNoticeList() {
    wx.navigateTo({
      url: '/pages/notice/list/list'
    })
  },

  goToEquipmentDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({
      url: `/pages/equipment/detail/detail?id=${id}`
    })
  },

  goToNoticeDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({
      url: `/pages/notice/detail/detail?id=${id}`
    })
  },

  goToTrainingDetail(e: any) {
    const { id } = e.currentTarget.dataset
    wx.navigateTo({
      url: `/pages/training/detail/detail?id=${id}`
    })
  }
})
