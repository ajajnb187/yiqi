import { getTrainingDetail, enrollTraining, cancelEnrollment } from '../../../api/training'
import { getImageUrl } from '../../../utils/image'

Page({
  data: {
    id: 0,
    training: null as any,
    userId: 0,
    enrolled: false,
    enrollmentStatus: '',
    canEnroll: false,
    statusMessage: ''
  },

  onLoad(options: any) {
    const { id } = options
    const userId = wx.getStorageSync('userId')
    this.setData({ id: parseInt(id), userId })
    this.loadDetail()
  },

  async loadDetail() {
    try {
      const res = await getTrainingDetail(this.data.id)
      const training = res.data
      
      // 处理图片URL
      training.imageUrl = getImageUrl(training.images)
      
      // 检查是否可以报名
      const checkResult = this.checkCanEnroll(training)
      
      this.setData({ 
        training, 
        enrolled: training.enrolled || false,
        enrollmentStatus: training.enrollmentStatus || '',
        canEnroll: checkResult.canEnroll,
        statusMessage: checkResult.message
      })
    } catch (error) {
      console.error('加载详情失败:', error)
    }
  },

  // 检查是否可以报名
  checkCanEnroll(training: any): { canEnroll: boolean, message: string } {
    // 已经报名（ENROLLED或APPROVED状态）
    if (training.enrolled && (training.enrollmentStatus === 'ENROLLED' || training.enrollmentStatus === 'APPROVED')) {
      return { 
        canEnroll: false, 
        message: '已报名' 
      }
    }
    
    // 其他状态的历史记录
    if (training.enrollmentStatus) {
      const statusMap: any = {
        'ATTENDED': '已参加该培训',
        'PASSED': '已通过该培训',
        'FAILED': '未通过该培训',
        'APPROVED_LEAVE': '已请假',
        'CANCELLED': '已取消，可重新报名'
      }
      const msg = statusMap[training.enrollmentStatus]
      if (msg) {
        // 除了CANCELLED，其他状态不能重新报名
        if (training.enrollmentStatus === 'CANCELLED') {
          // 可以重新报名
        } else {
          return { canEnroll: false, message: msg }
        }
      }
    }

    // 检查培训状态
    if (training.status === 'COMPLETED') {
      return { canEnroll: false, message: '培训已结束' }
    }
    if (training.status === 'CANCELLED') {
      return { canEnroll: false, message: '培训已取消' }
    }

    // 检查报名人数
    if (training.enrolledCount >= training.capacity) {
      return { canEnroll: false, message: '报名已满' }
    }

    // 检查时间
    const now = new Date()
    const trainingDate = new Date(training.trainingDate)
    const trainingDateTime = new Date(`${training.trainingDate} ${training.startTime}`)
    
    // 如果培训日期已过，不能报名
    if (trainingDateTime < now) {
      return { canEnroll: false, message: '培训已开始，无法报名' }
    }

    // 可以报名
    return { canEnroll: true, message: '可以报名' }
  },

  async onEnroll() {
    if (!this.data.userId) {
      wx.showToast({ title: '请先登录', icon: 'none' })
      return
    }

    // 检查是否可以报名
    if (!this.data.canEnroll && !this.data.enrolled) {
      wx.showToast({ 
        title: this.data.statusMessage, 
        icon: 'none',
        duration: 2000
      })
      return
    }
    
    try {
      wx.showLoading({ title: '处理中...' })
      
      if (this.data.enrolled) {
        // 只有在 ENROLLED（待审核）或 APPROVED（已批准）状态才能取消报名
        if (this.data.enrollmentStatus !== 'ENROLLED' && this.data.enrollmentStatus !== 'APPROVED') {
          wx.hideLoading()
          wx.showToast({ 
            title: '当前状态不支持取消报名', 
            icon: 'none',
            duration: 2000
          })
          return
        }
        
        // 确认取消
        const res = await wx.showModal({
          title: '确认取消',
          content: '确定要取消报名吗？',
          confirmText: '确定',
          cancelText: '取消'
        })
        
        if (!res.confirm) {
          wx.hideLoading()
          return
        }
        
        // 取消报名
        await cancelEnrollment(this.data.id)
        wx.hideLoading()
        wx.showToast({ title: '已取消报名', icon: 'success' })
      } else {
        // 报名
        await enrollTraining(this.data.id)
        wx.hideLoading()
        wx.showToast({ title: '报名成功', icon: 'success' })
      }
      
      // 重新加载详情
      setTimeout(() => {
        this.loadDetail()
      }, 800)
    } catch (error: any) {
      wx.hideLoading()
      console.error('报名操作失败:', error)
      
      // 处理特定错误消息
      const errorMsg = error?.message || error?.toString() || ''
      if (errorMsg.includes('已报名')) {
        // 如果是已报名的错误，重新加载详情以更新状态
        wx.showToast({ title: '您已报名该培训', icon: 'none' })
        setTimeout(() => {
          this.loadDetail()
        }, 800)
      } else {
        wx.showToast({ 
          title: errorMsg || '操作失败，请稍后重试', 
          icon: 'none',
          duration: 2000
        })
      }
    }
  }
})
