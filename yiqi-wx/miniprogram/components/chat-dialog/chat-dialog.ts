Component({
  properties: {
    show: {
      type: Boolean,
      value: false
    },
    equipmentId: {
      type: Number,
      value: 0
    }
  },

  data: {
    messages: [] as any[],
    inputMessage: '',
    wsConnected: false,
    scrollId: '',
    userId: 0
  },

  socketTask: null as any,

  lifetimes: {
    attached() {
      const userId = wx.getStorageSync('userId')
      this.setData({ userId })
    }
  },

  observers: {
    'show': function(show) {
      console.log('聊天框状态变化:', show ? '打开' : '关闭')
      if (show) {
        // 延迟初始化，确保之前的清理完成
        setTimeout(() => {
          this.initChat()
        }, 100)
      } else {
        this.cleanup()
      }
    }
  },

  methods: {
    // 初始化聊天（只在首次或消息为空时加载历史）
    initChat() {
      const { messages } = this.data
      
      // 如果已经有消息，说明不是第一次打开，只需重连WebSocket
      if (messages.length > 0) {
        console.log('已有历史消息，只重连WebSocket')
        this.connectWebSocket()
      } else {
        // 第一次打开，需要加载历史消息
        console.log('首次打开，加载历史消息')
        this.loadHistory()
        this.connectWebSocket()
      }
    },

    // 加载历史消息（和Vue前端完全一样）
    async loadHistory() {
      const { equipmentId, userId } = this.data
      const sessionId = `${equipmentId}_${userId}`
      
      if (!sessionId) {
        console.log('sessionId为空，跳过加载历史消息')
        return
      }
      
      try {
        // 获取token
        const token = wx.getStorageSync('token')
        console.log('📝 加载历史消息:', sessionId, 'token:', token ? '存在' : '不存在')
        
        // 使用wx.request发送请求（和Vue前端API路径一致）
        const res: any = await new Promise((resolve, reject) => {
          wx.request({
            url: `http://localhost:8080/api/chat/messages/${sessionId}`,  // 修正API路径
            method: 'GET',
            data: { limit: 50 },
            header: {
              'Content-Type': 'application/json',
              'satoken': token || ''
            },
            success: resolve,
            fail: reject
          })
        })

        console.log('历史消息响应:', res)

        if (res.statusCode === 200 && res.data) {
          if (res.data.length > 0) {
            // 后端返回按时间升序排列的消息
            const messages = res.data.map((msg: any) => ({
              id: msg.id,
              content: msg.content,
              senderId: String(msg.senderId),
              senderType: msg.senderType,
              createTime: msg.createTime,
              time: this.formatTime(msg.createTime),
              isMine: msg.senderType === 'USER'
            }))

            // 按时间升序排序（防御性编程）
            messages.sort((a: any, b: any) => {
              const timeA = new Date(a.createTime).getTime()
              const timeB = new Date(b.createTime).getTime()
              return timeA - timeB
            })

            console.log(`📝 加载了 ${messages.length} 条历史消息`)
            messages.forEach((msg: any, index: number) => {
              console.log(`  ${index + 1}. [${msg.createTime}] ${msg.senderType}: ${msg.content}`)
            })
            
            this.setData({ messages })
            this.scrollToBottom()
          } else {
            console.log('暂无历史消息，这是新对话')
            this.setData({ messages: [] })
          }
        }
      } catch (error) {
        console.error('❌ 加载历史消息失败:', error)
      }
    },

    // 连接WebSocket
    connectWebSocket() {
      const { equipmentId, userId } = this.data
      
      if (!userId || !equipmentId) {
        wx.showToast({
          title: '参数缺失',
          icon: 'none'
        })
        return
      }

      // 先关闭旧连接（如果存在）
      if (this.socketTask) {
        console.log('关闭旧的WebSocket连接')
        try {
          this.socketTask.close({
            success: () => {
              console.log('旧连接已关闭')
            }
          })
        } catch (error) {
          console.error('关闭旧连接失败:', error)
        }
        this.socketTask = null
      }

      const wsUrl = `ws://localhost:8080/api/ws/chat/${equipmentId}/${userId}/USER`
      
      console.log('创建新的WebSocket连接:', wsUrl)

      const socketTask = wx.connectSocket({
        url: wsUrl,
        success: () => {
          console.log('WebSocket连接成功')
        },
        fail: (err) => {
          console.error('WebSocket连接失败:', err)
          wx.showToast({
            title: '连接失败',
            icon: 'none'
          })
        }
      })

      // 监听连接打开
      socketTask.onOpen(() => {
        console.log('WebSocket已连接')
        this.setData({ wsConnected: true })
        wx.showToast({
          title: '连接成功',
          icon: 'success'
        })
      })

      // 监听消息
      socketTask.onMessage((result) => {
        try {
          const data = JSON.parse(result.data)
          if (data.type !== 'connect') {
            const newMsg = {
              id: Date.now(),
              content: data.content,
              senderId: data.senderId,
              senderType: data.senderType || 'ADMIN',
              createTime: new Date().toISOString(),
              time: this.formatTime(new Date().toISOString()),
              isMine: data.senderType === 'USER'
            }
            
            this.setData({
              messages: [...this.data.messages, newMsg]
            })
            this.scrollToBottom()
          }
        } catch (error) {
          console.error('解析消息失败:', error)
        }
      })

      // 监听错误
      socketTask.onError((err) => {
        console.error('WebSocket错误:', err)
        this.setData({ wsConnected: false })
        wx.showToast({
          title: '连接异常',
          icon: 'none'
        })
      })

      // 监听关闭
      socketTask.onClose(() => {
        console.log('WebSocket已关闭')
        this.setData({ wsConnected: false })
      })

      // 保存socket实例
      this.socketTask = socketTask
    },

    // 输入消息
    onInput(e: any) {
      this.setData({
        inputMessage: e.detail.value
      })
    },

    // 发送消息
    onSend() {
      const { inputMessage, wsConnected, userId } = this.data
      
      console.log('点击发送:', { inputMessage, wsConnected, userId })
      
      if (!inputMessage || !inputMessage.trim()) {
        wx.showToast({
          title: '请输入消息',
          icon: 'none'
        })
        return
      }

      if (!wsConnected) {
        wx.showToast({
          title: '未连接到服务器',
          icon: 'none'
        })
        return
      }

      const message = {
        content: inputMessage.trim(),
        senderId: userId,
        senderType: 'USER',
        messageType: 'TEXT'
      }

      try {
        if (!this.socketTask) {
          wx.showToast({
            title: 'WebSocket未连接',
            icon: 'none'
          })
          return
        }

        this.socketTask.send({
          data: JSON.stringify(message),
          success: () => {
            console.log('消息发送成功')
            // 添加到消息列表
            const newMsg = {
              id: Date.now(),
              ...message,
              createTime: new Date().toISOString(),
              time: this.formatTime(new Date().toISOString()),
              isMine: true
            }

            this.setData({
              messages: [...this.data.messages, newMsg],
              inputMessage: ''
            })
            this.scrollToBottom()
          },
          fail: (err: any) => {
            console.error('发送失败:', err)
            wx.showToast({
              title: '发送失败',
              icon: 'none'
            })
          }
        })
      } catch (error) {
        console.error('发送异常:', error)
        wx.showToast({
          title: '发送异常',
          icon: 'none'
        })
      }
    },

    // 关闭对话框
    onClose() {
      this.triggerEvent('close')
    },

    // 清理资源（关闭WebSocket但保留消息历史）
    cleanup() {
      console.log('开始清理资源')
      if (this.socketTask) {
        try {
          this.socketTask.close({
            success: () => {
              console.log('✅ WebSocket连接已正确关闭')
            },
            fail: (err: any) => {
              console.error('❌ WebSocket关闭失败:', err)
            }
          })
        } catch (error) {
          console.error('❌ 关闭WebSocket异常:', error)
        }
        this.socketTask = null
      } else {
        console.log('没有活动的WebSocket连接需要关闭')
      }
      // 只清理WebSocket连接状态和输入框，不清空历史消息
      this.setData({
        inputMessage: '',
        wsConnected: false
      })
    },

    // 滚动到底部
    scrollToBottom() {
      if (this.data.messages.length > 0) {
        const lastMsg = this.data.messages[this.data.messages.length - 1]
        this.setData({
          scrollId: `msg-${lastMsg.id}`
        })
      }
    },

    // 格式化时间
    formatTime(timeStr: string) {
      const date = new Date(timeStr)
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${hours}:${minutes}`
    }
  }
})
