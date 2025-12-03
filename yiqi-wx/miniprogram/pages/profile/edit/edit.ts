import { getUserInfo, updateUser } from '../../../api/user'

Page({
  data: {
    userId: 0,
    realName: '',
    email: '',
    phone: '',
    loading: false
  },

  onLoad() {
    const userId = wx.getStorageSync('userId')
    this.setData({ userId })
    this.loadUserInfo()
  },

  async loadUserInfo() {
    try {
      const res = await getUserInfo(this.data.userId)
      const { realName, email, phone } = res.data
      this.setData({ realName, email, phone })
    } catch (error) {
      console.error('加载用户信息失败:', error)
    }
  },

  onInputChange(e: any) {
    const { field } = e.currentTarget.dataset
    this.setData({ [field]: e.detail.value })
  },

  async onSubmit() {
    const { userId, realName, email, phone } = this.data

    // 验证真实姓名
    if (!realName) {
      wx.showToast({ title: '请输入真实姓名', icon: 'none' })
      return
    }

    // 验证手机号：可以为空，但不为空时必须符合格式
    if (phone && phone.trim() !== '') {
      const phoneRegex = /^1[3-9]\d{9}$/
      if (!phoneRegex.test(phone)) {
        wx.showToast({ title: '手机号格式不正确', icon: 'none' })
        return
      }
    }

    this.setData({ loading: true })

    try {
      // phone为空字符串时转为null
      const submitData = {
        id: userId,
        realName,
        email: email || null,
        phone: phone && phone.trim() !== '' ? phone : null
      }
      
      await updateUser(submitData)
      wx.showToast({ title: '保存成功', icon: 'success' })
      
      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    } catch (error) {
      console.error('保存失败:', error)
      wx.showToast({ title: '保存失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  }
})
