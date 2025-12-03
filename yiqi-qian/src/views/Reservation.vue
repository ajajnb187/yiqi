<template>
  <div class="reservation-page">
    <!-- 页面头部 -->
    <header class="page-header">
      <div class="container">
        <div class="header-content">
          <div class="header-left">
            <router-link to="/home" class="back-link">
              <el-icon><ArrowLeft /></el-icon>
              <span>返回首页</span>
            </router-link>
          </div>
          <div class="header-center">
            <h1>我的预约</h1>
            <p>管理您的设备预约记录</p>
          </div>
          <div class="header-right">
            <el-button type="primary" :icon="Plus" @click="$router.push('/equipment')">
              新建预约
            </el-button>
          </div>
        </div>
      </div>
    </header>

    <div class="page-content">
      <div class="container">
        <!-- 统计卡片 -->
        <div class="stats-cards">
          <div class="stat-card">
            <div class="stat-icon pending">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.pending }}</div>
              <div class="stat-label">待审核</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon approved">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.approved }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon completed">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.completed }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon rejected">
              <el-icon><Close /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.rejected }}</div>
              <div class="stat-label">已拒绝</div>
            </div>
          </div>
        </div>

        <!-- 筛选和搜索 -->
        <div class="filter-section">
          <el-tabs v-model="activeStatus" @tab-change="handleStatusChange">
            <el-tab-pane label="全部" name="all"></el-tab-pane>
            <el-tab-pane label="待审核" name="PENDING"></el-tab-pane>
            <el-tab-pane label="已通过" name="APPROVED"></el-tab-pane>
            <el-tab-pane label="已完成" name="COMPLETED"></el-tab-pane>
            <el-tab-pane label="已拒绝" name="REJECTED"></el-tab-pane>
          </el-tabs>
          
          <div class="filter-actions">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索设备名称..."
              :prefix-icon="Search"
              clearable
              @change="handleSearch"
            />
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              @change="handleSearch"
            />
          </div>
        </div>

        <!-- 预约列表 -->
        <div class="reservation-list" v-loading="loading">
          <div
            v-for="reservation in reservationList"
            :key="reservation.id"
            class="reservation-card"
          >
            <div class="card-header">
              <div class="equipment-info">
                <img :src="getEquipmentImage(reservation)" class="equipment-image">
                <div class="equipment-details">
                  <h3 class="equipment-name">{{ reservation.equipmentName }}</h3>
                  <p class="equipment-model">{{ reservation.equipmentModel }}</p>
                  <div class="equipment-location">
                    <el-icon><Location /></el-icon>
                    <span>{{ reservation.location }}</span>
                  </div>
                </div>
              </div>
              <el-tag :type="getStatusType(reservation.status)" size="large">
                {{ getStatusText(reservation.status) }}
              </el-tag>
            </div>

            <div class="card-body">
              <div class="reservation-info">
                <div class="info-item">
                  <div class="info-label">
                    <el-icon><Calendar /></el-icon>
                    <span>预约日期</span>
                  </div>
                  <div class="info-value">{{ formatDate(reservation.startTime) }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">
                    <el-icon><Clock /></el-icon>
                    <span>使用时间</span>
                  </div>
                  <div class="info-value">{{ formatTime(reservation.startTime) }} - {{ formatTime(reservation.endTime) }}</div>
                </div>
                <div class="info-item">
                  <div class="info-label">
                    <el-icon><Document /></el-icon>
                    <span>使用目的</span>
                  </div>
                  <div class="info-value">{{ reservation.purpose }}</div>
                </div>
                <div class="info-item" v-if="reservation.approvalOpinion && reservation.status === 'REJECTED'">
                  <div class="info-label">
                    <el-icon><WarningFilled /></el-icon>
                    <span>拒绝原因</span>
                  </div>
                  <div class="info-value reject-reason">{{ reservation.approvalOpinion }}</div>
                </div>
              </div>
            </div>

            <div class="card-footer">
              <div class="card-meta">
                <span>预约编号：{{ reservation.id }}</span>
                <span>提交时间：{{ formatDateTime(reservation.createTime) }}</span>
              </div>
              <div class="card-actions">
                <el-button
                  v-if="reservation.status === 'PENDING'"
                  type="danger"
                  size="small"
                  :icon="Delete"
                  @click="cancelReservation(reservation.id)"
                >
                  取消预约
                </el-button>
                <el-button
                  v-if="reservation.status === 'COMPLETED'"
                  type="primary"
                  size="small"
                  :icon="Edit"
                  @click="showReviewDialog(reservation)"
                >
                  评价设备
                </el-button>
                <el-button
                  size="small"
                  :icon="View"
                  @click="viewDetail(reservation)"
                >
                  查看详情
                </el-button>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <el-empty
            v-if="!loading && reservationList.length === 0"
            description="暂无预约记录"
            :image-size="180"
          >
            <el-button type="primary" @click="$router.push('/equipment')">去预约设备</el-button>
          </el-empty>
        </div>

        <!-- 分页 -->
        <div class="pagination-wrapper" v-if="reservationList.length > 0">
          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :total="pagination.total"
            :page-sizes="[10, 20, 50]"
            layout="total, sizes, prev, pager, next"
            @current-change="loadReservations"
            @size-change="loadReservations"
          />
        </div>
      </div>
    </div>

    <!-- 评价对话框 -->
    <el-dialog v-model="showReview" title="评价设备" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="设备评分">
          <el-rate v-model="reviewForm.rating" show-text />
        </el-form-item>
        <el-form-item label="使用体验">
          <el-input
            v-model="reviewForm.content"
            type="textarea"
            :rows="4"
            placeholder="请分享您的使用体验..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReview = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Plus, Clock, CircleCheck, Check, Close, Search, Calendar, Location,
  Document, WarningFilled, Delete, Edit, View, ArrowLeft
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyReservations, cancelReservation as cancelReservationApi } from '@/api/reservation'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const activeStatus = ref('all')
const searchKeyword = ref('')
const dateRange = ref([])
const reservationList = ref([])
const showReview = ref(false)
const currentReservation = ref(null)

