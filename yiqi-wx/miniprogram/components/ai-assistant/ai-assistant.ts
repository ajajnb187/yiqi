import { chat, recommendEquipment, checkConflict } from '../../api/ai'
import { getEquipmentPage } from '../../api/equipment'

Component({
  properties: {},

  data: {
    btnX: 0,
    btnY: 0,
    isDialogShow: false,
    currentMode: 'chat',
    messages: [] as any[],
    inputMessage: '',
    isLoading: false,
    scrollToView: '',
    recommendInput: '',
    recommendResult: '',
    conflictForm: {
      equipmentId: 0,
      startTime: '',
      endTime: ''
    },
    conflictResult: '',
    equipmentList: [] as any[],
    equipmentIndex: -1,
    dateTimeRange: [
      [],
      ['08', '09', '10', '11', '12', '13', '14', '15', '16', '17', '18'],
      ['00', '30']
    ],
    startTimeIndex: [0, 0, 0],
    endTimeIndex: [0, 0, 0]
  },

  methods: {
    stopMove() {
      return false
    },

    openDialog() {
      this.setData({
        isDialogShow: true
      })
      this.loadEquipmentList()
      this.generateDateOptions()
    },

    closeDialog() {
      this.setData({
        isDialogShow: false
      })
    },

    /**
     * 切换模式
     */
    switchMode(e: any) {
      const mode = e.currentTarget.dataset.mode
      this.setData({
        currentMode: mode,
        recommendResult: '',
        conflictResult: ''
      })
    },

    /**
     * 输入消息
     */
    onInput(e: any) {
      this.setData({
        inputMessage: e.detail.value
      })
    },

    /**
     * 发送消息
     */
    async sendMessage() {
      const message = this.data.inputMessage.trim()
      if (!message || this.data.isLoading) return

      // 添加用户消息
      const userMessage = {
        id: Date.now(),
        role: 'user',
        content: message
      }
      
      this.setData({
        messages: [...this.data.messages, userMessage],
        inputMessage: '',
        isLoading: true
      })
      
      // 滚动到底部
      this.scrollToBottom()

      try {
        // 调用AI接口
        const res = await chat(message)
        
        // 添加AI回复
        const aiMessage = {
          id: Date.now() + 1,
          role: 'assistant',
          content: res.data
        }
        
        this.setData({
          messages: [...this.data.messages, aiMessage],
          isLoading: false
        })
        
        // 滚动到底部
        this.scrollToBottom()
      } catch (error: any) {
        console.error('AI对话失败:', error)
        wx.showToast({
          title: error.message || 'AI服务异常',
          icon: 'none'
        })
        this.setData({
          isLoading: false
        })
      }
    },

    /**
     * 滚动到底部
     */
    scrollToBottom() {
      const index = this.data.messages.length
      this.setData({
        scrollToView: this.data.isLoading ? 'msg-loading' : `msg-${index - 1}`
      })
    },

    /**
     * 设备推荐输入
     */
    onRecommendInput(e: any) {
      this.setData({
        recommendInput: e.detail.value
      })
    },

    /**
     * 处理提交
     */
    async handleSubmit() {
      if (this.data.isLoading) return

      if (this.data.currentMode === 'recommend') {
        await this.submitRecommend()
      } else if (this.data.currentMode === 'conflict') {
        await this.submitConflict()
      }
    },

    /**
     * 提交设备推荐
     */
    async submitRecommend() {
      const requirements = this.data.recommendInput.trim()
      if (!requirements) {
        wx.showToast({
          title: '请输入您的需求',
          icon: 'none'
        })
        return
      }

      this.setData({ isLoading: true })

      try {
        const res = await recommendEquipment(requirements)
        this.setData({
          recommendResult: res.data,
          isLoading: false
        })
      } catch (error: any) {
        console.error('设备推荐失败:', error)
        wx.showToast({
          title: error.message || '推荐失败',
          icon: 'none'
        })
        this.setData({ isLoading: false })
      }
    },

    /**
     * 提交冲突检测
     */
    async submitConflict() {
      const { equipmentId, startTime, endTime } = this.data.conflictForm
      
      if (!equipmentId) {
        wx.showToast({
          title: '请选择设备',
          icon: 'none'
        })
        return
      }
      
      if (!startTime || !endTime) {
        wx.showToast({
          title: '请选择时间',
          icon: 'none'
        })
        return
      }

      this.setData({ isLoading: true })

      try {
        const res = await checkConflict(equipmentId, startTime, endTime)
        this.setData({
          conflictResult: res.data,
          isLoading: false
        })
      } catch (error: any) {
        console.error('冲突检测失败:', error)
        wx.showToast({
          title: error.message || '检测失败',
          icon: 'none'
        })
        this.setData({ isLoading: false })
      }
    },

    /**
     * 清空输入
     */
    clearInput() {
      if (this.data.currentMode === 'recommend') {
        this.setData({
          recommendInput: '',
          recommendResult: ''
        })
      } else if (this.data.currentMode === 'conflict') {
        this.setData({
          conflictForm: {
            equipmentId: 0,
            startTime: '',
            endTime: ''
          },
          conflictResult: '',
          equipmentIndex: -1,
          startTimeIndex: [0, 0, 0],
          endTimeIndex: [0, 0, 0]
        })
      }
    },

    /**
     * 加载设备列表
     */
    async loadEquipmentList() {
      try {
        const res = await getEquipmentPage({ 
          current: 1, 
          size: 100,
          status: 'AVAILABLE'
        })
        
        this.setData({
          equipmentList: res.data.records || []
        })
      } catch (error) {
        console.error('加载设备列表失败:', error)
      }
    },

    /**
     * 选择设备
     */
    onEquipmentChange(e: any) {
      const index = e.detail.value
      const equipment = this.data.equipmentList[index]
      
      this.setData({
        equipmentIndex: index,
        'conflictForm.equipmentId': equipment.id
      })
    },

    /**
     * 生成日期选项
     */
    generateDateOptions() {
      const dates = []
      const today = new Date()
      
      for (let i = 0; i < 30; i++) {
        const date = new Date(today)
        date.setDate(today.getDate() + i)
        const dateStr = `${date.getMonth() + 1}月${date.getDate()}日`
        dates.push(dateStr)
      }
      
      this.setData({
        'dateTimeRange[0]': dates
      })
    },

    /**
     * 选择开始时间
     */
    onStartTimeChange(e: any) {
      const value = e.detail.value
      const [dateIdx, hourIdx, minuteIdx] = value
      
      const today = new Date()
      const targetDate = new Date(today)
      targetDate.setDate(today.getDate() + dateIdx)
      
      const year = targetDate.getFullYear()
      const month = String(targetDate.getMonth() + 1).padStart(2, '0')
      const day = String(targetDate.getDate()).padStart(2, '0')
      const hour = this.data.dateTimeRange[1][hourIdx]
      const minute = this.data.dateTimeRange[2][minuteIdx]
      
      const timeStr = `${year}-${month}-${day} ${hour}:${minute}`
      
      this.setData({
        startTimeIndex: value,
        'conflictForm.startTime': timeStr
      })
    },

    /**
     * 选择结束时间
     */
    onEndTimeChange(e: any) {
      const value = e.detail.value
      const [dateIdx, hourIdx, minuteIdx] = value
      
      const today = new Date()
      const targetDate = new Date(today)
      targetDate.setDate(today.getDate() + dateIdx)
      
      const year = targetDate.getFullYear()
      const month = String(targetDate.getMonth() + 1).padStart(2, '0')
      const day = String(targetDate.getDate()).padStart(2, '0')
      const hour = this.data.dateTimeRange[1][hourIdx]
      const minute = this.data.dateTimeRange[2][minuteIdx]
      
      const timeStr = `${year}-${month}-${day} ${hour}:${minute}`
      
      this.setData({
        endTimeIndex: value,
        'conflictForm.endTime': timeStr
      })
    }
  },

  /**
   * 组件生命周期
   */
  lifetimes: {
    attached() {
      const sys = wx.getSystemInfoSync()
      this.setData({
        btnX: sys.windowWidth - 70,
        btnY: sys.windowHeight - 200
      })
    }
  }
})
