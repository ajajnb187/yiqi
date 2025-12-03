<template>
  <div class="ai-assistant-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <el-button 
        class="back-button" 
        @click="$router.push('/')" 
        :icon="ArrowLeft"
        circle
      />
      <div class="header-content">
        <h1>🤖 AI智能助手</h1>
        <p>智能设备推荐 · 预约冲突检测 · 数据分析 · 智能问答</p>
      </div>
    </div>

    <!-- 功能快捷入口 -->
    <div class="quick-actions">
      <el-card class="action-card" @click="switchMode('chat')">
        <el-icon><ChatDotRound /></el-icon>
        <h3>智能对话</h3>
        <p>与AI助手自由对话，获取帮助</p>
      </el-card>
      
      <el-card class="action-card" @click="switchMode('recommend')">
        <el-icon><MagicStick /></el-icon>
        <h3>设备推荐</h3>
        <p>根据需求智能推荐合适设备</p>
      </el-card>
      
      <el-card class="action-card" @click="switchMode('conflict')">
        <el-icon><Calendar /></el-icon>
        <h3>预约检测</h3>
        <p>检查时间冲突并推荐时段</p>
      </el-card>
    </div>

    <!-- 主要内容区域 -->
    <el-card class="main-content">
      <!-- 对话模式 -->
      <div v-if="currentMode === 'chat'" class="chat-mode">
        <div class="chat-messages" ref="chatMessages">
          <div 
            v-for="(msg, index) in chatHistory" 
            :key="index" 
            :class="['message', msg.role]"
          >
            <div class="message-avatar">
              <el-icon v-if="msg.role === 'user'"><User /></el-icon>
              <el-icon v-else><Service /></el-icon>
            </div>
            <div class="message-content">
              <div class="message-text" v-html="formatMessage(msg.content)"></div>
              <div class="message-time">{{ msg.time }}</div>
            </div>
          </div>
          
          <div v-if="isLoading" class="message assistant">
            <div class="message-avatar">
              <el-icon><Service /></el-icon>
            </div>
            <div class="message-content">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>AI正在思考...</span>
            </div>
          </div>
        </div>
        
        <div class="chat-input">
          <el-input
            v-model="userInput"
            type="textarea"
            :rows="3"
            placeholder="输入您的问题，比如：有哪些显微镜设备？推荐适合材料分析的设备..."
            @keydown.ctrl.enter="sendMessage"
          />
          <el-button 
            type="primary" 
            :loading="isLoading"
            @click="sendMessage"
          >
            <el-icon><Promotion /></el-icon>
            发送 (Ctrl+Enter)
          </el-button>
        </div>
      </div>

      <!-- 设备推荐模式 -->
      <div v-else-if="currentMode === 'recommend'" class="recommend-mode">
        <h2>🎯 设备智能推荐</h2>
        <p class="mode-desc">描述您的需求，AI将为您推荐最合适的设备</p>
        
        <el-form :model="recommendForm" label-width="100px">
          <el-form-item label="需求描述">
            <el-input
              v-model="recommendForm.requirements"
              type="textarea"
              :rows="5"
              placeholder="例如：我需要做材料表面分析，要求高分辨率，能够观察纳米级结构..."
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" :loading="isLoading" @click="handleRecommend">
              <el-icon><MagicStick /></el-icon>
              获取推荐
            </el-button>
            <el-button @click="recommendForm.requirements = ''">清空</el-button>
          </el-form-item>
        </el-form>
        
        <div v-if="recommendResult" class="result-box">
          <h3>推荐结果</h3>
          <div class="result-content" v-html="formatMessage(recommendResult)"></div>
        </div>
      </div>

      <!-- 预约冲突检测模式 -->
      <div v-else-if="currentMode === 'conflict'" class="conflict-mode">
        <h2>📅 预约冲突检测</h2>
        <p class="mode-desc">检查预约时间是否冲突，获取可用时间段推荐</p>
        
        <el-form :model="conflictForm" label-width="120px">
          <el-form-item label="选择设备">
            <el-select 
              v-model="conflictForm.equipmentId" 
              placeholder="请选择设备"
              filterable
              style="width: 400px"
              :loading="equipmentLoading"
            >
              <el-option
                v-for="item in equipmentList"
                :key="item.id"
                :label="`${item.equipmentName} (${item.model})`"
                :value="item.id"
              />
            </el-select>
          </el-form-item>
          
          <el-form-item label="开始时间">
            <el-date-picker
              v-model="conflictForm.startTime"
              type="datetime"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm"
              placeholder="选择开始时间"
            />
          </el-form-item>
          
          <el-form-item label="结束时间">
            <el-date-picker
              v-model="conflictForm.endTime"
              type="datetime"
              format="YYYY-MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm"
              placeholder="选择结束时间"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" :loading="isLoading" @click="handleCheckConflict">
              <el-icon><Calendar /></el-icon>
              检测冲突
            </el-button>
            <el-button @click="resetConflictForm">重置</el-button>
          </el-form-item>
        </el-form>
        
        <div v-if="conflictResult" class="result-box">
          <h3>检测结果</h3>
          <div class="result-content" v-html="formatMessage(conflictResult)"></div>
        </div>
      </div>

    </el-card>

    <!-- 帮助提示 -->
    <el-card class="help-tips">
      <h3>💡 使用提示</h3>
      <ul>
        <li><strong>智能对话：</strong>可以询问设备信息、预约情况、使用统计等任何问题</li>
        <li><strong>设备推荐：</strong>详细描述您的需求，AI会为您匹配最合适的设备</li>
        <li><strong>预约检测：</strong>选择设备和时间段，检查是否有冲突并获取建议</li>
      </ul>
      <el-divider />
      <p style="color: #909399; font-size: 14px;">
        <el-icon><InfoFilled /></el-icon>
        如需查看平台数据分析报告，请使用管理员账号登录后台管理系统
      </p>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ChatDotRound,
  MagicStick,
  Calendar,
  User,
  Service,
  Loading,
  Promotion,
  InfoFilled,
  ArrowLeft
} from '@element-plus/icons-vue'
import { 
  chat, 
  recommendEquipment, 
  checkConflict,
  healthCheck 
} from '@/api/ai'
import { getEquipmentPage } from '@/api/equipment'

