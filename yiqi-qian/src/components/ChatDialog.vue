<template>
  <el-dialog
    v-model="dialogVisible"
    width="600px"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <template #header>
      <div class="dialog-header">
        <span class="dialog-title">在线咨询</span>
        <el-button
          class="close-btn"
          type="danger"
          :icon="Close"
          circle
          size="small"
          @click="handleClose"
        >
        </el-button>
      </div>
    </template>
    
    <div class="chat-container">
      <!-- 消息列表 -->
      <div class="message-list" ref="messageListRef">
        <div v-for="msg in messages" :key="msg.id" class="message-item" :class="{'is-mine': isMine(msg)}">
          <!-- 头像：对方在左，我在右（通过is-mine的flex-direction控制） -->
          <el-avatar :size="40" 
            class="message-avatar" 
            :class="[
              isMine(msg) ? 'my-avatar' : '',
              (isMine(msg) && props.isAdmin) || (!isMine(msg) && msg.senderType === 'ADMIN') ? 'admin-avatar' : 'user-avatar'
            ]">
            <el-icon>
              <!-- 客服显示Service图标，用户显示User图标 -->
              <Service v-if="(isMine(msg) && props.isAdmin) || (!isMine(msg) && msg.senderType === 'ADMIN')" />
              <User v-else />
            </el-icon>
          </el-avatar>
          
          <div class="message-wrapper">
            <!-- 发送者名称（只在对方消息显示） -->
            <div class="message-header" v-if="!isMine(msg)">
              <span class="sender-name">{{ msg.senderType === 'ADMIN' ? '客服' : '用户' }}</span>
              <span class="send-time">{{ formatTime(msg.createTime) }}</span>
            </div>
            
            <!-- 消息气泡 -->
            <div class="message-bubble">
              <div class="bubble-content">{{ msg.content }}</div>
            </div>
            
            <!-- 时间（只在我的消息显示） -->
            <div class="message-header" v-if="isMine(msg)">
              <span class="send-time">{{ formatTime(msg.createTime) }}</span>
            </div>
          </div>
        </div>
        <div v-if="messages.length === 0" class="empty-message">
          <el-empty description="暂无消息，开始聊天吧" :image-size="100" />
        </div>
      </div>

      <!-- 输入框 -->
      <div class="input-area">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="3"
          placeholder="请输入您的问题..."
          maxlength="500"
          show-word-limit
        />
        <div class="input-actions">
          <span class="connection-status" :class="{'connected': wsConnected}">
            <el-icon><Connection /></el-icon>
            <span>{{ wsConnected ? '已连接' : '未连接' }}</span>
          </span>
          <el-button 
            type="primary" 
            :icon="ChatDotRound" 
            @click="handleSend" 
            :disabled="!inputMessage.trim() || !wsConnected"
          >
            发送
          </el-button>
        </div>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, nextTick, onUnmounted, watch } from 'vue'
import { ChatDotRound, Connection, Close, User, UserFilled, Service } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getSessionMessages } from '@/api/chat'
import dayjs from 'dayjs'

// Props - 只接受必要的参数
const props = defineProps({
  modelValue: Boolean,
  equipmentId: [String, Number],
  sessionId: String,
  isAdmin: Boolean,
  userId: [String, Number]
})

const emit = defineEmits(['update:modelValue', 'message-sent'])

// 状态
const userStore = useUserStore()
const dialogVisible = ref(props.modelValue || false)
const messages = ref([])
const inputMessage = ref('')
const messageListRef = ref(null)
const wsConnected = ref(false)
let websocket = null

// 获取当前用户ID
const getMyUserId = () => {
  const id = userStore.userInfo?.id
  return id ? String(id) : ''
}

// 获取聊天对象的用户ID（管理员模式下）
const getChatUserId = () => {
  if (props.isAdmin) {
    // 管理员模式：从sessionId提取用户ID
    if (props.sessionId) {
      const parts = props.sessionId.split('_')
      return parts.length > 1 ? String(parts[1]) : ''
    }
    // 或使用传入的userId
    return props.userId ? String(props.userId) : ''
  }
  // 用户模式：使用自己的ID
  return getMyUserId()
}

// ========== 所有函数定义（必须在watch之前）==========

