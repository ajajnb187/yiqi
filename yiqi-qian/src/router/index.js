import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/equipment',
    name: 'Equipment',
    component: () => import('@/views/Equipment.vue'),
    meta: { title: '设备中心' }
  },
  {
    path: '/equipment/:id',
    name: 'EquipmentDetail',
    component: () => import('@/views/EquipmentDetail.vue'),
    meta: { title: '设备详情' }
  },
  {
    path: '/reservation',
    name: 'Reservation',
    component: () => import('@/views/Reservation.vue'),
    meta: { title: '我的预约', requireAuth: true }
  },
  {
    path: '/training',
    name: 'Training',
    component: () => import('@/views/Training.vue'),
    meta: { title: '培训服务' }
  },
  {
    path: '/notice',
    name: 'Notice',
    component: () => import('@/views/Notice.vue'),
    meta: { title: '通知公告' }
  },
  {
    path: '/help',
    name: 'Help',
    component: () => import('@/views/Help.vue'),
    meta: { title: '帮助中心' }
  },
  {
    path: '/ai-assistant',
    name: 'AIAssistant',
    component: () => import('@/views/AIAssistant.vue'),
    meta: { title: 'AI智能助手' }  // 用户端：设备推荐、预约检测、智能问答
  },
  {
    path: '/user',
    name: 'User',
    component: () => import('@/views/User.vue'),
    meta: { title: '个人中心', requireAuth: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('@/views/Admin/Layout.vue'),
    meta: { title: '后台管理', requireAuth: true, requireAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Admin/Dashboard.vue'),
        meta: { title: '数据统计' }
      },
      {
        path: 'equipment',
        name: 'AdminEquipment',
        component: () => import('@/views/Admin/Equipment.vue'),
        meta: { title: '设备管理' }
      },
      {
        path: 'reservation',
        name: 'AdminReservation',
        component: () => import('@/views/Admin/Reservation.vue'),
        meta: { title: '预约管理' }
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: () => import('@/views/Admin/User.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'notice',
        name: 'AdminNotice',
        component: () => import('@/views/Admin/Notice.vue'),
        meta: { title: '通知管理' }
      },
      {
        path: 'training',
        name: 'AdminTraining',
        component: () => import('@/views/Admin/Training.vue'),
        meta: { title: '培训管理' }
      },
      {
        path: 'help',
        name: 'AdminHelp',
        component: () => import('@/views/Admin/HelpManagement.vue'),
        meta: { title: '帮助中心管理' }
      },
      {
        path: 'ai-analysis',
        name: 'AdminAIAnalysis',
        component: () => import('@/views/Admin/AIAnalysis.vue'),
        meta: { title: 'AI数据分析' }  // 管理员端：数据分析、统计报告
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = `${to.meta.title || ''} - 梧州学院大型仪器设备共享平台`
  
  const userStore = useUserStore()
  
  // 需要登录的页面
  if (to.meta.requireAuth) {
    if (!userStore.token) {
      next({
        path: '/login',
        query: { redirect: to.fullPath }
      })
      return
    }
    
    // 需要管理员权限的页面
    if (to.meta.requireAdmin) {
      const userInfo = userStore.userInfo
      if (!userInfo || userInfo.role !== 'admin') {
        ElMessage.error('您没有权限访问该页面')
        next('/home')
        return
      }
    }
  }
  
  // 已登录用户访问登录页，直接跳转到首页或后台
  if (to.path === '/login' && userStore.token) {
    const userInfo = userStore.userInfo
    if (userInfo && userInfo.role === 'admin') {
      next('/admin/dashboard')
    } else {
      next('/home')
    }
    return
  }
  
  next()
})

export default router




