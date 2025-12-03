<template>
  <div class="platform-home">
    <!-- 顶部导航栏 -->
    <header class="platform-header">
      <div class="header-content">
        <div class="header-left">
          <div class="platform-logo">
            <div class="logo-icon">
              <el-icon><Platform /></el-icon>
            </div>
            <div class="logo-text">
              <h1>梧州学院</h1>
              <span>大型仪器设备共享平台</span>
            </div>
          </div>
        </div>
        
        <nav class="header-nav">
          <router-link to="/home" class="nav-item active">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </router-link>
          <router-link to="/equipment" class="nav-item">
            <el-icon><Box /></el-icon>
            <span>设备中心</span>
          </router-link>
          <router-link to="/ai-assistant" class="nav-item">
            <el-icon><Cpu /></el-icon>
            <span>AI助手</span>
          </router-link>
          <router-link to="/training" class="nav-item">
            <el-icon><Reading /></el-icon>
            <span>培训服务</span>
          </router-link>
          <router-link to="/notice" class="nav-item">
            <el-icon><Bell /></el-icon>
            <span>通知公告</span>
          </router-link>
          <router-link to="/help" class="nav-item">
            <el-icon><QuestionFilled /></el-icon>
            <span>帮助中心</span>
          </router-link>
        </nav>
        
        <div class="header-right">
          <template v-if="userStore.token">
            <router-link to="/reservation" class="user-action">
              <el-icon><Calendar /></el-icon>
              <span>我的预约</span>
            </router-link>
            <el-dropdown @command="handleUserCommand">
              <div class="user-profile">
                <el-avatar :size="36">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span class="username">{{ userStore.userInfo?.realName || '用户' }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon> 个人中心
                  </el-dropdown-item>
                  <el-dropdown-item v-if="isAdmin" command="admin">
                    <el-icon><Setting /></el-icon> 管理后台
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="auth-btn login-btn">登录</router-link>
            <router-link to="/register" class="auth-btn register-btn">注册</router-link>
          </template>
        </div>
      </div>
    </header>

    <!-- 英雄区域 -->
    <section class="hero-section">
      <div class="hero-background">
        <div class="hero-overlay"></div>
        <div class="hero-shapes">
          <div class="shape shape-1"></div>
          <div class="shape shape-2"></div>
          <div class="shape shape-3"></div>
        </div>
      </div>
      
      <div class="hero-content">
        <div class="hero-text">
          <h2 class="hero-title">
            <span class="title-highlight">科研创新</span>
            从设备共享开始
          </h2>
          <p class="hero-subtitle">
            连接高端科研设备，助力学术创新发展<br/>
            为科研教学提供专业、便捷的仪器设备共享服务
          </p>
        </div>
        
        <div class="hero-search">
          <div class="search-box">
            <el-icon class="search-icon"><Search /></el-icon>
            <input
              v-model="searchKeyword"
              type="text"
              placeholder="搜索设备名称、型号、功能..."
              @keyup.enter="handleSearch"
            />
            <button class="search-btn" @click="handleSearch">
              搜索设备
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>
          
          <div class="search-tags">
            <span class="tag-label">热门搜索：</span>
            <span class="tag-item" @click="quickSearch('显微镜')">显微镜</span>
            <span class="tag-item" @click="quickSearch('光谱仪')">光谱仪</span>
            <span class="tag-item" @click="quickSearch('质谱仪')">质谱仪</span>
            <span class="tag-item" @click="quickSearch('色谱仪')">色谱仪</span>
          </div>
        </div>
      </div>
    </section>

    <!-- 统计数据 -->
    <section class="stats-section">
      <div class="container">
        <div class="stats-grid">
          <div class="stat-card">
            <div class="stat-icon primary">
              <el-icon><Platform /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.equipmentCount }}</div>
              <div class="stat-label">设备总数</div>
              <div class="stat-desc">覆盖12大类</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon success">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.availableCount }}</div>
              <div class="stat-label">可用设备</div>
              <div class="stat-desc">实时更新状态</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon warning">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.reservationCount }}</div>
              <div class="stat-label">今日预约</div>
              <div class="stat-desc">在线预约管理</div>
            </div>
          </div>
          
          <div class="stat-card">
            <div class="stat-icon info">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">注册用户</div>
              <div class="stat-desc">师生共享</div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 设备分类 -->
    <section class="category-section">
      <div class="container">
        <div class="section-header">
          <h3 class="section-title">设备分类浏览</h3>
          <p class="section-subtitle">按类别查找您需要的科研设备</p>
        </div>
        
        <div class="category-grid" v-loading="categoriesLoading">
          <div
            v-for="category in categories"
            :key="category.id"
            class="category-card"
            @click="goToCategory(category.id)"
          >
            <div class="category-icon">
              <el-icon><Box /></el-icon>
            </div>
            <h4 class="category-name">{{ category.categoryName }}</h4>
            <p class="category-desc">查看详情 →</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 热门设备 -->
    <section class="equipment-section">
      <div class="container">
        <div class="section-header">
          <h3 class="section-title">热门设备推荐</h3>
          <p class="section-subtitle">最受欢迎的科研仪器设备</p>
        </div>
        
        <div class="equipment-grid" v-loading="equipmentLoading">
          <div
            v-for="equipment in hotEquipments"
            :key="equipment.id"
            class="equipment-card"
            @click="goToDetail(equipment.id)"
          >
            <div class="equipment-image">
              <img :src="getEquipmentImage(equipment)" :alt="equipment.equipmentName">
              <div class="equipment-badge">
                <el-tag :type="getStatusType(equipment.status)" size="small">
                  {{ getStatusText(equipment.status) }}
                </el-tag>
              </div>
            </div>
            
            <div class="equipment-content">
              <h4 class="equipment-name">{{ equipment.equipmentName }}</h4>
              <p class="equipment-model">型号：{{ equipment.model }}</p>
              <p class="equipment-location">
                <el-icon><Location /></el-icon>
                {{ equipment.location }}
              </p>
              
              <div class="equipment-footer">
                <div class="equipment-stats">
                  <span class="stat-item">
                    <el-icon><View /></el-icon>
                    {{ equipment.viewCount }}
                  </span>
                  <span class="stat-item">
                    <el-icon><Calendar /></el-icon>
                    {{ equipment.reservationCount }}
                  </span>
                </div>
                <div class="equipment-action">
                  <span class="action-text">查看详情</span>
                  <el-icon><ArrowRight /></el-icon>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="section-footer">
          <router-link to="/equipment" class="view-more-btn">
            查看全部设备
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
      </div>
    </section>

    <!-- 平台特色 -->
    <section class="features-section">
      <div class="container">
        <div class="section-header">
          <h3 class="section-title">平台特色服务</h3>
          <p class="section-subtitle">专业、高效、便捷的设备共享体验</p>
        </div>
        
        <div class="features-grid">
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon><Clock /></el-icon>
            </div>
            <h4 class="feature-title">在线预约</h4>
            <p class="feature-desc">7×24小时在线预约，自主选择时间段，审核快速高效</p>
          </div>
          
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon><Reading /></el-icon>
            </div>
            <h4 class="feature-title">专业培训</h4>
            <p class="feature-desc">提供设备使用培训，专业讲师指导，确保安全操作</p>
          </div>
          
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon><Coin /></el-icon>
            </div>
            <h4 class="feature-title">透明收费</h4>
            <p class="feature-desc">收费标准公开透明，校内外分类计费，支持在线结算</p>
          </div>
          
          <div class="feature-card">
            <div class="feature-icon">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <h4 class="feature-title">技术支持</h4>
            <p class="feature-desc">设备管理专家在线答疑，提供技术咨询和故障处理</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 最新公告 -->
    <section class="notice-section">
      <div class="container">
        <div class="section-header">
          <h3 class="section-title">最新公告</h3>
          <router-link to="/notice" class="more-link">
            查看更多
            <el-icon><ArrowRight /></el-icon>
          </router-link>
        </div>
        
        <div class="notice-list" v-loading="noticesLoading">
          <div
            v-for="notice in notices"
            :key="notice.id"
            class="notice-item"
            @click="viewNotice(notice.id)"
          >
            <div class="notice-date">
              <div class="date-day">{{ formatDay(notice.publishTime) }}</div>
              <div class="date-month">{{ formatMonth(notice.publishTime) }}</div>
            </div>
            <div class="notice-content">
              <h4 class="notice-title">
                <el-tag v-if="notice.isTop" type="danger" size="small">置顶</el-tag>
                {{ notice.title }}
              </h4>
              <p class="notice-desc">{{ getNoticePreview(notice.content) }}</p>
            </div>
            <div class="notice-arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 页脚 -->
    <footer class="platform-footer">
      <div class="container">
        <div class="footer-content">
          <div class="footer-section">
            <h4>关于平台</h4>
            <p>梧州学院大型仪器设备共享平台致力于提供专业的科研设备共享服务，促进科研资源的优化配置和高效利用。</p>
          </div>
          
          <div class="footer-section">
            <h4>快速链接</h4>
            <router-link to="/equipment">设备中心</router-link>
            <router-link to="/training">培训服务</router-link>
            <router-link to="/notice">通知公告</router-link>
            <router-link to="/help">帮助中心</router-link>
          </div>
          
          <div class="footer-section">
            <h4>联系我们</h4>
            <p><el-icon><Phone /></el-icon> 0771-3271115</p>
            <p><el-icon><Message /></el-icon> gxpt319@wzxy.edu.cn</p>
            <p><el-icon><Clock /></el-icon> 周一至周五 8:30-17:30</p>
          </div>
        </div>
        
        <div class="footer-bottom">
          <p>&copy; 2024 梧州学院大型仪器设备共享平台 v1.0.0</p>
          <p>国有资产与实验室管理处</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Search, ArrowRight, Platform, HomeFilled, Box, Reading, Bell, 
  QuestionFilled, Calendar, User, SwitchButton, CircleCheck, Clock,
  View, Location, Coin, ChatDotRound, Phone, Message, Setting, Cpu
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getTopCategories } from '@/api/category'
import { getEquipmentPage } from '@/api/equipment'
import { getTopNotices } from '@/api/notice'
import { getOverview, getEquipmentRanking } from '@/api/statistics'
import dayjs from 'dayjs'

