import { get, post } from '../utils/request'

export const chat = (message: string) => {
  return post('/ai/agent/chat', { message }, { timeout: 60000 })
}

export const recommendEquipment = (requirements: string) => {
  return post('/ai/agent/recommend-equipment', { requirements }, { timeout: 60000 })
}

export const checkConflict = (equipmentId: number, startTime: string, endTime: string) => {
  return post('/ai/agent/check-conflict', { equipmentId, startTime, endTime }, { timeout: 60000 })
}

export const generateAnalysisReport = (type: string = 'overview') => {
  return get('/ai/agent/analysis-report', { type })
}

export const analyzeEquipment = (equipmentId: number) => {
  return get(`/ai/agent/analyze-equipment/${equipmentId}`)
}

export const analyzeUser = (userId: number) => {
  return get(`/ai/agent/analyze-user/${userId}`)
}

export const questionAnswer = (question: string) => {
  return post('/ai/agent/qa', { question }, { timeout: 60000 })
}

export const healthCheck = () => {
  return get('/ai/agent/health')
}