const stats = ref({
  pending: 0,
  approved: 0,
  completed: 0,
  rejected: 0
})

const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

const reviewForm = ref({
  rating: 5,
  content: ''
})

onMounted(() => {
  loadReservations()
})

const loadReservations = async () => {
  loading.value = true
  try {
    // 获取当前登录用户ID
    const userId = localStorage.getItem('userId')
    if (!userId) {
      ElMessage.error('请先登录')
      router.push('/login')
      return
    }
    
    const params = {
      current: pagination.value.current,
      size: pagination.value.size,
      userId: userId,
      status: activeStatus.value === 'all' ? null : activeStatus.value,
      keyword: searchKeyword.value
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dayjs(dateRange.value[0]).format('YYYY-MM-DD')
      params.endDate = dayjs(dateRange.value[1]).format('YYYY-MM-DD')
    }
    
    const res = await getMyReservations(params)
    reservationList.value = res.data.records
    pagination.value.total = res.data.total
    
    // 更新统计数据
    updateStats()
  } catch (error) {
    ElMessage.error('加载预约列表失败')
  } finally {
    loading.value = false
  }
}

const updateStats = () => {
  // 这里应该从API获取统计数据，暂时用前端计算
  stats.value = {
    pending: reservationList.value.filter(r => r.status === 'PENDING').length,
    approved: reservationList.value.filter(r => r.status === 'APPROVED').length,
    completed: reservationList.value.filter(r => r.status === 'COMPLETED').length,
    rejected: reservationList.value.filter(r => r.status === 'REJECTED').length
  }
}

const handleStatusChange = () => {
  pagination.value.current = 1
  loadReservations()
}

const handleSearch = () => {
  pagination.value.current = 1
  loadReservations()
}

const cancelReservation = async (id) => {
  try {
    await ElMessageBox.confirm('确定要取消这个预约吗？', '提示', {
      type: 'warning'
    })
    
    // 获取当前登录用户ID
    const userId = localStorage.getItem('userId')
    await cancelReservationApi(id, userId)
    ElMessage.success('预约已取消')
    loadReservations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消预约失败')
    }
  }
}

const showReviewDialog = (reservation) => {
  currentReservation.value = reservation
  reviewForm.value = {
    rating: 5,
    content: ''
  }
  showReview.value = true
}

const submitReview = async () => {
  // 提交评价逻辑
  ElMessage.success('感谢您的评价')
  showReview.value = false
}

const viewDetail = (reservation) => {
  router.push(`/equipment/${reservation.equipmentId}`)
}

const getEquipmentImage = (reservation) => {
  if (reservation.equipmentImage) {
    return reservation.equipmentImage
  }
  return ''
}

const getStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'COMPLETED': 'info',
    'REJECTED': 'danger',
    'CANCELLED': 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'COMPLETED': '已完成',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || '未知'
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY年MM月DD日') : '-'
}

const formatDateTime = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

