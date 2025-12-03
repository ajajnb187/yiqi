import { getSessionMessages, markAsRead } from '../../../api/chat'

Page({
  data: {
    sessionId: 0,
    userId: 0,
    messages: [] as any[],
    inputContent: ''
  },

  onLoad(options: any) {
    const { sessionId } = options
    const userId = wx.getStorageSync('userId')
    this.setData({ sessionId: parseInt(sessionId), userId })
    this.loadMessages()
    this.markMessagesAsRead()
  },

  async loadMessages() {
    try {
      const res = await getSessionMessages(this.data.sessionId)
      this.setData({ messages: res.data || [] })
      
      // 滚动到底部
      setTimeout(() => {
        wx.pageScrollTo({ scrollTop: 999999, duration: 300 })
      }, 100)
    } catch (error) {
      console.error('加载消息失败:', error)
    }
  },

  async markMessagesAsRead() {
    try {
      await markAsRead(this.data.sessionId, this.data.userId)
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  },

  onInputChange(e: any) {
    this.setData({ inputContent: e.detail.value })
  },

  onSend() {
    const { inputContent } = this.data
    
    if (!inputContent.trim()) {
      wx.showToast({ title: '请输入消息内容', icon: 'none' })
      return
    }

    // 这里需要实现发送消息的逻辑，可能需要WebSocket
    wx.showToast({ title: '发送功能需要WebSocket支持', icon: 'none' })
  }
})