const router = useRouter()
const userStore = useUserStore()

// 判断是否是管理员
const isAdmin = computed(() => {
  return userStore.userInfo?.role === 'admin'
})

const searchKeyword = ref('')
const categoriesLoading = ref(false)
const equipmentLoading = ref(false)
const noticesLoading = ref(false)

const categories = ref([])
const hotEquipments = ref([])
const notices = ref([])
const stats = ref({
  equipmentCount: 156,
  availableCount: 128,
  reservationCount: 23,
  userCount: 1520
})

onMounted(() => {
  loadCategories()
  loadHotEquipments()
  loadNotices()
  loadStats()
})

const loadCategories = async () => {
  categoriesLoading.value = true
  try {
    const res = await getTopCategories()
    categories.value = res.data
  } catch (error) {
    console.error('加载分类失败:', error)
  } finally {
    categoriesLoading.value = false
  }
}

const loadHotEquipments = async () => {
  equipmentLoading.value = true
  try {
    // 优先从排行榜获取热门设备
    const rankingRes = await getEquipmentRanking(8)
    if (rankingRes.data && rankingRes.data.length > 0) {
      // 排行榜返回的是带统计信息的设备数据，需要转换格式
      hotEquipments.value = rankingRes.data.map(item => ({
        id: item.id,
        equipmentName: item.name,
        model: item.model,
        location: item.location,
        status: 'AVAILABLE',
        viewCount: item.views || 0,
        reservationCount: item.reservations || 0
      }))
    } else {
      // 如果排行榜没有数据，则从设备列表获取
      const res = await getEquipmentPage({ current: 1, size: 8 })
      hotEquipments.value = res.data.records
    }
  } catch (error) {
    console.error('加载设备失败:', error)
    // 失败时尝试从设备列表获取
    try {
      const res = await getEquipmentPage({ current: 1, size: 8 })
      hotEquipments.value = res.data.records
    } catch (e) {
      console.error('备用加载失败:', e)
    }
  } finally {
    equipmentLoading.value = false
  }
}