const formatTime = (date) => {
  return date ? dayjs(date).format('HH:mm') : '-'
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.reservation-page {
  min-height: 100vh;
  background: $bg-secondary;
}

.page-header {
  background: $white;
  border-bottom: 1px solid $gray-200;
  padding: $spacing-xl 0;
  
  .container {
    @include container;
  }
  
  .header-content {
    @include flex-between;
    align-items: center;
    
    .header-left {
      .back-link {
        @include flex-vertical-center;
        gap: $spacing-sm;
        color: $text-secondary;
        font-size: $font-sm;
        transition: color $transition-base;
        
        &:hover {
          color: $primary-color;
        }
      }
    }
    
    .header-center {
      text-align: center;
      flex: 1;
    }
    
    h1 {
      font-size: 28px;
      font-weight: $font-bold;
      color: $text-primary;
      margin-bottom: 4px;
    }
    
    p {
      font-size: $font-sm;
      color: $text-tertiary;
    }
  }
}

.page-content {
  padding: $spacing-xl 0;
}

.container {
  @include container;
}

// 统计卡片
.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: $spacing-lg;
  margin-bottom: $spacing-xl;
  
  @include responsive(md) {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .stat-card {
    @include card-base;
    @include flex-vertical-center;
    gap: $spacing-lg;
    padding: $spacing-lg;
    
    .stat-icon {
      width: 56px;
      height: 56px;
      @include flex-center;
      border-radius: $radius-lg;
      font-size: 24px;
      
      &.pending {
        background: rgba(251, 191, 36, 0.1);
        color: $warning-color;
      }
      
      &.approved {
        background: rgba(16, 185, 129, 0.1);
        color: $success-color;
      }
      
      &.completed {
        background: rgba(59, 130, 246, 0.1);
        color: $info-color;
      }
      
      &.rejected {
        background: rgba(239, 68, 68, 0.1);
        color: $danger-color;
      }
    }
    
    .stat-content {
      .stat-value {
        font-size: 32px;
        font-weight: $font-bold;
        color: $text-primary;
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

// 筛选区域
.filter-section {
  background: $white;
  border-radius: $radius-lg;
  padding: $spacing-lg;
  margin-bottom: $spacing-lg;
  
  .filter-actions {
    display: grid;
    grid-template-columns: 2fr 1fr;
    gap: $spacing-md;
    margin-top: $spacing-md;
    
    @include responsive(md) {
      grid-template-columns: 1fr;
    }
  }
}

// 预约列表
.reservation-list {
  min-height: 400px;
  
  .reservation-card {
    @include card-base;
    padding: $spacing-lg;
    margin-bottom: $spacing-md;
    transition: all $transition-base;
    
    &:hover {
      box-shadow: $shadow-lg;
    }
    
    .card-header {
      @include flex-between;
      padding-bottom: $spacing-lg;
      border-bottom: 1px solid $gray-200;
      margin-bottom: $spacing-lg;
      
      .equipment-info {
        @include flex-vertical-center;
        gap: $spacing-md;
        
        .equipment-image {
          width: 120px;
          height: 90px;
          border-radius: $radius-md;
          object-fit: cover;
        }
        
        .equipment-details {
          .equipment-name {
            font-size: $font-lg;
            font-weight: $font-semibold;
            color: $text-primary;
            margin-bottom: 4px;
          }
          
          .equipment-model {
            font-size: $font-sm;
            color: $text-secondary;
            margin-bottom: $spacing-sm;
          }
          
          .equipment-location {
            @include flex-vertical-center;
            gap: 4px;
            font-size: $font-xs;
            color: $text-tertiary;
          }
        }
      }
    }
    
    .card-body {
      .reservation-info {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: $spacing-md;
        
        @include responsive(md) {
          grid-template-columns: 1fr;
        }
        
        .info-item {
          .info-label {
            @include flex-vertical-center;
            gap: 4px;
            font-size: $font-xs;
            color: $text-tertiary;
            margin-bottom: 4px;
          }
          
          .info-value {
            font-size: $font-sm;
            color: $text-primary;
            
            &.reject-reason {
              color: $danger-color;
            }
          }
        }
      }
    }
    
    .card-footer {
      @include flex-between;
      padding-top: $spacing-lg;
      margin-top: $spacing-lg;
      border-top: 1px solid $gray-200;
      
      .card-meta {
        @include flex-vertical-center;
        gap: $spacing-lg;
        font-size: $font-xs;
        color: $text-tertiary;
      }
      
      .card-actions {
        @include flex-vertical-center;
        gap: $spacing-sm;
      }
    }
  }
}

// 分页
.pagination-wrapper {
  margin-top: $spacing-xl;
  @include flex-center;
}
</style>