import { getReservationDetail, cancelReservation, startReservation, finishReservation } from '../../../api/reservation'

Page({
  data: {
    id: 0,
    reservation: null as any,
    userId: 0,
    loading: true,
    canStart: false,  // 是否可以开始使用
    timeStatus: ''    // 时间状态提示
  },

  timer: null as any, // 定时器

  onLoad(options: any) {
    const { id } = options
    const userId = wx.getStorageSync('userId')
    this.setData({ id: parseInt(id), userId })
    this.loadDetail()
    
    // 每分钟检查一次时间状态
    this.timer = setInterval(() => {
      this.checkCanStart()
    }, 60000)
  },

  onUnload() {
    // 清除定时器
    if (this.timer) {
      clearInterval(this.timer)
      this.timer = null
    }
  },

  async loadDetail() {
    this.setData({ loading: true })
    try {
      const res = await getReservationDetail(this.data.id)
      this.setData({ reservation: res.data })
      // 检查是否可以开始使用
      this.checkCanStart()
    } catch (error) {
      console.error('加载详情失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  },

  // 检查是否可以开始使用
  checkCanStart() {
    const { reservation } = this.data
    if (!reservation || reservation.status !== 'APPROVED') {
      this.setData({ canStart: false, timeStatus: '' })
      return
    }

    const now = new Date()
    const startTime = new Date(reservation.startTime)
    const endTime = new Date(reservation.endTime)
    
    // 允许提前15分钟开始使用
    const advanceMinutes = 15
    const advanceTime = new Date(startTime.getTime() - advanceMinutes * 60 * 1000)

    if (now < advanceTime) {
      // 还未到预约时间
      const minutesUntilStart = Math.ceil((startTime.getTime() - now.getTime()) / (60 * 1000))
      this.setData({ 
        canStart: false, 
        timeStatus: `距离预约时间还有${minutesUntilStart}分钟` 
      })
    } else if (now > endTime) {
      // 预约时间已过
      this.setData({ 
        canStart: false, 
        timeStatus: '预约时间已过，无法开始使用' 
      })
    } else {
      // 可以开始使用
      this.setData({ 
        canStart: true, 
        timeStatus: '可以开始使用' 
      })
    }
  },

  async onCancel() {
    const res = await wx.showModal({
      title: '提示',
      content: '确定要取消该预约吗？'
    })
    
    if (res.confirm) {
      try {
        await cancelReservation(this.data.id, this.data.userId)
        wx.showToast({ title: '已取消', icon: 'success' })
        this.loadDetail()
      } catch (error) {
        console.error('取消失败:', error)
      }
    }
  },

  async onStart() {
    // 再次验证时间
    if (!this.data.canStart) {
      wx.showToast({ 
        title: this.data.timeStatus || '当前不可开始使用', 
        icon: 'none',
        duration: 2000
      })
      return
    }

    try {
      await startReservation(this.data.id)
      wx.showToast({ title: '已开始使用', icon: 'success' })
      this.loadDetail()
    } catch (error) {
      console.error('开始使用失败:', error)
    }
  },

  async onFinish() {
    try {
      await finishReservation(this.data.id)
      wx.showToast({ title: '已结束使用', icon: 'success' })
      this.loadDetail()
    } catch (error) {
      console.error('结束使用失败:', error)
    }
  }
})