// 当前模式
const currentMode = ref('chat')

// 对话相关
const chatHistory = ref([])
const userInput = ref('')
const isLoading = ref(false)
const chatMessages = ref(null)

// 设备列表
const equipmentList = ref([])
const equipmentLoading = ref(false)

// 设备推荐
const recommendForm = reactive({
  requirements: ''
})
const recommendResult = ref('')

// 预约冲突检测
const conflictForm = reactive({
  equipmentId: null,
  startTime: '',
  endTime: ''
})
const conflictResult = ref('')

// 切换模式
const switchMode = (mode) => {
  currentMode.value = mode
  // 清空结果
  recommendResult.value = ''
  conflictResult.value = ''
}

// 格式化消息（支持换行、加粗等）
const formatMessage = (text) => {
  if (!text) return ''
  
  // 将换行符转换为<br>
  let formatted = text.replace(/\n/g, '<br>')
  
  // 转换列表项
  formatted = formatted.replace(/^[-•]\s/gm, '&bull; ')
  
  // 转换【】标记为加粗
  formatted = formatted.replace(/【([^】]+)】/g, '<strong>$1</strong>')
  
  // 转换✓和✗符号
  formatted = formatted.replace(/✓/g, '<span style="color: #67c23a;">✓</span>')
  formatted = formatted.replace(/✗/g, '<span style="color: #f56c6c;">✗</span>')
  
  return formatted
}

// 发送消息
const sendMessage = async () => {
  if (!userInput.value.trim()) {
    ElMessage.warning('请输入消息内容')
    return
  }
  
  const message = userInput.value.trim()
  const currentTime = new Date().toLocaleTimeString()
  
  // 添加用户消息
  chatHistory.value.push({
    role: 'user',
    content: message,
    time: currentTime
  })
  
  userInput.value = ''
  isLoading.value = true
  
  // 滚动到底部
  await nextTick()
  scrollToBottom()
  
  try {
    const res = await chat(message)
    
    // 添加AI回复
    chatHistory.value.push({
      role: 'assistant',
      content: res.data,
      time: new Date().toLocaleTimeString()
    })
    
    // 滚动到底部
    await nextTick()
    scrollToBottom()
    
  } catch (error) {
    console.error('发送消息失败:', error)
    ElMessage.error('发送失败，请重试')
  } finally {
    isLoading.value = false
  }
}

// 滚动到底部
const scrollToBottom = () => {
  if (chatMessages.value) {
    chatMessages.value.scrollTop = chatMessages.value.scrollHeight
  }
}

// 处理设备推荐
const handleRecommend = async () => {
  if (!recommendForm.requirements.trim()) {
    ElMessage.warning('请输入需求描述')
    return
  }
  
  isLoading.value = true
  try {
    const res = await recommendEquipment(recommendForm.requirements)
    recommendResult.value = res.data
    ElMessage.success('推荐成功')
  } catch (error) {
    console.error('推荐失败:', error)
    ElMessage.error('推荐失败，请重试')
  } finally {
    isLoading.value = false
  }
}

// 处理冲突检测
const handleCheckConflict = async () => {
  if (!conflictForm.equipmentId) {
    ElMessage.warning('请选择设备')
    return
  }
  if (!conflictForm.startTime || !conflictForm.endTime) {
    ElMessage.warning('请选择时间段')
    return
  }
  
  isLoading.value = true
  try {
    const res = await checkConflict(
      conflictForm.equipmentId,
      conflictForm.startTime,
      conflictForm.endTime
    )
    conflictResult.value = res.data
    ElMessage.success('检测完成')
  } catch (error) {
    console.error('检测失败:', error)
    ElMessage.error('检测失败，请重试')
  } finally {
    isLoading.value = false
  }
}

