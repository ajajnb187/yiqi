import axios from 'axios'
import { ElMessage } from 'element-plus'

// 为AI请求创建单独的axios实例，超时时间60秒
const aiRequest = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 60000  // AI分析需要更长时间
})

// 请求拦截器
aiRequest.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['satoken'] = token
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
aiRequest.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    console.error('响应错误:', error)
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

/**
 * AI智能体API接口
 */

/**
 * 通用AI对话
 */
export function chat(message) {
  return aiRequest({
    url: '/ai/agent/chat',
    method: 'post',
    data: { message }
  })
}

/**
 * 设备智能推荐
 */
export function recommendEquipment(requirements) {
  return aiRequest({
    url: '/ai/agent/recommend-equipment',
    method: 'post',
    data: { requirements }
  })
}

/**
 * 预约冲突检测
 */
export function checkConflict(equipmentId, startTime, endTime) {
  return aiRequest({
    url: '/ai/agent/check-conflict',
    method: 'post',
    data: { equipmentId, startTime, endTime }
  })
}

/**
 * 生成数据分析报告
 * @param {string} type - 分析类型：overview, equipment, reservation, user
 */
export function generateAnalysisReport(type = 'overview') {
  return aiRequest({
    url: '/ai/agent/analysis-report',
    method: 'get',
    params: { type }
  })
}

/**
 * 设备状态分析
 */
export function analyzeEquipment(equipmentId) {
  return aiRequest({
    url: `/ai/agent/analyze-equipment/${equipmentId}`,
    method: 'get'
  })
}

/**
 * 用户行为分析
 */
export function analyzeUser(userId) {
  return aiRequest({
    url: `/ai/agent/analyze-user/${userId}`,
    method: 'get'
  })
}

/**
 * 智能问答
 */
export function questionAnswer(question) {
  return aiRequest({
    url: '/ai/agent/qa',
    method: 'post',
    data: { question }
  })
}

/**
 * 健康检查
 */
export function healthCheck() {
  return aiRequest({
    url: '/ai/agent/health',
    method: 'get'
  })
}
