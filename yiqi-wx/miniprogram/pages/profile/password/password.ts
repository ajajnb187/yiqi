import { changePassword } from '../../../api/user'

Page({
  data: {
    userId: 0,
    oldPassword: '',
    newPassword: '',
    confirmPassword: '',
    loading: false
  },

  onLoad() {
    const userId = wx.getStorageSync('userId')
    this.setData({ userId })
  },

  onInputChange(e: any) {
    const { field } = e.currentTarget.dataset
    this.setData({ [field]: e.detail.value })
  },

  async onSubmit() {
    const { userId, oldPassword, newPassword, confirmPassword } = this.data

    if (!oldPassword) {
      wx.showToast({ title: '请输入原密码', icon: 'none' })
      return
    }

    if (!newPassword) {
      wx.showToast({ title: '请输入新密码', icon: 'none' })
      return
    }

    if (newPassword.length < 6) {
      wx.showToast({ title: '密码至少6个字符', icon: 'none' })
      return
    }

    if (newPassword !== confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    try {
      await changePassword(userId, oldPassword, newPassword)
      wx.showToast({ title: '修改成功', icon: 'success' })
      
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    } catch (error) {
      console.error('修改密码失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  }
})