const loadNotices = async () => {
  noticesLoading.value = true
  try {
    const res = await getTopNotices()
    notices.value = res.data.slice(0, 5)
  } catch (error) {
    console.error('加载公告失败:', error)
  } finally {
    noticesLoading.value = false
  }
}

const loadStats = async () => {
  try {
    const res = await getOverview()
    if (res.data) {
      stats.value = {
        equipmentCount: res.data.equipmentCount || 0,
        availableCount: res.data.availableCount || 0,
        reservationCount: res.data.reservationCount || 0,
        userCount: res.data.userCount || 0
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const handleSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  router.push({ path: '/equipment', query: { keyword: searchKeyword.value } })
}

const quickSearch = (keyword) => {
  searchKeyword.value = keyword
  handleSearch()
}

const goToCategory = (categoryId) => {
  router.push({ path: '/equipment', query: { categoryId } })
}

const goToDetail = (id) => {
  router.push(`/equipment/${id}`)
}

const viewNotice = (id) => {
  router.push(`/notice?id=${id}`)
}

const handleUserCommand = async (command) => {
  if (command === 'profile') {
    router.push('/user')
  } else if (command === 'admin') {
    router.push('/admin/dashboard')
  } else if (command === 'logout') {
    await userStore.userLogout()
    router.push('/login')
    ElMessage.success('退出成功')
  }
}

const getEquipmentImage = (equipment) => {
  // 使用images字段（可以是JSON数组或单个URL字符串）
  if (equipment && equipment.images) {
    try {
      // 尝试作为 JSON 数组解析
      const images = JSON.parse(equipment.images)
      if (Array.isArray(images) && images.length > 0) {
        return getImageUrl(images[0])
      }
    } catch {
      // 如果解析失败，直接返回字符串（可能是本地路径或网络URL）
      return getImageUrl(equipment.images)
    }
  }
  
  // 返回默认图片
  return '/placeholder-equipment.png'
}

// 处理图片URL（与Equipment.vue保持一致的简洁逻辑）
const getImageUrl = (path) => {
  if (!path) return '/placeholder-equipment.png'
  // 直接返回路径（网络URL或本地路径）
  return path
}

const getStatusType = (status) => {
  const typeMap = {
    'AVAILABLE': 'success',
    'IN_USE': 'warning',
    'MAINTENANCE': 'info',
    'FAULT': 'danger',
    'OFFLINE': 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    'AVAILABLE': '可用',
    'IN_USE': '使用中',
    'MAINTENANCE': '维护中',
    'FAULT': '故障',
    'OFFLINE': '下线'
  }
  return statusMap[status] || '未知'
}

const getNoticePreview = (content) => {
  if (!content) return ''
  const text = content.replace(/<[^>]+>/g, '')
  return text.length > 80 ? text.substring(0, 80) + '...' : text
}

const formatDay = (time) => {
  return time ? dayjs(time).format('DD') : '--'
}

const formatMonth = (time) => {
  return time ? dayjs(time).format('MM/YY') : '--'
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.platform-home {
  min-height: 100vh;
  background: $bg-secondary;
}

// 顶部导航栏
.platform-header {
  position: sticky;
  top: 0;
  z-index: $z-sticky;
  background: $white;
  border-bottom: 1px solid $gray-200;
  box-shadow: $shadow-sm;
  
  .header-content {
    @include container;
    height: $header-height;
    @include flex-between;
  }
  
  .header-left {
    @include flex-vertical-center;
  }
  
  .platform-logo {
    @include flex-vertical-center;
    gap: $spacing-md;
    cursor: pointer;
    
    .logo-icon {
      width: 48px;
      height: 48px;
      @include flex-center;
      @include gradient-primary;
      border-radius: $radius-lg;
      color: $white;
      font-size: 24px;
    }
    
    .logo-text {
      h1 {
        font-size: $font-xl;
        font-weight: $font-bold;
        color: $text-primary;
        line-height: 1.2;
        margin: 0;
      }
      
      span {
        font-size: $font-xs;
        color: $text-tertiary;
      }
    }
  }
  
  .header-nav {
    @include flex-vertical-center;
    gap: $spacing-sm;
    
    .nav-item {
      @include flex-vertical-center;
      gap: 6px;
      padding: 10px 16px;
      border-radius: $radius-md;
      color: $text-secondary;
      font-size: $font-sm;
      font-weight: $font-medium;
      transition: all $transition-base;
      
      &:hover {
        background: $gray-100;
        color: $primary-color;
      }
      
      &.active {
        background: rgba(26, 86, 219, 0.1);
        color: $primary-color;
      }
    }
  }
  
  .header-right {
    @include flex-vertical-center;
    gap: $spacing-md;
    
    .user-action {
      @include flex-vertical-center;
      gap: 6px;
      padding: 8px 16px;
      border-radius: $radius-md;
      color: $text-secondary;
      font-size: $font-sm;
      transition: all $transition-base;
      
      &:hover {
        background: $gray-100;
        color: $primary-color;
      }
    }
    
    .user-profile {
      @include flex-vertical-center;
      gap: $spacing-sm;
      padding: 6px 12px;
      border-radius: $radius-full;
      cursor: pointer;
      transition: all $transition-base;
      
      &:hover {
        background: $gray-100;
      }
      
      .username {
        font-size: $font-sm;
        font-weight: $font-medium;
        color: $text-primary;
      }
    }
    
    .auth-btn {
      padding: 10px 24px;
      border-radius: $radius-md;
      font-size: $font-sm;
      font-weight: $font-medium;
      transition: all $transition-base;
      
      &.login-btn {
        color: $primary-color;
        
        &:hover {
          background: rgba(26, 86, 219, 0.1);
        }
      }
      
      &.register-btn {
        @include gradient-primary;
        color: $white;
        
        &:hover {
          box-shadow: 0 4px 12px rgba(26, 86, 219, 0.4);
          transform: translateY(-2px);
        }
      }
    }
  }
}

// 英雄区域
.hero-section {
  position: relative;
  height: 560px;
  overflow: hidden;
  
  .hero-background {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    @include gradient-primary;
    
    .hero-overlay {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      background: radial-gradient(circle at 30% 50%, rgba(59, 130, 246, 0.3) 0%, transparent 50%);
    }
    
    .hero-shapes {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      overflow: hidden;
      
      .shape {
        position: absolute;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.1);
        
        &.shape-1 {
          width: 400px;
          height: 400px;
          top: -200px;
          right: 10%;
          animation: float 20s infinite ease-in-out;
        }
        
        &.shape-2 {
          width: 300px;
          height: 300px;
          bottom: -150px;
          left: 5%;
          animation: float 15s infinite ease-in-out reverse;
        }
        
        &.shape-3 {
          width: 200px;
          height: 200px;
          top: 50%;
          right: 30%;
          animation: float 12s infinite ease-in-out;
        }
      }
    }
  }
  
  .hero-content {
    position: relative;
    z-index: 2;
    @include container;
    height: 100%;
    @include flex-center;
    flex-direction: column;
    text-align: center;
    padding-top: $spacing-3xl;
  }
  
  .hero-text {
    margin-bottom: $spacing-3xl;
    
    .hero-title {
      font-size: 52px;
      font-weight: $font-bold;
      color: $white;
      line-height: 1.2;
      margin-bottom: $spacing-lg;
      @include fade-in;
      
      .title-highlight {
        background: linear-gradient(90deg, #60a5fa, #a78bfa);
        -webkit-background-clip: text;
        -webkit-text-fill-color: transparent;
        background-clip: text;
      }
    }
    
    .hero-subtitle {
      font-size: $font-lg;
      color: rgba(255, 255, 255, 0.9);
      line-height: 1.8;
      @include fade-in;
      animation-delay: 0.2s;
    }
  }
  
  .hero-search {
    width: 100%;
    max-width: 720px;
    @include fade-in;
    animation-delay: 0.4s;
    
    .search-box {
      position: relative;
      @include flex-vertical-center;
      background: $white;
      border-radius: $radius-2xl;
      padding: 8px 8px 8px 20px;
      box-shadow: $shadow-2xl;
      
      .search-icon {
        font-size: 20px;
        color: $text-tertiary;
        margin-right: $spacing-sm;
      }
      
      input {
        flex: 1;
        border: none;
        outline: none;
        font-size: $font-base;
        padding: 12px 0;
        
        &::placeholder {
          color: $text-tertiary;
        }
      }
      
      .search-btn {
        @include flex-vertical-center;
        gap: 6px;
        @include gradient-primary;
        color: $white;
        border: none;
        border-radius: $radius-xl;
        padding: 12px 28px;
        font-size: $font-base;
        font-weight: $font-medium;
        cursor: pointer;
        transition: all $transition-base;
        
        &:hover {
          box-shadow: 0 4px 12px rgba(26, 86, 219, 0.4);
          transform: translateY(-2px);
        }
      }
    }
    
    .search-tags {
      @include flex-vertical-center;
      justify-content: center;
      gap: $spacing-md;
      margin-top: $spacing-lg;
      
      .tag-label {
        color: rgba(255, 255, 255, 0.8);
        font-size: $font-sm;
      }
      
      .tag-item {
        padding: 6px 16px;
        background: rgba(255, 255, 255, 0.2);
        border-radius: $radius-full;
        color: $white;
        font-size: $font-sm;
        cursor: pointer;
        transition: all $transition-base;
        backdrop-filter: blur(10px);
        
        &:hover {
          background: rgba(255, 255, 255, 0.3);
          transform: translateY(-2px);
        }
      }
    }
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-30px) rotate(180deg);
  }
}

// 统计数据
.stats-section {
  margin-top: -60px;
  position: relative;
  z-index: 3;
  padding-bottom: $spacing-3xl;
  
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: $spacing-lg;
  }
  
  .stat-card {
    @include card-base;
    @include flex-vertical-center;
    gap: $spacing-lg;
    padding: $spacing-xl;
    @include slide-in-up;
    
    &:nth-child(1) { animation-delay: 0.1s; }
    &:nth-child(2) { animation-delay: 0.2s; }
    &:nth-child(3) { animation-delay: 0.3s; }
    &:nth-child(4) { animation-delay: 0.4s; }
    
    .stat-icon {
      width: 64px;
      height: 64px;
      @include flex-center;
      border-radius: $radius-xl;
      font-size: 28px;
      flex-shrink: 0;
      
      &.primary {
        background: linear-gradient(135deg, rgba(26, 86, 219, 0.1), rgba(59, 130, 246, 0.1));
        color: $primary-color;
      }
      
      &.success {
        background: linear-gradient(135deg, rgba(16, 185, 129, 0.1), rgba(52, 211, 153, 0.1));
        color: $success-color;
      }
      
      &.warning {
        background: linear-gradient(135deg, rgba(245, 158, 11, 0.1), rgba(251, 191, 36, 0.1));
        color: $warning-color;
      }
      
      &.info {
        background: linear-gradient(135deg, rgba(59, 130, 246, 0.1), rgba(147, 197, 253, 0.1));
        color: $info-color;
      }
    }
    
    .stat-content {
      flex: 1;
      
      .stat-value {
        font-size: 36px;
        font-weight: $font-bold;
        color: $text-primary;
        line-height: 1;
        margin-bottom: 8px;
      }
      
      .stat-label {
        font-size: $font-base;
        font-weight: $font-medium;
        color: $text-secondary;
        margin-bottom: 4px;
      }
      
      .stat-desc {
        font-size: $font-xs;
        color: $text-tertiary;
      }
    }
  }
}

// 通用区块样式
.category-section,
.equipment-section,
.features-section,
.notice-section {
  padding: $spacing-3xl 0;
}

.section-header {
  text-align: center;
  margin-bottom: $spacing-3xl;
  @include flex-between;
  
  .section-title {
    font-size: 32px;
    font-weight: $font-bold;
    color: $text-primary;
    margin-bottom: $spacing-sm;
  }
  
  .section-subtitle {
    font-size: $font-base;
    color: $text-secondary;
  }
  
  .more-link {
    @include flex-vertical-center;
    gap: 4px;
    color: $primary-color;
    font-size: $font-sm;
    font-weight: $font-medium;
    
    &:hover {
      gap: 8px;
    }
  }
}

// 分类网格
.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: $spacing-lg;
  
  .category-card {
    @include card-base;
    @include card-hover;
    padding: $spacing-xl;
    text-align: center;
    cursor: pointer;
    
    .category-icon {
      width: 60px;
      height: 60px;
      @include flex-center;
      @include gradient-primary;
      border-radius: $radius-xl;
      margin: 0 auto $spacing-md;
      color: $white;
      font-size: 24px;
    }
    
    .category-name {
      font-size: $font-base;
      font-weight: $font-semibold;
      color: $text-primary;
      margin-bottom: $spacing-sm;
    }
    
    .category-desc {
      font-size: $font-xs;
      color: $primary-color;
    }
  }
}

// 设备网格
.equipment-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: $spacing-xl;
  
  .equipment-card {
    @include card-base;
    @include card-hover;
    overflow: hidden;
    cursor: pointer;
    
    .equipment-image {
      position: relative;
      width: 100%;
      height: 220px;
      overflow: hidden;
      background: $gray-100;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        transition: transform $transition-slow;
      }
      
      .equipment-badge {
        position: absolute;
        top: $spacing-md;
        right: $spacing-md;
      }
    }
    
    &:hover img {
      transform: scale(1.1);
    }
    
    .equipment-content {
      padding: $spacing-lg;
      
      .equipment-name {
        font-size: $font-lg;
        font-weight: $font-semibold;
        color: $text-primary;
        margin-bottom: $spacing-sm;
        @include text-ellipsis;
      }
      
      .equipment-model,
      .equipment-location {
        font-size: $font-sm;
        color: $text-secondary;
        margin-bottom: 6px;
        @include text-ellipsis;
      }
      
      .equipment-location {
        @include flex-vertical-center;
        gap: 4px;
      }
      
      .equipment-footer {
        @include flex-between;
        margin-top: $spacing-md;
        padding-top: $spacing-md;
        border-top: 1px solid $gray-200;
        
        .equipment-stats {
          @include flex-vertical-center;
          gap: $spacing-md;
          
          .stat-item {
            @include flex-vertical-center;
            gap: 4px;
            font-size: $font-xs;
            color: $text-tertiary;
          }
        }
        
        .equipment-action {
          @include flex-vertical-center;
          gap: 4px;
          color: $primary-color;
          font-size: $font-sm;
          font-weight: $font-medium;
        }
      }
    }
  }
}

