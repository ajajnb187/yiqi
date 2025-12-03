<template>
  <div class="dashboard">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="6" v-for="stat in stats" :key="stat.key">
        <div class="stat-card" :class="stat.key">
          <div class="stat-icon">
            <el-icon :component="stat.icon" />
          </div>
          <div class="stat-content">
            <div class="stat-label">{{ stat.label }}</div>
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-trend" :class="stat.trend > 0 ? 'up' : 'down'">
              <el-icon>
                <CaretTop v-if="stat.trend > 0" />
                <CaretBottom v-else />
              </el-icon>
              <span>{{ Math.abs(stat.trend) }}%</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表和排行榜区域 -->
    <el-row :gutter="16" class="charts-row">
      <!-- 设备状态分布 - 左边 -->
      <el-col :xs="24" :lg="10">
        <div class="chart-card">
          <div class="card-header">
            <h3>设备状态分布</h3>
          </div>
          <div id="equipmentChart" class="chart"></div>
        </div>
      </el-col>

      <!-- 热门设备排行 - 右边 -->
      <el-col :xs="24" :lg="14">
        <div class="data-card">
          <div class="card-header">
            <h3>热门设备排行</h3>
            <el-link type="primary" :underline="false">查看更多</el-link>
          </div>
          <div class="equipment-list">
            <div v-for="(item, index) in popularEquipment" :key="item.id" class="equipment-item">
              <div class="rank" :class="'rank-' + (index + 1)">{{ index + 1 }}</div>
              <div class="equipment-info">
                <div class="name">{{ item.name }}</div>
                <div class="stats">
                  <span><el-icon><View /></el-icon> {{ item.views }}</span>
                  <span><el-icon><Calendar /></el-icon> {{ item.reservations }}</span>
                </div>
              </div>
              <el-progress
                :percentage="item.usage"
                :color="getProgressColor(item.usage)"
                :show-text="false"
              />
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 待办事项 -->
    <el-row :gutter="16">
      <el-col :span="24">
        <div class="todo-card">
          <div class="card-header">
            <h3>待办事项</h3>
          </div>
          <div class="todo-grid">
            <div class="todo-item" @click="$router.push('/admin/reservation')">
              <div class="todo-icon pending">
                <el-icon><Clock /></el-icon>
              </div>
              <div class="todo-content">
                <div class="todo-count">{{ todoStats.pendingReservations }}</div>
                <div class="todo-label">待审核预约</div>
              </div>
            </div>
            <div class="todo-item" @click="$router.push('/admin/equipment')">
              <div class="todo-icon maintenance">
                <el-icon><Tools /></el-icon>
              </div>
              <div class="todo-content">
                <div class="todo-count">{{ todoStats.maintenanceEquipment }}</div>
                <div class="todo-label">维护中设备</div>
              </div>
            </div>
            <div class="todo-item" @click="$router.push('/admin/user')">
              <div class="todo-icon verify">
                <el-icon><UserFilled /></el-icon>
              </div>
              <div class="todo-content">
                <div class="todo-count">{{ todoStats.unverifiedUsers }}</div>
                <div class="todo-label">待认证用户</div>
              </div>
            </div>
            <div class="todo-item" @click="$router.push('/admin/training')">
              <div class="todo-icon training">
                <el-icon><Reading /></el-icon>
              </div>
              <div class="todo-content">
                <div class="todo-count">{{ todoStats.ongoingTrainings }}</div>
                <div class="todo-label">进行中培训</div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import {
  TrendCharts, Box, Calendar, User, CaretTop, CaretBottom,
  View, Clock, Tools, UserFilled, Reading
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { 
  getOverview, 
  getEquipmentRanking, 
  getEquipmentStatus
} from '@/api/statistics'
import dayjs from 'dayjs'

const router = useRouter()

const stats = ref([
  { key: 'equipment', label: '设备总数', value: 156, trend: 12, icon: Box },
  { key: 'users', label: '用户总数', value: 2845, trend: 8, icon: User },
  { key: 'reservations', label: '本月预约', value: 489, trend: -5, icon: Calendar },
  { key: 'trainings', label: '今日预约', value: 67, trend: 15, icon: Reading }
])

const popularEquipment = ref([])

const todoStats = ref({
  pendingReservations: 23,
  maintenanceEquipment: 5,
  unverifiedUsers: 12,
  ongoingTrainings: 8
})

let equipmentChartInstance = null

onMounted(() => {
  loadStatistics()
  initEquipmentChart()
})

onBeforeUnmount(() => {
  if (equipmentChartInstance) {
    equipmentChartInstance.dispose()
  }
})

const loadStatistics = async () => {
  try {
    // 加载概览数据
    const overviewRes = await getOverview()
    if (overviewRes.data) {
      // 更新统计卡片数据
      stats.value = [
        { 
          key: 'equipment', 
          label: '设备总数', 
          value: overviewRes.data.equipmentCount || 0, 
          trend: 12, 
          icon: Box 
        },
        { 
          key: 'users', 
          label: '用户总数', 
          value: overviewRes.data.userCount || 0, 
          trend: 8, 
          icon: User 
        },
        { 
          key: 'reservations', 
          label: '本月预约', 
          value: overviewRes.data.totalReservationCount || 0, 
          trend: -5, 
          icon: Calendar 
        },
        { 
          key: 'trainings', 
          label: '今日预约', 
          value: overviewRes.data.reservationCount || 0, 
          trend: 15, 
          icon: Reading 
        }
      ]
      
      // 更新待办事项数据
      todoStats.value = {
        pendingReservations: overviewRes.data.pendingReservationCount || 0,
        maintenanceEquipment: overviewRes.data.maintenanceEquipmentCount || 0,
        unverifiedUsers: 0,
        ongoingTrainings: 0
      }
    }
    
    // 加载设备排行
    const rankingRes = await getEquipmentRanking(5)
    if (rankingRes.data) {
      popularEquipment.value = rankingRes.data
    }
    
    // 加载设备状态数据并更新图表
    await updateEquipmentChart()
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const updateEquipmentChart = async () => {
  try {
    const res = await getEquipmentStatus()
    if (res.data && equipmentChartInstance) {
      const statusMap = {
        'AVAILABLE': { name: '可用', color: '#10b981' },
        'IN_USE': { name: '使用中', color: '#f59e0b' },
        'MAINTENANCE': { name: '维护中', color: '#6b7280' },
        'FAULT': { name: '故障', color: '#ef4444' },
        'OFFLINE': { name: '下线', color: '#9ca3af' }
      }
      
      const data = Object.entries(res.data).map(([status, count]) => ({
        value: count,
        name: statusMap[status]?.name || status,
        itemStyle: { color: statusMap[status]?.color || '#6b7280' }
      }))
      
      equipmentChartInstance.setOption({
        series: [{
          data: data
        }]
      })
    }
  } catch (error) {
    console.error('加载设备状态失败:', error)
  }
}

const initEquipmentChart = () => {
  const chartDom = document.getElementById('equipmentChart')
  equipmentChartInstance = echarts.init(chartDom)
  
  const option = {
    tooltip: {
      trigger: 'item'
    },
    legend: {
      bottom: '5%',
      left: 'center'
    },
    series: [
      {
        name: '设备状态',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 16,
            fontWeight: 'bold'
          }
        },
        data: [
          { value: 98, name: '可用', itemStyle: { color: '#10b981' } },
          { value: 32, name: '使用中', itemStyle: { color: '#f59e0b' } },
          { value: 18, name: '维护中', itemStyle: { color: '#6b7280' } },
          { value: 8, name: '故障', itemStyle: { color: '#ef4444' } }
        ]
      }
    ]
  }
  
  equipmentChartInstance.setOption(option)
}

const getProgressColor = (percentage) => {
  if (percentage > 80) return '#ef4444'
  if (percentage > 60) return '#f59e0b'
  return '#10b981'
}

const getStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝'
  }
  return statusMap[status] || '未知'
}

