import { register } from '../../api/user'

Page({
  data: {
    username: '',
    password: '',
    confirmPassword: '',
    email: '',
    phone: '',
    realName: '',
    loading: false
  },

  onInputChange(e: any) {
    const { field } = e.currentTarget.dataset
    this.setData({
      [field]: e.detail.value
    })
  },

  async handleRegister() {
    const { username, password, confirmPassword, email, phone, realName } = this.data

    // 表单验证
    if (!username) {
      wx.showToast({ title: '请输入用户名', icon: 'none' })
      return
    }

    if (username.length < 3) {
      wx.showToast({ title: '用户名至少3个字符', icon: 'none' })
      return
    }

    if (!password) {
      wx.showToast({ title: '请输入密码', icon: 'none' })
      return
    }

    if (password.length < 6) {
      wx.showToast({ title: '密码至少6个字符', icon: 'none' })
      return
    }

    if (password !== confirmPassword) {
      wx.showToast({ title: '两次密码不一致', icon: 'none' })
      return
    }

    if (!realName) {
      wx.showToast({ title: '请输入真实姓名', icon: 'none' })
      return
    }

    this.setData({ loading: true })

    try {
      await register({
        username,
        password,
        email,
        phone,
        realName,
        identityType: 'EXTERNAL'  // 外部用户（对应后端identity_type字段）
      })

      wx.showToast({
        title: '注册成功',
        icon: 'success'
      })

      setTimeout(() => {
        wx.navigateBack()
      }, 1500)

    } catch (error) {
      console.error('注册失败:', error)
    } finally {
      this.setData({ loading: false })
    }
  }
})
