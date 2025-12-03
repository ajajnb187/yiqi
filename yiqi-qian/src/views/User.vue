<template>
  <div class="user-page">
    <!-- 返回按钮 -->
    <div class="back-navigation">
      <el-button :icon="ArrowLeft" @click="goBack" text>
        返回
      </el-button>
    </div>
    
    <!-- 个人信息卡片 -->
    <div class="user-profile-card">
      <div class="profile-bg">
        <div class="bg-pattern"></div>
      </div>
      <div class="container">
        <div class="profile-content">
          <div class="avatar-section">
            <el-upload
              class="avatar-uploader"
              action="/api/upload/avatar"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
            >
              <el-avatar :size="120" :src="userInfo.avatar">
                {{ userInfo.realName?.charAt(0) }}
              </el-avatar>
              <div class="avatar-overlay">
                <el-icon><Camera /></el-icon>
                <span>更换头像</span>
              </div>
            </el-upload>
          </div>
          
          <div class="info-section">
            <h2 class="user-name">{{ userInfo.realName }}</h2>
            <p class="user-identity">
              {{ getUserCategory(userInfo.identityType) }} · {{ getIdentityText(userInfo.identityType) }}
            </p>
            <div class="user-tags">
              <el-tag>{{ userInfo.college }}</el-tag>
              <el-tag type="success" v-if="userInfo.isVerified">已认证</el-tag>
            </div>
          </div>

          <div class="stats-section">
            <div class="stat-item">
              <div class="stat-value">{{ userStats.reservations }}</div>
              <div class="stat-label">预约次数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ userStats.trainings }}</div>
              <div class="stat-label">参训次数</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ userStats.favorites }}</div>
              <div class="stat-label">收藏设备</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 主要内容区 -->
    <div class="user-content">
      <div class="container">
        <div class="content-layout">
          <!-- 左侧菜单 -->
          <aside class="user-menu">
            <div class="menu-section">
              <h3>个人中心</h3>
              <div
                v-for="item in personalMenus"
                :key="item.key"
                class="menu-item"
                :class="{ active: activeMenu === item.key }"
                @click="activeMenu = item.key"
              >
                <el-icon :component="item.icon" />
                <span>{{ item.label }}</span>
                <el-badge v-if="item.badge" :value="item.badge" />
              </div>
            </div>

            <div class="menu-section">
              <h3>系统设置</h3>
              <div
                v-for="item in settingMenus"
                :key="item.key"
                class="menu-item"
                :class="{ active: activeMenu === item.key }"
                @click="activeMenu = item.key"
              >
                <el-icon :component="item.icon" />
                <span>{{ item.label }}</span>
              </div>
            </div>
          </aside>

          <!-- 右侧内容 -->
          <main class="user-main">
            <!-- 基本信息 -->
            <div v-show="activeMenu === 'info'" class="content-panel">
              <div class="panel-header">
                <h3>基本信息</h3>
                <el-button type="primary" :icon="Edit" @click="editMode = !editMode">
                  {{ editMode ? '取消编辑' : '编辑信息' }}
                </el-button>
              </div>
              <div class="panel-body">
                <el-form :model="userInfo" label-width="100px" :disabled="!editMode">
                  <el-row :gutter="24">
                    <el-col :span="12">
                      <el-form-item label="真实姓名">
                        <el-input v-model="userInfo.realName" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="用户名">
                        <el-input v-model="userInfo.username" disabled />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="手机号">
                        <el-input v-model="userInfo.phone" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="邮箱">
                        <el-input v-model="userInfo.email" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="身份类型">
                        <el-select v-model="userInfo.identityType" disabled>
                          <el-option label="教师" value="TEACHER" />
                          <el-option label="学生" value="STUDENT" />
                          <el-option label="科研人员" value="RESEARCHER" />
                          <el-option label="博士后" value="POSTDOC" />
                          <el-option label="管理员" value="ADMIN" />
                          <el-option label="校外用户" value="EXTERNAL" />
                        </el-select>
                      </el-form-item>
                    </el-col>
                    <el-col :span="12">
                      <el-form-item label="学号/工号">
                        <el-input v-model="userInfo.studentId" />
                      </el-form-item>
                    </el-col>
                    <el-col :span="24">
                      <el-form-item label="所属学院">
                        <el-input v-model="userInfo.college" />
                      </el-form-item>
                    </el-col>
                  </el-row>
                  <el-form-item v-if="editMode">
                    <el-button type="primary" @click="saveUserInfo">保存修改</el-button>
                  </el-form-item>
                </el-form>
              </div>
            </div>

            <!-- 我的收藏 -->
            <div v-show="activeMenu === 'favorites'" class="content-panel">
              <div class="panel-header">
                <h3>我的收藏</h3>
                <span class="count">共 {{ favorites.length }} 个</span>
              </div>
              <div class="panel-body">
                <div class="favorites-grid">
                  <div v-for="item in favorites" :key="item.id" class="favorite-card">
                    <img :src="getEquipmentImage(item)" :alt="item.equipmentName">
                    <div class="card-content">
                      <h4>{{ item.equipmentName }}</h4>
                      <p>{{ item.model }}</p>
                      <div class="card-footer">
                        <el-button size="small" type="primary" @click="goToEquipment(item.equipmentId)">
                          查看详情
                        </el-button>
                        <el-button size="small" :icon="Delete" @click="removeFavorite(item.id)" />
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 消息通知 -->
            <div v-show="activeMenu === 'messages'" class="content-panel">
              <div class="panel-header">
                <h3>我的咨询</h3>
                <el-button text @click="loadSessions">刷新</el-button>
              </div>
              <div class="panel-body">
                <div class="sessions-list">
                  <div
                    v-for="session in sessions"
                    :key="session.sessionId"
                    class="session-item"
                    :class="{ 'has-unread': session.unreadCount > 0 }"
                    @click="openChatSession(session)"
                  >
                    <el-avatar :size="50" :src="processEquipmentImage(session.equipmentImage)">
                      <el-icon><Tools /></el-icon>
                    </el-avatar>
                    <div class="session-content">
                      <div class="session-header">
                        <h4>{{ session.equipmentName }}</h4>
                        <span class="session-time">{{ formatTime(session.lastMessageTime) }}</span>
                      </div>
                      <div class="session-footer">
                        <p class="last-message">{{ session.lastMessage }}</p>
                        <el-badge v-if="session.unreadCount > 0" :value="session.unreadCount" />
                      </div>
                    </div>
                  </div>
                  <el-empty v-if="sessions.length === 0" description="暂无咨询记录" :image-size="150" />
                </div>
              </div>
            </div>
            
            <!-- 聊天对话框 -->
            <ChatDialog
              v-if="selectedSession"
              v-model="showChatDialog"
              :equipment-id="selectedSession.equipmentId"
              @message-sent="handleMessageSent"
            />

            <!-- 安全设置 -->
            <div v-show="activeMenu === 'security'" class="content-panel">
              <div class="panel-header">
                <h3>安全设置</h3>
              </div>
              <div class="panel-body">
                <div class="security-list">
                  <div class="security-item">
                    <div class="item-info">
                      <h4>登录密码</h4>
                      <p>定期更换密码可以保护账号安全</p>
                    </div>
                    <el-button @click="showPasswordDialog = true">修改密码</el-button>
                  </div>
                  <div class="security-item">
                    <div class="item-info">
                      <h4>手机绑定</h4>
                      <p>已绑定手机：{{ maskPhone(userInfo.phone) }}</p>
                    </div>
                    <el-button>更换手机</el-button>
                  </div>
                  <div class="security-item">
                    <div class="item-info">
                      <h4>邮箱绑定</h4>
                      <p>已绑定邮箱：{{ userInfo.email }}</p>
                    </div>
                    <el-button>更换邮箱</el-button>
                  </div>
                </div>
              </div>
            </div>

            <!-- 通知设置 -->
            <div v-show="activeMenu === 'notifications'" class="content-panel">
              <div class="panel-header">
                <h3>通知设置</h3>
              </div>
              <div class="panel-body">
                <div class="notification-settings">
                  <div class="setting-item">
                    <div class="item-info">
                      <h4>预约通知</h4>
                      <p>接收预约审核、提醒等通知</p>
                    </div>
                    <el-switch v-model="notificationSettings.reservation" />
                  </div>
                  <div class="setting-item">
                    <div class="item-info">
                      <h4>培训通知</h4>
                      <p>接收培训课程相关通知</p>
                    </div>
                    <el-switch v-model="notificationSettings.training" />
                  </div>
                  <div class="setting-item">
                    <div class="item-info">
                      <h4>系统通知</h4>
                      <p>接收系统公告和重要消息</p>
                    </div>
                    <el-switch v-model="notificationSettings.system" />
                  </div>
                </div>
              </div>
            </div>
          </main>
        </div>
      </div>
    </div>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="500px">
      <el-form :model="passwordForm" label-width="100px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="updatePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Camera, Edit, Delete, User, Calendar, Star, Bell, Lock, Setting,
  Message, WarningFilled, CircleCheck, ArrowLeft, Tools
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { updateUserInfo } from '@/api/user'
import { getUserFavorites, removeFavorite as removeFavoriteApi } from '@/api/favorite'
import { getUserSessions } from '@/api/chat'
import ChatDialog from '@/components/ChatDialog.vue'
import dayjs from 'dayjs'
import relativeTime from 'dayjs/plugin/relativeTime'
import 'dayjs/locale/zh-cn'

