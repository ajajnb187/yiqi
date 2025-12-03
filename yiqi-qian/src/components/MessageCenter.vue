<template>
  <div>
    <el-popover
      :width="400"
      trigger="click"
      @show="handleShow"
    >
      <template #reference>
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
          <el-button :icon="ChatDotRound" circle />
        </el-badge>
      </template>

      <div class="message-center">
        <div class="message-header">
          <h3>{{ isAdmin ? '用户咨询' : '我的咨询' }}</h3>
          <el-button text @click="markAllRead" v-if="unreadCount > 0">
            全部已读
          </el-button>
        </div>

        <div class="session-list">
          <div
            v-for="session in sessions"
            :key="session.sessionId"
            class="session-item"
            :class="{'has-unread': session.unreadCount > 0}"
            @click="openChat(session)"
          >
            <el-avatar :size="45" :src="processImage(session.equipmentImage)">
              <el-icon><Tools /></el-icon>
            </el-avatar>

            <div class="session-info">
              <div class="session-title">
                <span class="equipment-name">{{ session.equipmentName }}</span>
                <span v-if="isAdmin && session.userName" class="user-name">
                  ({{ session.userRealName || session.userName }})
                </span>
              </div>
              <div class="last-message">{{ session.lastMessage }}</div>
            </div>

            <div class="session-meta">
              <div class="time">{{ formatTime(session.lastMessageTime) }}</div>
              <el-badge
                v-if="session.unreadCount > 0"
                :value="session.unreadCount"
                :max="99"
                class="unread-badge"
              />
            </div>
          </div>

          <el-empty v-if="sessions.length === 0" description="暂无消息" :image-size="100" />
        </div>
      </div>
    </el-popover>

    <!-- 聊天对话框 -->
    <ChatDialog
      v-if="selectedSession"
      v-model="showChatDialog"
      :equipment-id="selectedSession.equipmentId"
      :session-id="selectedSession.sessionId"
      :is-admin="isAdmin"
      :user-id="selectedSession.userId"
      @message-sent="handleMessageSent"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ChatDotRound, Tools } from '@element-plus/icons-vue'
import { getUserSessions, getAdminSessions, getUnreadCount, markAsRead } from '@/api/chat'
import { useUserStore } from '@/stores/user'
import ChatDialog from './ChatDialog.vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const props = defineProps({
  isAdmin: {
    type: Boolean,
    default: false
  }
})

const userStore = useUserStore()
const sessions = ref([])
const unreadCount = ref(0)
const showChatDialog = ref(false)
const selectedSession = ref(null)

// 加载会话列表
const loadSessions = async () => {
  try {
    let res
    if (props.isAdmin) {
      res = await getAdminSessions()
    } else {
      const userId = userStore.userInfo?.id
      if (!userId) return
      res = await getUserSessions(userId)
    }
    sessions.value = res.data || []
  } catch (error) {
    console.error('加载会话列表失败:', error)
  }
}

// 加载未读消息数量
const loadUnreadCount = async () => {
  try {
    const userId = userStore.userInfo?.id
    if (!userId) return

    const userType = props.isAdmin ? 'ADMIN' : 'USER'
    const res = await getUnreadCount(userId, userType)
    unreadCount.value = res.data || 0
  } catch (error) {
    // 静默处理错误，chat功能可能未实现
    console.warn('聊天功能暂时不可用')
    unreadCount.value = 0
  }
}

// 打开聊天
const openChat = async (session) => {
  selectedSession.value = session
  showChatDialog.value = true

  // 标记为已读
  if (session.unreadCount > 0) {
    try {
      const userId = userStore.userInfo?.id
      await markAsRead(session.sessionId, userId)
      session.unreadCount = 0
      await loadUnreadCount()
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
}

// 全部已读
const markAllRead = async () => {
  try {
    const userId = userStore.userInfo?.id
    for (const session of sessions.value) {
      if (session.unreadCount > 0) {
        await markAsRead(session.sessionId, userId)
      }
    }
    await loadSessions()
    await loadUnreadCount()
  } catch (error) {
    console.error('标记全部已读失败:', error)
  }
}

// 处理图片URL
const processImage = (images) => {
  if (!images) return ''

  try {
    const parsed = JSON.parse(images)
    if (Array.isArray(parsed) && parsed.length > 0) {
      const url = parsed[0]
      if (url.startsWith('http')) return url
      return `http://localhost:8080${url}`
    }
  } catch {
    if (typeof images === 'string') {
      if (images.startsWith('http')) return images
      if (images.startsWith('/')) return `http://localhost:8080${images}`
    }
  }
  return images
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).fromNow()
}

// 消息发送后刷新
const handleMessageSent = () => {
  loadSessions()
  loadUnreadCount()
}

// 显示时刷新
const handleShow = () => {
  loadSessions()
  loadUnreadCount()
}

// 定时刷新未读数量
let refreshTimer = null
onMounted(() => {
  loadUnreadCount()

  // 每30秒刷新一次未读数量
  refreshTimer = setInterval(() => {
    loadUnreadCount()
  }, 30000)
})

// 清理定时器
import { onUnmounted } from 'vue'
onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style scoped lang="scss">
.message-center {
  max-height: 500px;
  display: flex;
  flex-direction: column;
}

.message-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 12px;
  border-bottom: 1px solid #eee;
  margin-bottom: 12px;

  h3 {
    margin: 0;
    font-size: 16px;
    font-weight: 600;
  }
}

.session-list {
  max-height: 400px;
  overflow-y: auto;
}

.session-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s;

  &:hover {
    background: #f5f7fa;
  }

  &.has-unread {
    background: #f0f9ff;
  }
}

.session-info {
  flex: 1;
  min-width: 0;
}

.session-title {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;

  .equipment-name {
    font-weight: 500;
    color: #303133;
  }

  .user-name {
    font-size: 12px;
    color: #909399;
  }
}

.last-message {
  font-size: 13px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-meta {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 4px;
  flex-shrink: 0;

  .time {
    font-size: 12px;
    color: #c0c4cc;
  }

  .unread-badge {
    margin-top: 4px;
  }
}
</style>