// 初始化聊天
const initChat = async () => {
  console.log('📝 initChat执行')
  await loadHistory()
  connectWebSocket()
}

// 加载历史消息
const loadHistory = async () => {
  const sessionId = props.sessionId || `${props.equipmentId}_${getChatUserId()}`
  if (!sessionId) return
  
  try {
    const res = await getSessionMessages(sessionId, 50)
    if (res.data && res.data.length > 0) {
      // 后端已经按时间升序返回，直接使用
      messages.value = res.data.map(msg => ({
        id: msg.id,
        content: msg.content,
        senderId: String(msg.senderId),
        senderType: msg.senderType,
        createTime: msg.createTime
      }))
      
      // 再次确保按时间排序（防御性编程）
      messages.value.sort((a, b) => {
        const timeA = new Date(a.createTime).getTime()
        const timeB = new Date(b.createTime).getTime()
        return timeA - timeB // 升序：早的在前
      })
      
      console.log('📝 加载了', messages.value.length, '条历史消息（按时间升序）')
      messages.value.forEach((msg, index) => {
        console.log(`  ${index + 1}. [${msg.createTime}] ${msg.senderType}: ${msg.content}`)
      })
      
      scrollToBottom()
    }
  } catch (error) {
    console.error('❌ 加载历史消息失败:', error)
  }
}

// 连接WebSocket
const connectWebSocket = () => {
  const userId = getChatUserId()
  if (!userId) {
    ElMessage.error('用户信息缺失，请先登录')
    return
  }
  
  if (!props.equipmentId) {
    ElMessage.error('设备信息缺失')
    return
  }

  const userType = props.isAdmin ? 'ADMIN' : 'USER'
  const wsUrl = `ws://localhost:8080/api/ws/chat/${props.equipmentId}/${userId}/${userType}`
  
  console.log('🔌 WebSocket连接:', { equipmentId: props.equipmentId, userId, userType, wsUrl })
  
  try {
    websocket = new WebSocket(wsUrl)
    
    websocket.onopen = () => {
      console.log('✅ WebSocket连接成功')
      wsConnected.value = true
      ElMessage.success('连接成功')
    }
    
    websocket.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        if (data.type !== 'connect') {
          messages.value.push({
            id: Date.now(),
            content: data.content,
            senderId: String(data.senderId),
            senderType: data.senderType || 'ADMIN',
            createTime: new Date().toISOString()
          })
          scrollToBottom()
        }
      } catch (error) {
        console.error('❌ 解析消息失败:', error)
      }
    }
    
    websocket.onerror = (error) => {
      console.error('❌ WebSocket错误:', error)
      wsConnected.value = false
      ElMessage.error('连接失败')
    }
    
    websocket.onclose = () => {
      console.log('🔌 WebSocket连接关闭')
      wsConnected.value = false
    }
  } catch (error) {
    console.error('❌ 创建WebSocket失败:', error)
    ElMessage.error('无法建立连接')
  }
}

// 发送消息
const handleSend = () => {
  if (!inputMessage.value.trim() || !wsConnected.value) return
  
  const userType = props.isAdmin ? 'ADMIN' : 'USER'
  const message = {
    content: inputMessage.value.trim(),
    senderId: getChatUserId(),
    senderType: userType,
    messageType: 'TEXT'
  }
  
  try {
    websocket.send(JSON.stringify(message))
    messages.value.push({
      id: Date.now(),
      ...message,
      createTime: new Date().toISOString()
    })
    inputMessage.value = ''
    scrollToBottom()
    emit('message-sent')
  } catch (error) {
    console.error('❌ 发送失败:', error)
    ElMessage.error('发送失败')
  }
}

// 清理资源
const cleanup = () => {
  if (websocket) {
    websocket.close()
    websocket = null
  }
  wsConnected.value = false
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight
    }
  })
}

// 判断消息是否是我发的
const isMine = (msg) => {
  // 用户端：USER类型的消息是我发的，ADMIN是客服发的
  // 管理员端：ADMIN类型的消息是我发的，USER是用户发的
  const result = props.isAdmin ? msg.senderType === 'ADMIN' : msg.senderType === 'USER'
  console.log(`💬 消息判断: "${msg.content}" | senderType=${msg.senderType} | isAdmin=${props.isAdmin} | isMine=${result}`)
  return result
}