// 特色服务
.features-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(260px, 1fr));
  gap: $spacing-xl;
  
  .feature-card {
    @include card-base;
    padding: $spacing-xl;
    text-align: center;
    
    .feature-icon {
      width: 80px;
      height: 80px;
      @include flex-center;
      @include gradient-primary;
      border-radius: 50%;
      margin: 0 auto $spacing-lg;
      color: $white;
      font-size: 36px;
    }
    
    .feature-title {
      font-size: $font-xl;
      font-weight: $font-semibold;
      color: $text-primary;
      margin-bottom: $spacing-md;
    }
    
    .feature-desc {
      font-size: $font-sm;
      color: $text-secondary;
      line-height: 1.8;
    }
  }
}

// 公告列表
.notice-list {
  .notice-item {
    @include card-base;
    @include flex-vertical-center;
    gap: $spacing-lg;
    padding: $spacing-lg;
    margin-bottom: $spacing-md;
    cursor: pointer;
    
    &:hover {
      box-shadow: $shadow-hover;
    }
    
    .notice-date {
      width: 70px;
      text-align: center;
      flex-shrink: 0;
      
      .date-day {
        font-size: 32px;
        font-weight: $font-bold;
        color: $primary-color;
        line-height: 1;
      }
      
      .date-month {
        font-size: $font-xs;
        color: $text-tertiary;
        margin-top: 4px;
      }
    }
    
    .notice-content {
      flex: 1;
      
      .notice-title {
        @include flex-vertical-center;
        gap: $spacing-sm;
        font-size: $font-lg;
        font-weight: $font-semibold;
        color: $text-primary;
        margin-bottom: 8px;
      }
      
      .notice-desc {
        font-size: $font-sm;
        color: $text-secondary;
        @include text-ellipsis;
      }
    }
    
    .notice-arrow {
      font-size: 20px;
      color: $text-tertiary;
    }
  }
}

