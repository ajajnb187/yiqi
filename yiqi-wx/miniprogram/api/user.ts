/**
 * 用户相关API
 */
import request, { get, post, put } from '../utils/request'
import type { User, ApiResponse } from '../types/entities'

/**
 * 用户登录请求参数
 */
export interface LoginParams {
  username: string
  password: string
}

/**
 * 用户登录响应（后端返回：{ token, user, roles }）
 */
export interface LoginResponse {
  token: string
  user: {
    id: number
    username: string
    realName?: string
    identityType?: string
    role?: string
    [key: string]: any
  }
  roles: string[]
}

/**
 * 用户注册请求参数
 */
export interface RegisterParams {
  username: string
  password: string
  realName: string
  phone?: string
  email?: string
  identityType?: string  // TEACHER教师,STUDENT学生,RESEARCHER科研人员,EXTERNAL外部用户
  college?: string
  department?: string
  studentId?: string
}

/**
 * 修改密码请求参数
 */
export interface UpdatePasswordParams {
  oldPassword: string
  newPassword: string
}

/**
 * 用户登录
 */
export function login(username: string, password: string) {
  return request<ApiResponse<LoginResponse>>({
    url: '/user/login',
    method: 'POST',
    params: { username, password }  // 使用params，后端用@RequestParam接收
  })
}

/**
 * 用户注册
 */
export function register(data: RegisterParams) {
  return request<ApiResponse<User>>({
    url: '/user/register',
    method: 'POST',
    data
  })
}

/**
 * 用户登出
 */
export function logout() {
  return request({
    url: '/user/logout',
    method: 'POST'
  })
}

/**
 * 获取用户信息
 */
export function getUserInfo(id: number) {
  return get(`/user/info/${id}`)
}

/**
 * 更新用户信息
 */
export function updateUser(data: any) {
  return put('/user/update', data)
}

/**
 * 修改密码
 */
export function changePassword(userId: number, oldPassword: string, newPassword: string) {
  return put('/user/changePassword', null, { userId, oldPassword, newPassword })
}

/**
 * 分页查询用户
 */
export function getUserPage(params: any) {
  return get('/user/page', params)
}

/**
 * 创建用户
 */
export function createUser(data: any) {
  return post('/user', data)
}

/**
 * 更新用户信息（用户自己）
 */
export function updateUserInfo(data: any) {
  return put('/user/update', data)
}

/**
 * 更新用户信息（管理员）
 */
export function updateUserInfoAdmin(data: any) {
  return put('/user/info', data)
}

/**
 * 删除用户
 */
export function deleteUser(id: number) {
  return request({
    url: `/user/${id}`,
    method: 'DELETE'
  })
}

/**
 * 认证用户
 */
export function certifyUser(id: number) {
  return put(`/user/certify/${id}`)
}