const formatTime = (time) => {
  const now = dayjs()
  const target = dayjs(time)
  const diffMinutes = now.diff(target, 'minute')
  
  if (diffMinutes < 1) return '刚刚'
  if (diffMinutes < 60) return `${diffMinutes}分钟前`
  const diffHours = now.diff(target, 'hour')
  if (diffHours < 24) return `${diffHours}小时前`
  return target.format('MM-DD HH:mm')
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.dashboard {
  .stats-row {
    margin-bottom: $spacing-lg;
  }
  
  .stat-card {
    @include card-base;
    padding: $spacing-lg;
    @include flex-vertical-center;
    gap: $spacing-lg;
    
    .stat-icon {
      width: 64px;
      height: 64px;
      @include flex-center;
      border-radius: $radius-lg;
      font-size: 28px;
      color: $white;
    }
    
    &.equipment .stat-icon {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
    
    &.users .stat-icon {
      background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    }
    
    &.reservations .stat-icon {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }
    
    &.trainings .stat-icon {
      background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
    }
    
    .stat-content {
      flex: 1;
      
      .stat-label {
        font-size: $font-sm;
        color: $text-tertiary;
        margin-bottom: 4px;
      }
      
      .stat-value {
        font-size: 32px;
        font-weight: $font-bold;
        color: $text-primary;
        margin-bottom: 4px;
      }
      
      .stat-trend {
        @include flex-vertical-center;
        gap: 4px;
        font-size: $font-sm;
        
        &.up {
          color: $success-color;
        }
        
        &.down {
          color: $danger-color;
        }
      }
    }
  }
  
  .charts-row {
    margin-bottom: $spacing-lg;
  }
  
  .chart-card {
    @include card-base;
    padding: $spacing-lg;
    
    .card-header {
      @include flex-between;
      margin-bottom: $spacing-lg;
      
      h3 {
        font-size: $font-lg;
        font-weight: $font-semibold;
      }
    }
    
    .chart {
      height: 300px;
    }
  }
  
  .data-row {
    margin-bottom: $spacing-lg;
  }
  
  .data-card {
    @include card-base;
    padding: $spacing-lg;
    
    .card-header {
      @include flex-between;
      margin-bottom: $spacing-lg;
      padding-bottom: $spacing-md;
      border-bottom: 1px solid $gray-200;
      
      h3 {
        font-size: $font-lg;
        font-weight: $font-semibold;
      }
    }
    
    .equipment-list {
      .equipment-item {
        @include flex-vertical-center;
        gap: $spacing-md;
        padding: $spacing-md 0;
        border-bottom: 1px solid $gray-100;
        
        &:last-child {
          border-bottom: none;
        }
        
        .rank {
          width: 32px;
          height: 32px;
          @include flex-center;
          border-radius: 50%;
          font-weight: $font-bold;
          font-size: $font-sm;
          
          &.rank-1 {
            background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
            color: #8b6914;
          }
          
          &.rank-2 {
            background: linear-gradient(135deg, #c0c0c0 0%, #e8e8e8 100%);
            color: #6b6b6b;
          }
          
          &.rank-3 {
            background: linear-gradient(135deg, #cd7f32 0%, #e39c6b 100%);
            color: #6b4423;
          }
          
          &:not(.rank-1):not(.rank-2):not(.rank-3) {
            background: $gray-100;
            color: $text-secondary;
          }
        }
        
        .equipment-info {
          flex: 1;
          
          .name {
            font-size: $font-sm;
            font-weight: $font-medium;
            margin-bottom: 4px;
          }
          
          .stats {
            @include flex-vertical-center;
            gap: $spacing-md;
            font-size: $font-xs;
            color: $text-tertiary;
            
            span {
              @include flex-vertical-center;
              gap: 4px;
            }
          }
        }
        
        :deep(.el-progress) {
          width: 100px;
        }
      }
    }
    
    .reservation-list {
      .reservation-item {
        @include flex-vertical-center;
        gap: $spacing-md;
        padding: $spacing-md 0;
        border-bottom: 1px solid $gray-100;
        
        &:last-child {
          border-bottom: none;
        }
        
        .reservation-info {
          flex: 1;
          
          .user-name {
            font-size: $font-sm;
            font-weight: $font-medium;
            margin-bottom: 2px;
          }
          
          .equipment-name {
            font-size: $font-xs;
            color: $text-secondary;
            margin-bottom: 2px;
          }
          
          .time {
            font-size: $font-xs;
            color: $text-tertiary;
          }
        }
      }
    }
  }
  
  .todo-card {
    @include card-base;
    padding: $spacing-lg;
    
    .card-header {
      margin-bottom: $spacing-lg;
      
      h3 {
        font-size: $font-lg;
        font-weight: $font-semibold;
      }
    }
    
    .todo-grid {
      display: grid;
      grid-template-columns: repeat(4, 1fr);
      gap: $spacing-md;
      
      @media (max-width: 992px) {
        grid-template-columns: repeat(2, 1fr);
      }
      
      .todo-item {
        @include flex-vertical-center;
        gap: $spacing-md;
        padding: $spacing-lg;
        background: $gray-50;
        border-radius: $radius-lg;
        cursor: pointer;
        transition: all $transition-base;
        
        &:hover {
          background: $gray-100;
          transform: translateY(-2px);
        }
        
        .todo-icon {
          width: 48px;
          height: 48px;
          @include flex-center;
          border-radius: $radius-md;
          font-size: 24px;
          color: $white;
          
          &.pending {
            background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%);
          }
          
          &.maintenance {
            background: linear-gradient(135deg, #6b7280 0%, #9ca3af 100%);
          }
          
          &.verify {
            background: linear-gradient(135deg, #3b82f6 0%, #60a5fa 100%);
          }
          
          &.training {
            background: linear-gradient(135deg, #8b5cf6 0%, #a78bfa 100%);
          }
        }
        
        .todo-content {
          .todo-count {
            font-size: 28px;
            font-weight: $font-bold;
            color: $text-primary;
            margin-bottom: 4px;
          }
          
          .todo-label {
            font-size: $font-xs;
            color: $text-tertiary;
          }
        }
      }
    }
  }
}
</style>