<template>
  <div class="admin-layout">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside :width="isCollapse ? '64px' : '240px'">
        <div class="logo-section">
          <transition name="fade">
            <div v-if="!isCollapse" class="logo-content">
              <el-icon class="logo-icon"><Platform /></el-icon>
              <div class="logo-text">
                <h3>梧州学院</h3>
                <p>管理后台</p>
              </div>
            </div>
            <el-icon v-else class="logo-icon-collapsed"><Platform /></el-icon>
          </transition>
        </div>

        <el-scrollbar class="menu-scrollbar">
          <el-menu
            :default-active="$route.path"
            :collapse="isCollapse"
            router
            class="admin-menu"
          >
            <el-menu-item index="/admin/dashboard">
              <el-icon><DataAnalysis /></el-icon>
              <template #title>数据统计</template>
            </el-menu-item>
            <el-menu-item index="/admin/equipment">
              <el-icon><Box /></el-icon>
              <template #title>设备管理</template>
            </el-menu-item>
            <el-menu-item index="/admin/reservation">
              <el-icon><Calendar /></el-icon>
              <template #title>预约管理</template>
            </el-menu-item>
            <el-menu-item index="/admin/user">
              <el-icon><User /></el-icon>
              <template #title>用户管理</template>
            </el-menu-item>
            <el-menu-item index="/admin/notice">
              <el-icon><Bell /></el-icon>
              <template #title>通知管理</template>
            </el-menu-item>
            <el-menu-item index="/admin/training">
              <el-icon><Reading /></el-icon>
              <template #title>培训管理</template>
            </el-menu-item>
            <el-menu-item index="/admin/help">
              <el-icon><QuestionFilled /></el-icon>
              <template #title>帮助中心</template>
            </el-menu-item>
            <el-menu-item index="/admin/ai-analysis">
              <el-icon><Cpu /></el-icon>
              <template #title>AI数据分析</template>
            </el-menu-item>
          </el-menu>
        </el-scrollbar>
      </el-aside>

      <!-- 主体内容 -->
      <el-container>
        <!-- 顶部导航栏 -->
        <el-header class="admin-header">
          <div class="header-left">
            <el-icon class="collapse-icon" @click="toggleCollapse">
              <Fold v-if="!isCollapse" />
              <Expand v-else />
            </el-icon>
            <el-breadcrumb separator="/">
              <el-breadcrumb-item :to="{ path: '/admin/dashboard' }">首页</el-breadcrumb-item>
              <el-breadcrumb-item v-if="currentRoute">{{ currentRoute }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>

          <div class="header-right">
            <!-- 全屏按钮 -->
            <el-tooltip content="全屏" placement="bottom">
              <el-icon class="header-icon" @click="toggleFullscreen">
                <FullScreen />
              </el-icon>
            </el-tooltip>

            <!-- 通知 -->
            <el-icon class="header-icon">
              <Bell />
            </el-icon>

            <!-- 消息中心 -->
            <MessageCenter :is-admin="true" />

            <!-- 用户下拉菜单 -->
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="36">{{ userInfo.realName?.charAt(0) }}</el-avatar>
                <span class="user-name">{{ userInfo.realName }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="home">
                    <el-icon><HomeFilled /></el-icon>
                    返回前台
                  </el-dropdown-item>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <!-- 主要内容区 -->
        <el-main class="admin-main">
          <router-view v-slot="{ Component }">
            <transition name="fade-transform" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>

        <!-- 底部 -->
        <el-footer class="admin-footer">
          <span>© 2024 梧州学院大型仪器设备共享平台 - 管理后台</span>
        </el-footer>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Platform, DataAnalysis, Box, Calendar, User, Bell, Reading, QuestionFilled,
  Fold, Expand, FullScreen, HomeFilled, SwitchButton, Cpu
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import MessageCenter from '@/components/MessageCenter.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const isCollapse = ref(false)
const userInfo = computed(() => userStore.userInfo)

const currentRoute = computed(() => {
  const routeMap = {
    '/admin/dashboard': '数据统计',
    '/admin/equipment': '设备管理',
    '/admin/reservation': '预约管理',
    '/admin/user': '用户管理',
    '/admin/notice': '通知管理',
    '/admin/training': '培训管理',
    '/admin/ai-analysis': 'AI数据分析'
  }
  return routeMap[route.path]
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const toggleFullscreen = () => {
  if (!document.fullscreenElement) {
    document.documentElement.requestFullscreen()
  } else {
    document.exitFullscreen()
  }
}

const handleCommand = async (command) => {
  switch (command) {
    case 'home':
      router.push('/home')
      break
    case 'profile':
      router.push('/user')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
          type: 'warning'
        })
        await userStore.userLogout()
        router.push('/login')
        ElMessage.success('已退出登录')
      } catch (error) {
        // 取消退出
      }
      break
  }
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.admin-layout {
  height: 100vh;
  
  .el-container {
    height: 100%;
  }
}

// 侧边栏
.el-aside {
  background: linear-gradient(180deg, #1a1f3a 0%, #2d3561 100%);
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
  transition: width $transition-base;
  overflow: hidden;
  
  .logo-section {
    height: 64px;
    @include flex-center;
    padding: $spacing-md;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    
    .logo-content {
      @include flex-vertical-center;
      gap: $spacing-md;
      
      .logo-icon {
        font-size: 32px;
        color: $white;
      }
      
      .logo-text {
        color: $white;
        
        h3 {
          font-size: $font-base;
          font-weight: $font-bold;
          line-height: 1.2;
          margin-bottom: 2px;
        }
        
        p {
          font-size: $font-xs;
          opacity: 0.8;
        }
      }
    }
    
    .logo-icon-collapsed {
      font-size: 32px;
      color: $white;
    }
  }
  
  .menu-scrollbar {
    height: calc(100vh - 64px);
  }
  
  .admin-menu {
    border: none;
    background: transparent;
    
    :deep(.el-menu-item) {
      color: rgba(255, 255, 255, 0.8);
      
      &:hover {
        background: rgba(255, 255, 255, 0.1);
        color: $white;
      }
      
      &.is-active {
        background: rgba(26, 86, 219, 0.8);
        color: $white;
      }
    }
  }
}

// 顶部导航
.admin-header {
  background: $white;
  @include flex-between;
  padding: 0 $spacing-lg;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  
  .header-left {
    @include flex-vertical-center;
    gap: $spacing-lg;
    
    .collapse-icon {
      font-size: 20px;
      cursor: pointer;
      padding: 8px;
      border-radius: $radius-sm;
      transition: all $transition-base;
      
      &:hover {
        background: $gray-100;
      }
    }
  }
  
  .header-right {
    @include flex-vertical-center;
    gap: $spacing-lg;
    
    .header-icon {
      font-size: 20px;
      cursor: pointer;
      padding: 8px;
      border-radius: $radius-sm;
      transition: all $transition-base;
      
      &:hover {
        background: $gray-100;
      }
    }
    
    .header-badge {
      cursor: pointer;
    }
    
    .user-info {
      @include flex-vertical-center;
      gap: $spacing-sm;
      cursor: pointer;
      padding: 4px $spacing-sm;
      border-radius: $radius-md;
      transition: all $transition-base;
      
      &:hover {
        background: $gray-100;
      }
      
      .user-name {
        font-size: $font-sm;
        font-weight: $font-medium;
      }
    }
  }
}

// 主要内容
.admin-main {
  background: #f0f2f5;
  padding: $spacing-lg;
  overflow-y: auto;
}

// 底部
.admin-footer {
  height: 48px;
  background: $white;
  border-top: 1px solid $gray-200;
  @include flex-center;
  font-size: $font-xs;
  color: $text-tertiary;
}

// 过渡动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s;
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-30px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(30px);
}
</style>