// 格式化时间
const formatTime = (time) => {
  return dayjs(time).format('HH:mm:ss')
}

// 关闭对话框
const handleClose = () => {
  dialogVisible.value = false
}

// ========== watch监听器（必须在所有函数定义之后）==========

// 监听modelValue变化
watch(() => props.modelValue, (val) => {
  console.log('🔔 modelValue变化:', val)
  dialogVisible.value = val
  if (val) {
    console.log('🚀 初始化聊天...')
    initChat()
  }
}, { immediate: true })

// 监听dialogVisible变化
watch(dialogVisible, (val) => {
  console.log('🎭 dialogVisible变化:', val)
  emit('update:modelValue', val)
  if (!val) {
    cleanup()
  }
})

// 组件卸载时清理
onUnmounted(cleanup)
</script>

<style scoped lang="scss">
.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .dialog-title {
    font-size: 18px;
    font-weight: 600;
  }
  
  .close-btn {
    &:hover {
      transform: rotate(90deg);
    }
  }
}

.chat-container {
  display: flex;
  flex-direction: column;
  height: 500px;
}

.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: linear-gradient(to bottom, #f7f9fc, #ffffff);
  border-radius: 8px;
  margin-bottom: 16px;
}

.message-item {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
  animation: slideIn 0.3s ease-out;
  
  &.is-mine {
    // 我的消息：反转顺序，头像和气泡在右边
    flex-direction: row-reverse;
    
    .message-wrapper {
      align-items: flex-end;
    }
    
    .message-header {
      justify-content: flex-end;
      text-align: right;
    }
    
    .message-bubble {
      .bubble-content {
        // 我的消息：紫色渐变气泡
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
        border-radius: 18px 18px 4px 18px;
        box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
      }
    }
  }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message-avatar {
  flex-shrink: 0;
  
  .el-icon {
    font-size: 20px;
  }
  
  &.admin-avatar {
    // 客服头像：橙色渐变
    background: linear-gradient(135deg, #ff9a56 0%, #ff6a88 100%);
    color: white;
  }
  
  &.user-avatar {
    // 用户头像：蓝绿渐变
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
  }
  
  &.my-avatar {
    // 我的头像增强效果
    box-shadow: 0 2px 8px rgba(102, 126, 234, 0.4);
  }
}

.message-wrapper {
  display: flex;
  flex-direction: column;
  gap: 4px;
  max-width: calc(100% - 60px); // 留出头像的空间
  min-width: 100px; // 确保至少有最小宽度
}

.message-header {
  display: flex;
  gap: 8px;
  align-items: center;
  font-size: 12px;
  color: #909399;
  padding: 0 4px;
  
  .sender-name {
    font-weight: 600;
    color: #606266;
  }
  
  .send-time {
    font-size: 11px;
    color: #c0c4cc;
  }
}

.message-bubble {
  display: flex; // 确保bubble显示
  
  .bubble-content {
    padding: 12px 16px;
    // 默认样式：对方消息（左侧），白色气泡，左下角尖
    background: white;
    border-radius: 18px 18px 18px 4px;
    word-break: break-word;
    line-height: 1.6;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    font-size: 14px;
    position: relative;
    transition: all 0.2s ease;
    border: 1px solid rgba(255, 154, 86, 0.2);
    min-width: 60px; // 确保即使内容很少也能显示
    
    &:hover {
      box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
      transform: translateY(-1px);
    }
  }
}

.empty-message {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.input-area {
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  
  .el-textarea {
    margin-bottom: 12px;
    
    :deep(.el-textarea__inner) {
      border: none;
      border-radius: 8px;
      padding: 12px;
      font-size: 14px;
      resize: none;
      transition: all 0.2s;
      
      &:focus {
        box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
      }
    }
  }
}

.input-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  
  .connection-status {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 12px;
    color: #f56c6c;
    padding: 4px 12px;
    background: #fef0f0;
    border-radius: 12px;
    transition: all 0.3s;
    
    &.connected {
      color: #67c23a;
      background: #f0f9ff;
    }
    
    .el-icon {
      font-size: 14px;
    }
  }
  
  .el-button {
    border-radius: 8px;
    padding: 10px 24px;
    font-weight: 500;
  }
}
</style>