// 页脚
.platform-footer {
  background: $bg-dark;
  color: rgba(255, 255, 255, 0.8);
  padding: $spacing-3xl 0 $spacing-lg;
  margin-top: $spacing-3xl;
  
  .footer-content {
    display: grid;
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: $spacing-2xl;
    margin-bottom: $spacing-2xl;
    
    .footer-section {
      h4 {
        color: $white;
        font-size: $font-lg;
        font-weight: $font-semibold;
        margin-bottom: $spacing-md;
      }
      
      p {
        font-size: $font-sm;
        line-height: 1.8;
        margin: $spacing-sm 0;
        @include flex-vertical-center;
        gap: $spacing-sm;
      }
      
      a {
        display: block;
        color: rgba(255, 255, 255, 0.8);
        font-size: $font-sm;
        margin: $spacing-sm 0;
        
        &:hover {
          color: $white;
        }
      }
    }
  }
  
  .footer-bottom {
    text-align: center;
    padding-top: $spacing-lg;
    border-top: 1px solid rgba(255, 255, 255, 0.1);
    
    p {
      font-size: $font-xs;
      color: rgba(255, 255, 255, 0.6);
      margin: 4px 0;
    }
  }
}

.section-footer {
  text-align: center;
  margin-top: $spacing-2xl;
  
  .view-more-btn {
    @include flex-vertical-center;
    @include button-primary;
    margin: 0 auto;
  }
}
</style>