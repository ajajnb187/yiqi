import { submitFeedbackApi } from '../../../api/feedback'

Page({
  data: {
    name: '',
    contact: '',
    content: '',
    loading: false
  },

  onInputChange(e: any) {
    const { field } = e.currentTarget.dataset
    this.setData({ [field]: e.detail.value })
  },

  async onSubmit() {
    const { name, content, contact } = this.data

    if (!content) {
      wx.showToast({ title: '请输入反馈内容', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    try {
      await submitFeedbackApi({ name, content, contact })
      wx.showToast({ title: '提交成功', icon: 'success' })
      
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    } catch (error) {
      console.error('提交反馈失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  }
})
