import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, logout as logoutApi, getUserInfo } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  
  /**
   * 用户登录
   */
  const userLogin = async (username, password) => {
    try {
      const res = await login(username, password)
      if (res.code === 200) {
        // 后端返回的是 { token: 'xxx', user: {...}, roles: [...] }
        token.value = res.data.token
        userInfo.value = res.data.user
        
        // 保存到本地存储
        localStorage.setItem('token', token.value)
        localStorage.setItem('userId', res.data.user.id) // 保存用户ID
        localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
        localStorage.setItem('roles', JSON.stringify(res.data.roles || [])) // 保存角色列表
        
        return Promise.resolve(res.data.user)
      }
      return Promise.reject(res.message)
    } catch (error) {
      return Promise.reject(error)
    }
  }
  
  /**
   * 用户登出
   */
  const userLogout = async () => {
    try {
      // 调用后端登出接口
      await logoutApi()
    } catch (error) {
      console.error('登出接口调用失败:', error)
    } finally {
      // 无论接口成功与否，都清除本地存储
      token.value = ''
      userInfo.value = null
      localStorage.removeItem('token')
      localStorage.removeItem('userId')
      localStorage.removeItem('userInfo')
      localStorage.removeItem('roles')
    }
  }
  
  /**
   * 获取用户信息
   */
  const fetchUserInfo = async (id) => {
    try {
      const res = await getUserInfo(id)
      if (res.code === 200) {
        userInfo.value = res.data
        localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
        return Promise.resolve(res.data)
      }
      return Promise.reject(res.message)
    } catch (error) {
      return Promise.reject(error)
    }
  }
  
  return {
    token,
    userInfo,
    userLogin,
    userLogout,
    fetchUserInfo
  }
})




