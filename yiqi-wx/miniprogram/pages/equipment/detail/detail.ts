import { getEquipmentDetail } from '../../../api/equipment'
import { checkFavorite, addFavorite, removeFavorite } from '../../../api/favorite'
import { getEquipmentConsultations, submitConsultation } from '../../../api/consultation'
import { getEquipmentFeeList, calculateFee } from '../../../api/equipmentFee'
import { createReservation, checkTimeConflict, getOccupiedTimes } from '../../../api/reservation'
import { getImageUrl } from '../../../utils/image'

Page({
  data: {
    id: 0,
    equipment: null as any,
    isFavorited: false,
    consultations: [] as any[],
    userId: 0,
    loading: true,
    showChatDialog: false,
    showReservationDialog: false,
    feeList: [] as any[],
    userType: 'INTERNAL' as string, // 用户类型：INTERNAL-校内，EXTERNAL-校外
    currentUserFee: null as any, // 当前用户适用的收费标准
    // 预约表单数据
    reservationForm: {
      date: '',
      startTime: '',
      endTime: '',
      purpose: ''
    },
    minDate: '', // 最小日期（今天）
    maxDate: '', // 最大日期（90天后）
    allTimeSlots: [] as string[], // 所有时间段(8:00-20:00)
    availableStartTimes: [] as string[], // 可选开始时间
    availableEndTimes: [] as string[], // 可选结束时间
    occupiedTimes: [] as any[] // 已占用时间段
  },

  onLoad(options: any) {
    const { id } = options
    if (id) {
      this.setData({ id: parseInt(id) })
      const userId = wx.getStorageSync('userId')
      this.setData({ userId })
      
      // 初始化日期范围
      const today = new Date()
      const maxDate = new Date(Date.now() + 90 * 24 * 60 * 60 * 1000)
      this.setData({
        minDate: this.formatDate(today),
        maxDate: this.formatDate(maxDate)
      })
      
      // 获取用户身份类型
      this.loadUserType()
      this.loadData()
    }
  },

  // 获取用户身份类型
  loadUserType() {
    try {
      const userInfo = wx.getStorageSync('userInfo')
      if (userInfo && userInfo.identityType) {
        // 判断是否为校外用户
        const isExternal = userInfo.identityType === 'EXTERNAL'
        this.setData({ 
          userType: isExternal ? 'EXTERNAL' : 'INTERNAL' 
        })
        console.log('用户类型:', isExternal ? '校外用户' : '校内用户')
      }
    } catch (error) {
      console.error('获取用户类型失败:', error)
      // 默认为校内用户
      this.setData({ userType: 'INTERNAL' })
    }
  },

  async loadData() {
    this.setData({ loading: true })
    try {
      await Promise.all([
        this.loadEquipmentDetail(),
        this.loadFeeList(),
        this.checkFavoriteStatus(),
        this.loadConsultations()
      ])
    } finally {
      this.setData({ loading: false })
    }
  },

  // 加载设备详情
  async loadEquipmentDetail() {
    try {
      const res = await getEquipmentDetail(this.data.id)
      const equipment = res.data
      // 处理图片URL（和设备列表完全一样）
      equipment.imageUrl = getImageUrl(equipment.images)
      this.setData({ equipment })
    } catch (error) {
      console.error('加载设备详情失败:', error)
    }
  },

  // 加载收费标准
  async loadFeeList() {
    try {
      const res = await getEquipmentFeeList(this.data.id)
      let feeList = (res.data || []).map((fee: any) => ({
        ...fee,
        unitPrice: fee.unitPrice || '0.00',
        unit: this.getUnitText(fee.chargeType),
        isCurrent: fee.userType === this.data.userType // 标记当前用户适用的收费
      }))
      
      // 找到当前用户适用的收费标准
      const currentUserFee = feeList.find((fee: any) => fee.userType === this.data.userType)
      
      // 按当前用户类型排序：当前用户的放在前面
      feeList.sort((a: any, b: any) => {
        if (a.isCurrent && !b.isCurrent) return -1
        if (!a.isCurrent && b.isCurrent) return 1
        return 0
      })
      
      this.setData({ 
        feeList,
        currentUserFee: currentUserFee || (feeList.length > 0 ? feeList[0] : null)
      })
      console.log('收费标准加载成功:', feeList)
      console.log('当前用户适用:', currentUserFee)
    } catch (error) {
      console.error('加载收费标准失败:', error)
      this.setData({ feeList: [], currentUserFee: null })
    }
  },

  // 获取计费单位文本
  getUnitText(chargeType: string): string {
    switch (chargeType) {
      case 'HOUR': return '小时'
      case 'SAMPLE': return '样品'
      case 'TIMES': return '次'
      default: return '次'
    }
  },

  // 检查收藏状态
  async checkFavoriteStatus() {
    if (!this.data.userId) return
    
    try {
      const res = await checkFavorite(this.data.userId, this.data.id)
      this.setData({ isFavorited: res.data })
    } catch (error) {
      console.error('检查收藏状态失败:', error)
    }
  },

  // 加载咨询列表
  async loadConsultations() {
    try {
      const res = await getEquipmentConsultations(this.data.id)
      this.setData({ consultations: res.data || [] })
    } catch (error) {
      console.error('加载咨询列表失败:', error)
    }
  },

  // 切换收藏
  async toggleFavorite() {
    if (!this.data.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      })
      return
    }

    try {
      if (this.data.isFavorited) {
        await removeFavorite(this.data.userId, this.data.id)
        wx.showToast({
          title: '已取消收藏',
          icon: 'success'
        })
      } else {
        await addFavorite(this.data.userId, this.data.id)
        wx.showToast({
          title: '收藏成功',
          icon: 'success'
        })
      }
      this.setData({ isFavorited: !this.data.isFavorited })
    } catch (error) {
      console.error('操作收藏失败:', error)
    }
  },

  // 预览图片
  previewImage() {
    const { equipment } = this.data
    if (equipment && equipment.imageUrl) {
      wx.previewImage({
        urls: [equipment.imageUrl],
        current: equipment.imageUrl
      })
    }
  },

  // 打开预约弹窗
  goToReservation() {
    if (!this.data.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      })
      setTimeout(() => {
        wx.navigateTo({
          url: '/pages/login/login'
        })
      }, 1500)
      return
    }

    // 初始化时间段
    this.initTimeSlots()
    const today = this.formatDate(new Date())
    this.setData({ 
      showReservationDialog: true,
      'reservationForm.date': today,
      'reservationForm.startTime': '',
      'reservationForm.endTime': '',
      'reservationForm.purpose': ''
    })
    
    // 加载今天的已占用时间段
    this.loadOccupiedTimes()
  },

  // 初始化时间段（8:00-20:00，每小时一个时间点）
  initTimeSlots() {
    const slots: string[] = []
    for (let i = 8; i <= 20; i++) {
      slots.push(`${String(i).padStart(2, '0')}:00`)
    }
    this.setData({ 
      allTimeSlots: slots,
      availableStartTimes: [...slots],
      availableEndTimes: [...slots]
    })
  },

  // 格式化日期
  formatDate(date: Date): string {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  },

  // 选择日期
  onDateChange(e: any) {
    const selectedDate = e.detail.value
    const today = this.formatDate(new Date())
    
    // 验证不能选择过去的日期
    if (selectedDate < today) {
      wx.showToast({ 
        title: '不能选择过去的日期', 
        icon: 'none' 
      })
      return
    }
    
    this.setData({ 
      'reservationForm.date': selectedDate,
      'reservationForm.startTime': '',
      'reservationForm.endTime': ''
    })
    
    // 加载当天已占用时间段
    this.loadOccupiedTimes()
  },

  // 加载已占用时间段
  async loadOccupiedTimes() {
    try {
      const res = await getOccupiedTimes(this.data.id, this.data.reservationForm.date)
      const occupied = res.data || []
      this.setData({ occupiedTimes: occupied })
      
      // 更新可选时间段
      this.updateAvailableTimes()
    } catch (error) {
      console.error('加载已占用时间段失败:', error)
      this.setData({ occupiedTimes: [] })
      this.updateAvailableTimes()
    }
  },

  // 更新可选时间段（过滤已被占用的时间）
  updateAvailableTimes() {
    const { allTimeSlots, occupiedTimes, reservationForm } = this.data
    const selectedDate = reservationForm.date
    const now = new Date()
    const today = this.formatDate(now)
    const currentHour = now.getHours()
    
    // 过滤开始时间：移除已被占用的和过去的时间
    const availableStart = allTimeSlots.filter(time => {
      const hour = parseInt(time.split(':')[0])
      
      // 如果是今天，过滤掉已经过去的时间
      if (selectedDate === today && hour <= currentHour) {
        return false
      }
      
      // 检查是否被占用
      return !this.isTimeOccupied(time)
    })
    
    this.setData({ 
      availableStartTimes: availableStart
    })
  },

  // 判断时间点是否被占用
  isTimeOccupied(time: string): boolean {
    const { occupiedTimes } = this.data
    if (!occupiedTimes || occupiedTimes.length === 0) {
      return false
    }
    
    const checkMinutes = this.timeToMinutes(time)
    
    // 检查是否在任何已占用时间段内
    for (const slot of occupiedTimes) {
      const startMinutes = this.timeToMinutes(slot.startTime)
      const endMinutes = this.timeToMinutes(slot.endTime)
      
      // 如果当前时间在已占用时间段内，则被占用
      if (checkMinutes >= startMinutes && checkMinutes < endMinutes) {
        return true
      }
    }
    
    return false
  },

  // 将时间转换为分钟数
  timeToMinutes(time: string): number {
    const [hour, minute] = time.split(':').map(Number)
    return hour * 60 + (minute || 0)
  },

  // 选择开始时间
  onStartTimeChange(e: any) {
    const index = e.detail.value
    const selectedTime = this.data.availableStartTimes[index]
    
    this.setData({ 
      'reservationForm.startTime': selectedTime,
      'reservationForm.endTime': '' // 重置结束时间
    })
    
    // 更新可选结束时间（必须大于开始时间）
    this.updateAvailableEndTimes(selectedTime)
  },

  // 更新可选结束时间
  updateAvailableEndTimes(startTime: string) {
    const { allTimeSlots, occupiedTimes } = this.data
    const startMinutes = this.timeToMinutes(startTime)
    
    // 过滤结束时间：必须大于开始时间，且不能跨过已占用时间段
    const availableEnd = allTimeSlots.filter(time => {
      const endMinutes = this.timeToMinutes(time)
      
      // 必须大于开始时间
      if (endMinutes <= startMinutes) {
        return false
      }
      
      // 检查从开始到结束的时间段是否有冲突
      for (const slot of occupiedTimes) {
        const occupiedStart = this.timeToMinutes(slot.startTime)
        const occupiedEnd = this.timeToMinutes(slot.endTime)
        
        // 如果已占用时间段在选择的时间范围内，则不能选择
        if (occupiedStart < endMinutes && occupiedEnd > startMinutes) {
          return false
        }
      }
      
      return true
    })
    
    this.setData({ availableEndTimes: availableEnd })
  },

  // 选择结束时间
  onEndTimeChange(e: any) {
    const index = e.detail.value
    const selectedTime = this.data.availableEndTimes[index]
    this.setData({ 'reservationForm.endTime': selectedTime })
  },

  // 输入预约目的
  onPurposeInput(e: any) {
    this.setData({ 'reservationForm.purpose': e.detail.value })
  },

  // 关闭预约弹窗
  closeReservationDialog() {
    this.setData({ showReservationDialog: false })
  },

  // 提交预约
  async submitReservation() {
    const { date, startTime, endTime, purpose } = this.data.reservationForm
    
    // 验证表单
    if (!date) {
      wx.showToast({ title: '请选择日期', icon: 'none' })
      return
    }
    if (!startTime) {
      wx.showToast({ title: '请选择开始时间', icon: 'none' })
      return
    }
    if (!endTime) {
      wx.showToast({ title: '请选择结束时间', icon: 'none' })
      return
    }
    if (startTime >= endTime) {
      wx.showToast({ title: '结束时间必须大于开始时间', icon: 'none' })
      return
    }
    if (!purpose || purpose.trim() === '') {
      wx.showToast({ title: '请填写预约目的', icon: 'none' })
      return
    }

    const startDateTime = `${date} ${startTime}:00`
    const endDateTime = `${date} ${endTime}:00`

    // 验证设备ID
    if (!this.data.id || this.data.id === 0) {
      wx.showToast({ title: '设备ID无效', icon: 'none' })
      return
    }

    console.log('检查冲突参数:', {
      equipmentId: this.data.id,
      startTime: startDateTime,
      endTime: endDateTime
    })

    try {
      wx.showLoading({ title: '提交中...' })

      // 检查时间冲突
      const conflictRes = await checkTimeConflict(this.data.id, startDateTime, endDateTime)
      if (conflictRes.data === true) {
        wx.hideLoading()
        wx.showToast({ title: '该时间段已被预约', icon: 'none' })
        return
      }

      // 创建预约
      const userInfo = wx.getStorageSync('userInfo')
      await createReservation({
        equipmentId: this.data.id,
        userId: this.data.userId,
        userName: userInfo?.realName || userInfo?.username || '未知',
        userType: this.data.userType,
        reservationType: 'SELF_SERVICE',
        startTime: startDateTime,
        endTime: endDateTime,
        purpose: purpose.trim(),
        status: 'PENDING'
      })

      wx.hideLoading()
      wx.showToast({ title: '预约成功', icon: 'success' })
      this.setData({ showReservationDialog: false })
      
      // 刷新数据
      setTimeout(() => {
        this.loadData()
      }, 1500)
    } catch (error: any) {
      wx.hideLoading()
      console.error('创建预约失败:', error)
      wx.showToast({ 
        title: error.message || '预约失败，请重试', 
        icon: 'none' 
      })
    }
  },

  // 咨询设备 - 打开聊天对话框
  onConsult() {
    if (!this.data.userId) {
      wx.showToast({
        title: '请先登录',
        icon: 'none'
      })
      wx.navigateTo({
        url: '/pages/login/login'
      })
      return
    }

    this.setData({
      showChatDialog: true
    })
  },

  // 关闭聊天对话框
  onCloseChatDialog() {
    this.setData({
      showChatDialog: false
    })
  },

  // 下拉刷新
  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh()
    })
  }
})