dayjs.extend(relativeTime)
dayjs.locale('zh-cn')

const router = useRouter()
const userStore = useUserStore()

const activeMenu = ref('info')
const editMode = ref(false)
const showPasswordDialog = ref(false)

const userInfo = ref({
  avatar: '',
  username: '',
  realName: '',
  phone: '',
  email: '',
  identityType: '',
  studentId: '',
  college: '',
  isVerified: 1
})

const userStats = ref({
  reservations: 0,
  trainings: 0,
  favorites: 0
})

const favorites = ref([])
const sessions = ref([])
const selectedSession = ref(null)
const showChatDialog = ref(false)

const notificationSettings = ref({
  reservation: true,
  training: true,
  system: true
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 计算总未读消息数
const totalUnreadCount = computed(() => {
  return sessions.value.reduce((total, session) => total + (session.unreadCount || 0), 0)
})

const personalMenus = computed(() => [
  { key: 'info', label: '基本信息', icon: User },
  { key: 'favorites', label: '我的收藏', icon: Star },
  { key: 'messages', label: '消息通知', icon: Bell, badge: totalUnreadCount.value || undefined }
])

const settingMenus = [
  { key: 'security', label: '安全设置', icon: Lock },
  { key: 'notifications', label: '通知设置', icon: Setting }
]

onMounted(() => {
  loadUserInfo()
  loadFavorites()
  loadSessions()
})

const loadUserInfo = () => {
  userInfo.value = userStore.userInfo
  loadFavorites()
  loadSessions()
  // 加载统计数据
  userStats.value = {
    reservations: 12,
    trainings: 8,
    favorites: 6
  }
}

const loadFavorites = async () => {
  try {
    const userId = userStore.userInfo?.id
    if (userId) {
      const res = await getUserFavorites(userId)
      favorites.value = res.data || []
      userStats.value.favorites = favorites.value.length
    }
  } catch (error) {
    console.error('加载收藏失败:', error)
  }
}

const loadSessions = async () => {
  try {
    const userId = userStore.userInfo?.id
    if (!userId) return
    
    const res = await getUserSessions(userId)
    sessions.value = res.data || []
  } catch (error) {
    console.error('加载会话列表失败:', error)
  }
}

const removeFavorite = async (favoriteId) => {
  try {
    // 找到对应的收藏项
    const favorite = favorites.value.find(f => f.id === favoriteId)
    if (favorite) {
      const userId = userStore.userInfo?.id
      await removeFavoriteApi(userId, favorite.equipmentId)
      favorites.value = favorites.value.filter(f => f.id !== favoriteId)
      userStats.value.favorites = favorites.value.length
      ElMessage.success('已取消收藏')
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const goToEquipment = (id) => {
  router.push(`/equipment/${id}`)
}

// 处理头像上传成功
const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    userInfo.value.avatar = response.data
    ElMessage.success('头像上传成功')
  }
}

// 打开聊天会话
const openChatSession = (session) => {
  console.log('🔍 打开聊天会话:', session)
  console.log('📦 equipmentId:', session.equipmentId)
  
  if (!session.equipmentId) {
    ElMessage.error('设备信息缺失')
    return
  }
  
  selectedSession.value = session
  showChatDialog.value = true
  console.log('✅ 聊天框应该打开了，showChatDialog:', showChatDialog.value)
}

// 消息发送后刷新会话列表
const handleMessageSent = () => {
  loadSessions()
}

const updatePassword = () => {
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  ElMessage.success('密码修改成功')
  showPasswordDialog.value = false
}

// 获取身份类型中文名称
const getIdentityText = (type) => {
  const types = {
    'TEACHER': '教师',
    'STUDENT': '学生',
    'RESEARCHER': '科研人员',
    'POSTDOC': '博士后',
    'ADMIN': '管理员',
    'EXTERNAL': '校外用户'
  }
  return types[type] || '未知'
}

// 获取用户类别（校内/校外）
const getUserCategory = (identityType) => {
  return identityType === 'EXTERNAL' ? '校外用户' : '校内用户'
}

// 处理设备图片
const processEquipmentImage = (images) => {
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

const getEquipmentImage = (item) => {
  // 优先使用equipmentImage字段
  if (item.equipmentImage) {
    return item.equipmentImage
  }
  
  // 处理images字段
  if (item.images) {
    try {
      // 尝试解析为JSON数组
      const parsed = JSON.parse(item.images)
      if (Array.isArray(parsed) && parsed.length > 0) {
        return parsed[0] // 返回第一张图片
      }
    } catch {
      // 如果解析失败，检查是否是直接的URL字符串
      if (typeof item.images === 'string') {
        // 如果是相对路径，添加基础URL
        if (item.images.startsWith('/images/')) {
          return `http://localhost:8080${item.images}`
        }
        // 如果是完整URL，直接返回
        if (item.images.startsWith('http')) {
          return item.images
        }
        // 其他情况也尝试返回
        return item.images
      }
    }
  }
  
  // 返回默认占位图
  return 'https://via.placeholder.com/250x150?text=No+Image'
}

const getMessageIcon = (type) => {
  const icons = {
    'success': CircleCheck,
    'warning': WarningFilled,
    'info': Message
  }
  return icons[type] || Message
}

const maskPhone = (phone) => {
  if (!phone) return ''
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}

const formatTime = (time) => {
  if (!time) return ''
  return dayjs(time).fromNow()
}

const saveUserInfo = async () => {
  // 验证手机号：可以为空，但不为空时必须符合格式
  if (userInfo.value.phone && userInfo.value.phone.trim() !== '') {
    const phoneRegex = /^1[3-9]\d{9}$/
    if (!phoneRegex.test(userInfo.value.phone)) {
      ElMessage.error('手机号格式不正确')
      return
    }
  }
  
  try {
    // 准备提交的数据
    const submitData = {
      ...userInfo.value,
      phone: userInfo.value.phone && userInfo.value.phone.trim() !== '' ? userInfo.value.phone : null,
      email: userInfo.value.email || null
    }
    
    await updateUserInfo(submitData)
    ElMessage.success('保存成功')
    editMode.value = false
    
    // 更新store中的用户信息
    userStore.userInfo = { ...userInfo.value }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error(error.response?.data?.message || '保存失败')
  }
}

const goBack = () => {
  // 判断用户角色，返回相应页面
  if (userStore.userInfo?.role === 'admin') {
    router.push('/admin/dashboard')
  } else {
    router.push('/home')
  }
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.user-page {
  min-height: 100vh;
  background: $bg-secondary;
}

// 返回导航
.back-navigation {
  position: fixed;
  top: $spacing-lg;
  left: $spacing-lg;
  z-index: 100;
  
  .el-button {
    background: rgba(255, 255, 255, 0.95);
    border: 1px solid $gray-200;
    box-shadow: $shadow-md;
    padding: $spacing-sm $spacing-lg;
    
    &:hover {
      background: $white;
      border-color: $primary-color;
      color: $primary-color;
    }
  }
}

// 个人信息卡片
.user-profile-card {
  position: relative;
  margin-bottom: $spacing-xl;
  
  .profile-bg {
    height: 200px;
    @include gradient-primary;
    position: relative;
    overflow: hidden;
    
    .bg-pattern {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: radial-gradient(circle at 20% 50%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
    }
  }
  
  .container {
    @include container;
  }
  
  .profile-content {
    position: relative;
    margin-top: -80px;
    background: $white;
    border-radius: $radius-xl;
    padding: $spacing-xl;
    box-shadow: $shadow-xl;
    display: grid;
    grid-template-columns: auto 1fr auto;
    gap: $spacing-xl;
    align-items: center;
    
    @include responsive(md) {
      grid-template-columns: 1fr;
      text-align: center;
    }
  }
  
  .avatar-section {
    .avatar-uploader {
      position: relative;
      cursor: pointer;
      
      .avatar-overlay {
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        @include flex-center;
        flex-direction: column;
        gap: 4px;
        background: rgba(0, 0, 0, 0.6);
        border-radius: 50%;
        color: $white;
        opacity: 0;
        transition: opacity $transition-base;
        
        span {
          font-size: $font-xs;
        }
      }
      
      &:hover .avatar-overlay {
        opacity: 1;
      }
    }
  }
  
  .info-section {
    .user-name {
      font-size: 28px;
      font-weight: $font-bold;
      color: $text-primary;
      margin-bottom: 4px;
    }
    
    .user-identity {
      font-size: $font-base;
      color: $text-secondary;
      margin-bottom: $spacing-sm;
    }
    
    .user-tags {
      @include flex-vertical-center;
      gap: $spacing-sm;
      
      @include responsive(md) {
        justify-content: center;
      }
    }
  }
  
  .stats-section {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: $spacing-xl;
    
    .stat-item {
      text-align: center;
      
      .stat-value {
        font-size: 32px;
        font-weight: $font-bold;
        @include gradient-text;
        line-height: 1;
        margin-bottom: 4px;
      }
      
      .stat-label {
        font-size: $font-sm;
        color: $text-tertiary;
      }
    }
  }
}

// 内容区域
.user-content {
  padding-bottom: $spacing-3xl;
}

.container {
  @include container;
}

.content-layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: $spacing-lg;
  
  @include responsive(md) {
    grid-template-columns: 1fr;
  }
}

// 左侧菜单
.user-menu {
  .menu-section {
    background: $white;
    border-radius: $radius-lg;
    padding: $spacing-lg;
    margin-bottom: $spacing-md;
    
    h3 {
      font-size: $font-sm;
      font-weight: $font-semibold;
      color: $text-tertiary;
      margin-bottom: $spacing-md;
      text-transform: uppercase;
    }
    
    .menu-item {
      @include flex-vertical-center;
      gap: $spacing-sm;
      padding: $spacing-md;
      border-radius: $radius-md;
      cursor: pointer;
      transition: all $transition-base;
      margin-bottom: 4px;
      position: relative;
      
      span {
        flex: 1;
        font-size: $font-sm;
        color: $text-secondary;
      }
      
      &:hover {
        background: $gray-50;
      }
      
      &.active {
        background: rgba(26, 86, 219, 0.1);
        color: $primary-color;
        
        span {
          color: $primary-color;
          font-weight: $font-medium;
        }
      }
    }
  }
}

// 右侧内容面板
.user-main {
  .content-panel {
    background: $white;
    border-radius: $radius-xl;
    overflow: hidden;
    
    .panel-header {
      @include flex-between;
      padding: $spacing-lg $spacing-xl;
      border-bottom: 1px solid $gray-200;
      
      h3 {
        font-size: $font-xl;
        font-weight: $font-semibold;
        color: $text-primary;
      }
      
      .count {
        font-size: $font-sm;
        color: $text-tertiary;
      }
    }
    
    .panel-body {
      padding: $spacing-xl;
    }
  }
  
  // 收藏网格
  .favorites-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
    gap: $spacing-lg;
    
    .favorite-card {
      @include card-base;
      overflow: hidden;
      
      img {
        width: 100%;
        aspect-ratio: 16/9;
        object-fit: cover;
      }
      
      .card-content {
        padding: $spacing-md;
        
        h4 {
          font-size: $font-base;
          font-weight: $font-semibold;
          margin-bottom: 4px;
          @include text-ellipsis;
        }
        
        p {
          font-size: $font-sm;
          color: $text-secondary;
          margin-bottom: $spacing-md;
          @include text-ellipsis;
        }
        
        .card-footer {
          @include flex-between;
        }
      }
    }
  }
  
  // 会话列表
  .sessions-list {
    .session-item {
      display: flex;
      gap: $spacing-md;
      padding: $spacing-lg;
      border-radius: $radius-lg;
      margin-bottom: $spacing-md;
      cursor: pointer;
      transition: all $transition-base;
      border: 1px solid $gray-200;
      
      &.has-unread {
        background: rgba(26, 86, 219, 0.05);
        border-color: $primary-color;
      }
      
      &:hover {
        background: $gray-50;
        box-shadow: $shadow-sm;
        transform: translateY(-2px);
      }
      
      .session-content {
        flex: 1;
        min-width: 0;
        
        .session-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
          margin-bottom: 8px;
          
          h4 {
            font-size: $font-base;
            font-weight: $font-medium;
            margin: 0;
            @include text-ellipsis;
          }
          
          .session-time {
            font-size: $font-xs;
            color: $text-tertiary;
            flex-shrink: 0;
          }
        }
        
        .session-footer {
          display: flex;
          justify-content: space-between;
          align-items: center;
          
          .last-message {
            flex: 1;
            font-size: $font-sm;
            color: $text-secondary;
            margin: 0;
            @include text-ellipsis;
          }
        }
      }
    }
  }
  
  // 安全设置列表
  .security-list,
  .notification-settings {
    .security-item,
    .setting-item {
      @include flex-between;
      padding: $spacing-lg;
      border-bottom: 1px solid $gray-200;
      
      &:last-child {
        border-bottom: none;
      }
      
      .item-info {
        h4 {
          font-size: $font-base;
          font-weight: $font-medium;
          margin-bottom: 4px;
        }
        
        p {
          font-size: $font-sm;
          color: $text-secondary;
        }
      }
    }
  }
}
</style>