<template>
  <div class="training-page">
    <!-- 页面头部 -->
    <header class="page-header">
      <div class="header-bg"></div>
      <div class="container">
        <div class="header-top">
          <router-link to="/home" class="back-link">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回首页</span>
          </router-link>
        </div>
        <div class="header-content">
          <h1>培训服务</h1>
          <p>专业的设备使用培训，助您快速掌握操作技能</p>
        </div>
      </div>
    </header>

    <div class="page-content">
      <div class="container">
        <!-- 培训统计 -->
        <div class="training-stats">
          <div class="stat-item">
            <div class="stat-icon">
              <el-icon><Reading /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalCourses }}</div>
              <div class="stat-label">培训课程</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.totalStudents }}</div>
              <div class="stat-label">参训人数</div>
            </div>
          </div>
          <div class="stat-item">
            <div class="stat-icon">
              <el-icon><Trophy /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.myCertificates }}</div>
              <div class="stat-label">我的证书</div>
            </div>
          </div>
        </div>

        <!-- 培训分类标签 -->
        <div class="category-tabs">
          <div
            v-for="category in categories"
            :key="category"
            class="category-tab"
            :class="{ active: selectedCategory === category }"
            @click="selectedCategory = category"
          >
            {{ category }}
          </div>
        </div>

        <!-- 培训列表 -->
        <div class="training-list" v-loading="loading">
          <div
            v-for="training in filteredTrainings"
            :key="training.id"
            class="training-card"
          >
            <div class="card-banner">
              <img :src="getTrainingImage(training)" :alt="training.title">
              <div class="banner-overlay">
                <el-tag :type="getStatusType(training.status)" size="large">
                  {{ getStatusText(training.status) }}
                </el-tag>
              </div>
            </div>

            <div class="card-content">
              <div class="card-header">
                <h3 class="training-title">{{ training.title }}</h3>
                <div class="training-level">
                  <el-tag :type="getLevelType(training.level)" size="small">
                    {{ training.level }}
                  </el-tag>
                </div>
              </div>

              <p class="training-desc">{{ training.content || training.description || '暂无描述' }}</p>

              <div class="training-info">
                <div class="info-item">
                  <el-icon><Calendar /></el-icon>
                  <span>{{ formatDate(training.trainingDate) }}</span>
                </div>
                <div class="info-item">
                  <el-icon><Clock /></el-icon>
                  <span>{{ formatTime(training.startTime, training.endTime) }}</span>
                </div>
                <div class="info-item">
                  <el-icon><Location /></el-icon>
                  <span>{{ training.location }}</span>
                </div>
                <div class="info-item">
                  <el-icon><UserFilled /></el-icon>
                  <span>{{ training.enrolledCount || 0 }}/{{ training.capacity || training.maxCapacity || 0 }}人</span>
                </div>
              </div>

              <div class="training-instructor">
                <el-avatar :size="40">{{ training.instructor?.charAt(0) }}</el-avatar>
                <div class="instructor-info">
                  <div class="instructor-name">{{ training.instructor }}</div>
                  <div class="instructor-title">高级工程师</div>
                </div>
              </div>

              <div class="card-footer">
                <el-progress
                  :percentage="getEnrollmentPercentage(training)"
                  :color="getProgressColor(training)"
                />
                <div class="card-actions">
                  <!-- 已报名(ENROLLED或APPROVED状态) -->
                  <el-button
                    v-if="training.enrolled && (training.enrollmentStatus === 'ENROLLED' || training.enrollmentStatus === 'APPROVED')"
                    type="warning"
                    size="small"
                    @click="cancelEnrollTraining(training)"
                  >
                    取消报名
                  </el-button>
                  
                  <!-- 历史状态标签 -->
                  <el-tag v-else-if="training.enrollmentStatus === 'ATTENDED'" type="success" size="small">
                    ✓ 已参加
                  </el-tag>
                  <el-tag v-else-if="training.enrollmentStatus === 'PASSED'" type="success" size="small">
                    🎉 已通过
                  </el-tag>
                  <el-tag v-else-if="training.enrollmentStatus === 'FAILED'" type="danger" size="small">
                    ✗ 未通过
                  </el-tag>
                  <el-tag v-else-if="training.enrollmentStatus === 'APPROVED_LEAVE'" type="warning" size="small">
                    📋 已请假
                  </el-tag>
                  
                  <!-- 未报名或已取消，可以报名 -->
                  <el-button
                    v-else
                    type="primary"
                    size="small"
                    :icon="Check"
                    @click="enrollTraining(training)"
                    :disabled="!canEnroll(training)"
                  >
                    {{ getEnrollButtonText(training) }}
                  </el-button>
                  
                  <el-button
                    size="small"
                    :icon="View"
                    @click="viewTrainingDetail(training)"
                  >
                    详情
                  </el-button>
                </div>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <el-empty
            v-if="!loading && filteredTrainings.length === 0"
            description="暂无培训课程"
            :image-size="160"
          />
        </div>

        <!-- 我的培训记录 -->
        <div class="my-trainings">
          <div class="section-header">
            <h2>我的培训记录</h2>
            <el-button text :icon="ArrowRight" @click="showAllRecords">查看全部</el-button>
          </div>

          <div class="records-list">
            <div
              v-for="record in myTrainingRecords"
              :key="record.id"
              class="record-card"
            >
              <div class="record-content">
                <div class="record-icon" :class="getRecordStatus(record.status)">
                  <el-icon v-if="record.status === 'PASSED'"><CircleCheck /></el-icon>
                  <el-icon v-else-if="record.status === 'FAILED'"><CircleClose /></el-icon>
                  <el-icon v-else><Clock /></el-icon>
                </div>
                <div class="record-info">
                  <h4>{{ record.trainingTitle }}</h4>
                  <div class="record-meta">
                    <span>完成时间：{{ formatDate(record.completionDate) }}</span>
                    <span v-if="record.score">成绩：{{ record.score }}分</span>
                  </div>
                </div>
              </div>
              <div class="record-actions">
                <el-button
                  v-if="record.status === 'PASSED'"
                  type="primary"
                  size="small"
                  :icon="Document"
                  @click="downloadCertificate(record)"
                >
                  下载证书
                </el-button>
                <el-tag :type="getStatusTagType(record.status)">
                  {{ getRecordStatusText(record.status) }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 培训详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      :title="currentTraining?.title"
      width="800px"
      class="training-detail-dialog"
    >
      <div v-if="currentTraining" class="training-detail-content">
        <!-- 培训图片 -->
        <div v-if="currentTraining.images" class="detail-image">
          <img :src="getTrainingImage(currentTraining)" :alt="currentTraining.title">
        </div>

        <!-- 培训信息 -->
        <div class="detail-section">
          <h3 class="section-title">基本信息</h3>
          <div class="detail-info-grid">
            <div class="info-item">
              <span class="label">培训级别：</span>
              <el-tag :type="getLevelType(currentTraining.level)" size="small">
                {{ currentTraining.level }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="label">培训状态：</span>
              <el-tag :type="getStatusType(currentTraining.status)" size="small">
                {{ getStatusText(currentTraining.status) }}
              </el-tag>
            </div>
            <div class="info-item">
              <span class="label">培训日期：</span>
              <span class="value">{{ formatDate(currentTraining.trainingDate) }}</span>
            </div>
            <div class="info-item">
              <span class="label">培训时间：</span>
              <span class="value">{{ formatTime(currentTraining.startTime, currentTraining.endTime) }}</span>
            </div>
            <div class="info-item">
              <span class="label">培训地点：</span>
              <span class="value">{{ currentTraining.location }}</span>
            </div>
            <div class="info-item">
              <span class="label">讲师：</span>
              <span class="value">{{ currentTraining.instructor }}</span>
            </div>
            <div class="info-item">
              <span class="label">招生人数：</span>
              <span class="value">{{ currentTraining.enrolledCount || 0 }}/{{ currentTraining.capacity || 0 }}人</span>
            </div>
            <div class="info-item">
              <span class="label">报名进度：</span>
              <el-progress
                :percentage="getEnrollmentPercentage(currentTraining)"
                :color="getProgressColor(currentTraining)"
                :show-text="true"
              />
            </div>
          </div>
        </div>

        <!-- 培训内容 -->
        <div v-if="currentTraining.content" class="detail-section">
          <h3 class="section-title">培训内容</h3>
          <p class="section-content">{{ currentTraining.content }}</p>
        </div>

        <!-- 参加要求 -->
        <div v-if="currentTraining.requirements" class="detail-section">
          <h3 class="section-title">参加要求</h3>
          <p class="section-content">{{ currentTraining.requirements }}</p>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
          
          <!-- 已报名(ENROLLED或APPROVED状态)显示取消按钮 -->
          <el-button
            v-if="currentTraining?.enrolled && (currentTraining?.enrollmentStatus === 'ENROLLED' || currentTraining?.enrollmentStatus === 'APPROVED')"
            type="warning"
            @click="cancelEnrollTraining(currentTraining); detailDialogVisible = false"
          >
            取消报名
          </el-button>
          
          <!-- 未报名或已取消，可以报名 -->
          <el-button
            v-else-if="canEnroll(currentTraining)"
            type="primary"
            :icon="Check"
            @click="enrollTraining(currentTraining); detailDialogVisible = false"
          >
            立即报名
          </el-button>
          
          <!-- 历史状态显示标签 -->
          <el-tag v-else-if="currentTraining?.enrollmentStatus === 'ATTENDED'" type="success" size="large">
            ✓ 已参加培训
          </el-tag>
          <el-tag v-else-if="currentTraining?.enrollmentStatus === 'PASSED'" type="success" size="large">
            🎉 已通过培训
          </el-tag>
          <el-tag v-else-if="currentTraining?.enrollmentStatus === 'FAILED'" type="danger" size="large">
            ✗ 未通过培训
          </el-tag>
          <el-tag v-else-if="currentTraining?.enrollmentStatus === 'APPROVED_LEAVE'" type="warning" size="large">
            📋 已请假
          </el-tag>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Reading, User, Trophy, Calendar, Clock, Location, UserFilled,
  Check, View, ArrowRight, CircleCheck, CircleClose, Document, ArrowLeft
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTrainingList, enrollTraining as enrollTrainingApi, cancelEnrollment, getMyEnrollments, getTrainingStats } from '@/api/training'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const selectedCategory = ref('全部')
const trainingList = ref([])
const myTrainingRecords = ref([])

const stats = ref({
  totalCourses: 0,
  totalStudents: 0,
  myCertificates: 0
})

const categories = ['全部', '基础', '中级', '高级']

onMounted(() => {
  loadTrainings()
  loadStats()
  loadMyRecords()
})

const filteredTrainings = computed(() => {
  if (selectedCategory.value === '全部') {
    return trainingList.value
  }
  return trainingList.value.filter(t => t.level === selectedCategory.value)
})

const loadTrainings = async () => {
  loading.value = true
  try {
    const res = await getTrainingList({ current: 1, size: 100 })
    trainingList.value = res.data.records || []
  } catch (error) {
    console.error('加载培训列表失败:', error)
    ElMessage.error('加载培训列表失败')
    trainingList.value = []
  } finally {
    loading.value = false
  }
}

const loadStats = async () => {
  try {
    const res = await getTrainingStats()
    stats.value = res.data
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const loadMyRecords = async () => {
  try {
    const res = await getMyEnrollments()
    myTrainingRecords.value = res.data || []
  } catch (error) {
    console.error('加载我的培训记录失败:', error)
  }
}

const canEnroll = (training) => {
  // 1. 不能重复报名(ENROLLED或APPROVED状态)
  if (training.enrolled && (training.enrollmentStatus === 'ENROLLED' || training.enrollmentStatus === 'APPROVED')) {
    return false
  }
  
  // 2. 已参加/已通过/未通过/已请假不能再报名
  if (['ATTENDED', 'PASSED', 'FAILED', 'APPROVED_LEAVE'].includes(training.enrollmentStatus)) {
    return false
  }
  
  // 3. 培训状态必须是UPCOMING且未满员
  return training.status === 'UPCOMING' && 
         (training.enrolledCount || 0) < (training.capacity || 0)
}

const getEnrollButtonText = (training) => {
  // 检查培训状态
  if (training.status === 'COMPLETED') return '已结束'
  if (training.status === 'CANCELLED') return '已取消'
  if (training.status === 'ONGOING') return '进行中'
  
  // 检查人数
  if ((training.enrolledCount || 0) >= (training.capacity || 0)) return '已满员'
  
  // 默认文字
  return '立即报名'
}

const enrollTraining = async (training) => {
  // 防止重复报名
  if (training.enrolled && (training.enrollmentStatus === 'ENROLLED' || training.enrollmentStatus === 'APPROVED')) {
    ElMessage.warning('您已报名该培训')
    return
  }
  
  // 检查是否可以报名
  if (!canEnroll(training)) {
    ElMessage.warning(getEnrollButtonText(training))
    return
  }
  
  try {
    await enrollTrainingApi(training.id)
    ElMessage.success('报名成功')
    // 重新加载数据以获取最新状态
    await loadTrainings()
    await loadStats()
    await loadMyRecords()
  } catch (error) {
    ElMessage.error(error.message || '报名失败')
  }
}


const cancelEnrollTraining = async (training) => {
  // 只有ENROLLED或APPROVED状态可以取消
  if (training.enrollmentStatus !== 'ENROLLED' && training.enrollmentStatus !== 'APPROVED') {
    ElMessage.warning('当前状态不支持取消报名')
    return
  }
  
  try {
    await ElMessageBox.confirm(
      '确定要取消报名吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await cancelEnrollment(training.id)
    ElMessage.success('取消报名成功')
    // 重新加载数据
    await loadTrainings()
    await loadStats()
    await loadMyRecords()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '取消报名失败')
    }
  }
}

// 详情对话框
const detailDialogVisible = ref(false)
const currentTraining = ref(null)

const viewTrainingDetail = (training) => {
  currentTraining.value = training
  detailDialogVisible.value = true
}

const showAllRecords = () => {
  ElMessage.info('查看全部培训记录')
}

const downloadCertificate = (record) => {
  ElMessage.success('正在下载证书...')
}

const getTrainingImage = (training) => {
  // 使用images字段
  if (training && training.images) {
    try {
      // 尝试作为 JSON 数组解析
      const images = JSON.parse(training.images)
      if (Array.isArray(images) && images.length > 0) {
        return images[0]
      }
    } catch {
      // 如果解析失败，直接返回字符串（可能是本地路径或网络URL）
      return training.images
    }
  }
  
  // 返回默认图片
  return '/placeholder-training.png'
}

const getStatusType = (status) => {
  const typeMap = {
    'UPCOMING': 'success',
    'ONGOING': 'warning',
    'COMPLETED': 'info',
    'CANCELLED': 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    'UPCOMING': '待开始',
    'ONGOING': '进行中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const getLevelType = (level) => {
  const typeMap = {
    '基础': '',
    '中级': 'warning',
    '高级': 'danger'
  }
  return typeMap[level] || ''
}

const getEnrollmentPercentage = (training) => {
  // 使用 capacity 字段（与后端实体类一致）
  const capacity = training.capacity || training.maxCapacity || 1
  const enrolled = training.enrolledCount || 0
  return Math.round((enrolled / capacity) * 100)
}

const getProgressColor = (training) => {
  const percentage = getEnrollmentPercentage(training)
  if (percentage >= 90) return '#f56c6c'
  if (percentage >= 70) return '#e6a23c'
  return '#67c23a'
}

const getRecordStatus = (status) => {
  return status.toLowerCase()
}

const getRecordStatusText = (status) => {
  const statusMap = {
    'PASSED': '已通过',
    'FAILED': '未通过',
    'IN_PROGRESS': '进行中'
  }
  return statusMap[status] || '未知'
}

const getStatusTagType = (status) => {
  const typeMap = {
    'PASSED': 'success',
    'FAILED': 'danger',
    'IN_PROGRESS': 'warning'
  }
  return typeMap[status] || 'info'
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : '-'
}

const formatTime = (startTime, endTime) => {
  if (!startTime && !endTime) return '未设置'
  if (!startTime || !endTime) return '-'
  // startTime 和 endTime 是 LocalTime 格式 (HH:mm:ss)
  return `${startTime.substring(0, 5)}-${endTime.substring(0, 5)}`
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.training-page {
  min-height: 100vh;
  background: $bg-secondary;
}

// 页面头部
.page-header {
  position: relative;
  padding: $spacing-3xl 0;
  overflow: hidden;
  
  .header-bg {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    @include gradient-primary;
    opacity: 0.95;
  }
  
  .container {
    @include container;
    position: relative;
    z-index: 1;
  }
  
  .header-top {
    margin-bottom: $spacing-lg;
    
    .back-link {
      @include flex-vertical-center;
      gap: $spacing-sm;
      color: rgba(255, 255, 255, 0.9);
      font-size: $font-sm;
      transition: all $transition-base;
      
      &:hover {
        color: $white;
        gap: 12px;
      }
    }
  }
  
  .header-content {
    text-align: center;
    color: $white;
    
    h1 {
      font-size: 36px;
      font-weight: $font-bold;
      margin-bottom: $spacing-sm;
    }
    
    p {
      font-size: $font-lg;
      opacity: 0.9;
    }
  }
}

.page-content {
  padding: $spacing-xl 0;
  margin-top: -$spacing-xl;
}

.container {
  @include container;
}

// 培训统计
.training-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: $spacing-lg;
  margin-bottom: $spacing-xl;
  
  @include responsive(md) {
    grid-template-columns: 1fr;
  }
  
  .stat-item {
    @include card-base;
    @include flex-vertical-center;
    gap: $spacing-lg;
    padding: $spacing-xl;
    
    .stat-icon {
      width: 64px;
      height: 64px;
      @include flex-center;
      @include gradient-primary;
      border-radius: $radius-lg;
      color: $white;
      font-size: 28px;
    }
    
    .stat-content {
      .stat-value {
        font-size: 36px;
        font-weight: $font-bold;
        @include gradient-text;
        line-height: 1;
        margin-bottom: 4px;
      }
      
      .stat-label {
        font-size: $font-base;
        color: $text-tertiary;
      }
    }
  }
}

// 分类标签
.category-tabs {
  @include flex-vertical-center;
  gap: $spacing-md;
  margin-bottom: $spacing-xl;
  flex-wrap: wrap;
  
  .category-tab {
    padding: $spacing-sm $spacing-lg;
    border-radius: $radius-full;
    background: $white;
    color: $text-secondary;
    font-size: $font-sm;
    cursor: pointer;
    transition: all $transition-base;
    
    &:hover {
      background: rgba(26, 86, 219, 0.1);
      color: $primary-color;
    }
    
    &.active {
      @include gradient-primary;
      color: $white;
      box-shadow: 0 4px 12px rgba(26, 86, 219, 0.3);
    }
  }
}

// 培训列表
.training-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: $spacing-lg;
  margin-bottom: $spacing-3xl;
  min-height: 400px;
  
  .training-card {
    @include card-base;
    overflow: hidden;
    transition: all $transition-base;
    
    &:hover {
      transform: translateY(-8px);
      box-shadow: $shadow-xl;
    }
    
    .card-banner {
      position: relative;
      height: 200px;
      overflow: hidden;
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
        transition: transform $transition-slow;
      }
      
      .banner-overlay {
        position: absolute;
        top: $spacing-md;
        right: $spacing-md;
      }
      
      &:hover img {
        transform: scale(1.05);
      }
    }
    
    .card-content {
      padding: $spacing-lg;
    }
    
    .card-header {
      @include flex-between;
      margin-bottom: $spacing-sm;
      
      .training-title {
        flex: 1;
        font-size: $font-lg;
        font-weight: $font-semibold;
        color: $text-primary;
        @include text-ellipsis;
      }
    }
    
    .training-desc {
      font-size: $font-sm;
      color: $text-secondary;
      line-height: 1.6;
      margin-bottom: $spacing-md;
      @include text-ellipsis-multi(2);
    }
    
    .training-info {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: $spacing-sm;
      margin-bottom: $spacing-md;
      
      .info-item {
        @include flex-vertical-center;
        gap: 4px;
        font-size: $font-xs;
        color: $text-tertiary;
      }
    }
    
    .training-instructor {
      @include flex-vertical-center;
      gap: $spacing-md;
      padding: $spacing-md;
      background: $gray-50;
      border-radius: $radius-md;
      margin-bottom: $spacing-md;
      
      .instructor-info {
        .instructor-name {
          font-size: $font-sm;
          font-weight: $font-medium;
          color: $text-primary;
          margin-bottom: 2px;
        }
        
        .instructor-title {
          font-size: $font-xs;
          color: $text-tertiary;
        }
      }
    }
    
    .card-footer {
      .card-actions {
        @include flex-between;
        margin-top: $spacing-md;
      }
    }
  }
}

// 我的培训记录
.my-trainings {
  background: $white;
  border-radius: $radius-xl;
  padding: $spacing-xl;
  
  .section-header {
    @include flex-between;
    margin-bottom: $spacing-lg;
    
    h2 {
      font-size: $font-xl;
      font-weight: $font-semibold;
      color: $text-primary;
    }
  }
  
  .records-list {
    .record-card {
      @include flex-between;
      padding: $spacing-lg;
      border-radius: $radius-lg;
      background: $gray-50;
      margin-bottom: $spacing-md;
      transition: all $transition-base;
      
      &:hover {
        background: $gray-100;
      }
      
      .record-content {
        @include flex-vertical-center;
        gap: $spacing-md;
        
        .record-icon {
          width: 48px;
          height: 48px;
          @include flex-center;
          border-radius: 50%;
          font-size: 24px;
          
          &.passed {
            background: rgba(16, 185, 129, 0.1);
            color: $success-color;
          }
          
          &.failed {
            background: rgba(239, 68, 68, 0.1);
            color: $danger-color;
          }
          
          &.in_progress {
            background: rgba(251, 191, 36, 0.1);
            color: $warning-color;
          }
        }
        
        .record-info {
          h4 {
            font-size: $font-base;
            font-weight: $font-medium;
            color: $text-primary;
            margin-bottom: 4px;
          }
          
          .record-meta {
            @include flex-vertical-center;
            gap: $spacing-md;
            font-size: $font-xs;
            color: $text-tertiary;
          }
        }
      }
      
      .record-actions {
        @include flex-vertical-center;
        gap: $spacing-md;
      }
    }
  }
}

// 培训详情对话框样式
.training-detail-dialog {
  .training-detail-content {
    .detail-image {
      width: 100%;
      margin-bottom: $spacing-xl;
      
      img {
        width: 100%;
        height: auto;
        max-height: 400px;
        object-fit: cover;
        border-radius: $radius-lg;
      }
    }
    
    .detail-section {
      margin-bottom: $spacing-xl;
      
      .section-title {
        font-size: $font-lg;
        font-weight: $font-semibold;
        color: $text-primary;
        margin-bottom: $spacing-md;
        padding-bottom: $spacing-sm;
        border-bottom: 2px solid $primary-color;
      }
      
      .detail-info-grid {
        display: grid;
        grid-template-columns: repeat(2, 1fr);
        gap: $spacing-md;
        
        .info-item {
          display: flex;
          align-items: center;
          gap: $spacing-sm;
          
          .label {
            font-size: $font-sm;
            color: $text-secondary;
            font-weight: $font-medium;
            min-width: 80px;
          }
          
          .value {
            font-size: $font-sm;
            color: $text-primary;
          }
          
          .el-progress {
            flex: 1;
          }
        }
      }
      
      .section-content {
        font-size: $font-base;
        color: $text-secondary;
        line-height: 1.8;
        white-space: pre-wrap;
      }
    }
  }
  
  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: $spacing-sm;
  }
}
</style>