// 重置冲突检测表单
const resetConflictForm = () => {
  conflictForm.equipmentId = null
  conflictForm.startTime = ''
  conflictForm.endTime = ''
  conflictResult.value = ''
}

// 加载设备列表
const loadEquipmentList = async () => {
  equipmentLoading.value = true
  try {
    const res = await getEquipmentPage({ current: 1, size: 100 })
    equipmentList.value = res.data.records || []
  } catch (error) {
    console.error('加载设备列表失败:', error)
    ElMessage.error('加载设备列表失败')
  } finally {
    equipmentLoading.value = false
  }
}

// 组件挂载时检查健康状态并加载设备列表
onMounted(async () => {
  try {
    await healthCheck()
    console.log('AI服务连接正常')
    
    // 添加欢迎消息
    chatHistory.value.push({
      role: 'assistant',
      content: '您好！我是AI智能助手，可以帮您：\n\n' +
               '🔍 查询设备信息\n' +
               '🎯 推荐合适设备\n' +
               '📅 检查预约冲突\n' +
               '📊 分析平台数据\n' +
               '💬 回答您的问题\n\n' +
               '请问有什么可以帮您？',
      time: new Date().toLocaleTimeString()
    })
  } catch (error) {
    console.error('AI服务连接失败:', error)
    ElMessage.warning('AI服务暂时不可用，请稍后再试')
  }
  
  // 加载设备列表
  loadEquipmentList()
})
</script>

<style scoped>
.ai-assistant-container {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  position: relative;
  text-align: center;
  margin-bottom: 30px;
}

.back-button {
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
}

.header-content {
  display: inline-block;
}

.page-header h1 {
  font-size: 32px;
  color: #303133;
  margin-bottom: 10px;
}

.page-header p {
  color: #909399;
  font-size: 16px;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.action-card {
  cursor: pointer;
  text-align: center;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.action-card:hover {
  transform: translateY(-5px);
  border-color: #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.action-card .el-icon {
  font-size: 48px;
  color: #409eff;
  margin-bottom: 10px;
}

.action-card h3 {
  font-size: 18px;
  margin: 10px 0;
  color: #303133;
}

.action-card p {
  color: #909399;
  font-size: 14px;
}

.main-content {
  min-height: 500px;
  margin-bottom: 20px;
}

/* 对话模式样式 */
.chat-mode {
  display: flex;
  flex-direction: column;
  height: 600px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
}

.message {
  display: flex;
  margin-bottom: 20px;
  animation: fadeIn 0.3s;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #409eff;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.message.user .message-avatar {
  background: #67c23a;
}

.message-avatar .el-icon {
  font-size: 24px;
  color: white;
}

.message-content {
  max-width: 70%;
  margin: 0 15px;
}

.message.user .message-content {
  text-align: right;
}

.message-text {
  padding: 12px 16px;
  border-radius: 8px;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  line-height: 1.6;
  word-wrap: break-word;
}

.message.user .message-text {
  background: #409eff;
  color: white;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}

.chat-input {
  display: flex;
  gap: 10px;
  align-items: flex-end;
}

.chat-input .el-textarea {
  flex: 1;
}

/* 推荐模式样式 */
.recommend-mode,
.conflict-mode,
.analysis-mode {
  padding: 20px;
}

.recommend-mode h2,
.conflict-mode h2,
.analysis-mode h2 {
  margin-bottom: 10px;
  color: #303133;
}

.mode-desc {
  color: #909399;
  margin-bottom: 20px;
}

.result-box {
  margin-top: 30px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.result-box h3 {
  margin-bottom: 15px;
  color: #303133;
}

.result-content {
  line-height: 1.8;
  color: #606266;
}

/* 数据分析类型卡片 */
.analysis-types {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 15px;
  margin-bottom: 20px;
}

.analysis-type-card {
  cursor: pointer;
  text-align: center;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.analysis-type-card:hover,
.analysis-type-card.active {
  border-color: #409eff;
  background: #ecf5ff;
}

.analysis-type-card .el-icon {
  font-size: 36px;
  margin-bottom: 10px;
}

.analysis-type-card h4 {
  margin: 10px 0 5px;
  color: #303133;
}

.analysis-type-card p {
  font-size: 14px;
  color: #909399;
}

/* 帮助提示 */
.help-tips {
  background: #fff9e6;
}

.help-tips h3 {
  margin-bottom: 15px;
  color: #303133;
}

.help-tips ul {
  list-style: none;
  padding: 0;
}

.help-tips li {
  margin-bottom: 10px;
  color: #606266;
  line-height: 1.6;
}

.help-tips strong {
  color: #409eff;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .quick-actions {
    grid-template-columns: 1fr 1fr;
  }
  
  .chat-mode {
    height: 500px;
  }
  
  .message-content {
    max-width: 85%;
  }
  
  .analysis-types {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
