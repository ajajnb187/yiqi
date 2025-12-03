<template>
  <div class="notice-page">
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
            <div class="header-icon">
              <el-icon><Bell /></el-icon>
            </div>
            <div>
              <h1>通知公告</h1>
              <p>及时了解平台最新动态和重要公告</p>
            </div>
          </div>
          <div class="header-right"></div>
        </div>
      </div>
    </header>

    <div class="page-content">
      <div class="container">
        <div class="content-layout">
          <!-- 左侧通知列表 -->
          <main class="notice-main">
            <!-- 分类标签 -->
            <div class="notice-tabs">
              <div
                v-for="type in noticeTypes"
                :key="type.value"
                class="notice-tab"
                :class="{ active: selectedType === type.value }"
                @click="selectedType = type.value"
              >
                <el-icon :component="type.icon" />
                <span>{{ type.label }}</span>
                <el-badge v-if="type.count" :value="type.count" />
              </div>
            </div>

            <!-- 通知列表 -->
            <div class="notice-list" v-loading="loading">
              <div
                v-for="notice in noticeList"
                :key="notice.id"
                class="notice-item"
                :class="{ unread: !notice.isRead, selected: selectedNotice?.id === notice.id }"
                @click="selectNotice(notice)"
              >
                <div class="notice-icon" :class="getNoticeIconClass(notice.noticeType)">
                  <el-icon :component="getNoticeIcon(notice.noticeType)" />
                </div>
                <div class="notice-content">
                  <div class="notice-header">
                    <h3 class="notice-title">{{ notice.title }}</h3>
                    <div class="notice-badges">
                      <el-tag
                        v-if="notice.priority === 'HIGH'"
                        type="danger"
                        size="small"
                        effect="dark"
                      >
                        重要
                      </el-tag>
                      <el-tag
                        :type="getNoticeType(notice.noticeType)"
                        size="small"
                      >
                        {{ getNoticeTypeText(notice.noticeType) }}
                      </el-tag>
                    </div>
                  </div>
                  <p class="notice-summary">{{ notice.summary }}</p>
                  <div class="notice-meta">
                    <span class="notice-date">{{ formatDate(notice.publishTime) }}</span>
                    <span class="notice-publisher">发布者：{{ notice.publisher }}</span>
                  </div>
                </div>
                <div class="notice-arrow">
                  <el-icon><ArrowRight /></el-icon>
                </div>
              </div>

              <!-- 空状态 -->
              <el-empty
                v-if="!loading && noticeList.length === 0"
                description="暂无通知"
                :image-size="160"
              />
            </div>

            <!-- 分页 -->
            <div class="pagination-wrapper" v-if="noticeList.length > 0">
              <el-pagination
                v-model:current-page="pagination.current"
                v-model:page-size="pagination.size"
                :total="pagination.total"
                layout="prev, pager, next"
                @current-change="loadNotices"
              />
            </div>
          </main>

          <!-- 右侧通知详情 -->
          <aside class="notice-detail" v-if="selectedNotice">
            <div class="detail-header">
              <div>
                <el-tag :type="getNoticeType(selectedNotice.noticeType)">
                  {{ getNoticeTypeText(selectedNotice.noticeType) }}
                </el-tag>
                <el-tag v-if="selectedNotice.priority === 'HIGH'" type="danger" effect="dark">
                  重要
                </el-tag>
              </div>
              <el-button :icon="Close" circle @click="selectedNotice = null" />
            </div>

            <div class="detail-content">
              <h2 class="detail-title">{{ selectedNotice.title }}</h2>
              
              <div class="detail-meta">
                <div class="meta-item">
                  <el-icon><User /></el-icon>
                  <span>{{ selectedNotice.publisher }}</span>
                </div>
                <div class="meta-item">
                  <el-icon><Clock /></el-icon>
                  <span>{{ formatDateTime(selectedNotice.publishTime) }}</span>
                </div>
                <div class="meta-item">
                  <el-icon><View /></el-icon>
                  <span>{{ selectedNotice.viewCount }} 次浏览</span>
                </div>
              </div>

              <div class="detail-body" v-html="selectedNotice.content"></div>

              <div class="detail-attachments" v-if="selectedNotice.attachments && selectedNotice.attachments.length">
                <h4>附件下载</h4>
                <div class="attachment-list">
                  <div
                    v-for="(file, index) in selectedNotice.attachments"
                    :key="index"
                    class="attachment-item"
                    @click="downloadFile(file)"
                  >
                    <el-icon><Document /></el-icon>
                    <span>{{ file.name }}</span>
                    <el-icon class="download-icon"><Download /></el-icon>
                  </div>
                </div>
              </div>

              <div class="detail-actions">
                <el-button :icon="Star">收藏</el-button>
                <el-button :icon="Share">分享</el-button>
                <el-button :icon="Printer">打印</el-button>
              </div>
            </div>
          </aside>

          <!-- 右侧空状态 -->
          <aside class="notice-detail empty-state" v-else>
            <el-empty description="请选择一条通知查看详情" :image-size="200" />
          </aside>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import {
  Bell, ArrowRight, Close, User, Clock, View, Document, Download,
  Star, Share, Printer, Notification, ChatDotSquare, Tools, WarningFilled, ArrowLeft
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getNoticeList, markAsRead } from '@/api/notice'
import dayjs from 'dayjs'

const loading = ref(false)
const selectedType = ref('all')
const noticeList = ref([])
const selectedNotice = ref(null)

const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

const noticeTypes = [
  { value: 'all', label: '全部通知', icon: Bell, count: 0 },
  { value: 'SYSTEM', label: '系统公告', icon: Notification, count: 3 },
  { value: 'EQUIPMENT', label: '设备通知', icon: Tools, count: 5 },
  { value: 'TRAINING', label: '培训通知', icon: ChatDotSquare, count: 2 },
  { value: 'IMPORTANT', label: '重要公告', icon: WarningFilled, count: 1 }
]

onMounted(() => {
  loadNotices()
})

// 监听类型变化
watch(selectedType, () => {
  pagination.value.current = 1
  loadNotices()
})

const loadNotices = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.value.current,
      size: pagination.value.size,
      noticeType: selectedType.value === 'all' ? null : selectedType.value
    }
    const res = await getNoticeList(params)
    if (res.data && res.data.records) {
      noticeList.value = res.data.records
      pagination.value.total = res.data.total
    }
  } catch (error) {
    console.error('加载通知失败:', error)
    ElMessage.error('加载通知失败')
  } finally {
    loading.value = false
  }
}

const selectNotice = async (notice) => {
  selectedNotice.value = notice
  
  // 标记为已读
  if (!notice.isRead) {
    try {
      await markAsRead(notice.id)
      notice.isRead = true
    } catch (error) {
      console.error('标记已读失败:', error)
    }
  }
}

const downloadFile = (file) => {
  ElMessage.success('正在下载：' + file.name)
}

const getNoticeIcon = (type) => {
  const iconMap = {
    'SYSTEM': Notification,
    'EQUIPMENT': Tools,
    'TRAINING': ChatDotSquare,
    'IMPORTANT': WarningFilled
  }
  return iconMap[type] || Bell
}

const getNoticeIconClass = (type) => {
  return type ? type.toLowerCase() : ''
}

const getNoticeType = (type) => {
  const typeMap = {
    'SYSTEM': 'primary',
    'EQUIPMENT': 'success',
    'TRAINING': 'warning',
    'IMPORTANT': 'danger'
  }
  return typeMap[type] || 'info'
}

const getNoticeTypeText = (type) => {
  const typeTextMap = {
    'SYSTEM': '系统公告',
    'EQUIPMENT': '设备通知',
    'TRAINING': '培训通知',
    'IMPORTANT': '重要公告'
  }
  return typeTextMap[type] || '通知'
}

const formatDate = (date) => {
  if (!date) return '-'
  const now = dayjs()
  const target = dayjs(date)
  const diffDays = now.diff(target, 'day')
  
  if (diffDays === 0) return '今天 ' + target.format('HH:mm')
  if (diffDays === 1) return '昨天 ' + target.format('HH:mm')
  if (diffDays < 7) return diffDays + '天前'
  return target.format('MM-DD HH:mm')
}

const formatDateTime = (date) => {
  return date ? dayjs(date).format('YYYY年MM月DD日 HH:mm') : '-'
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.notice-page {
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
      @include flex-vertical-center;
      gap: $spacing-lg;
      flex: 1;
      justify-content: center;
    }
    
    .header-right {
      width: 100px;
    }
    
    .header-icon {
      width: 56px;
      height: 56px;
      @include flex-center;
      @include gradient-primary;
      border-radius: $radius-lg;
      color: $white;
      font-size: 28px;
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

.content-layout {
  display: grid;
  grid-template-columns: 1fr 500px;
  gap: $spacing-lg;
  
  @include responsive(md) {
    grid-template-columns: 1fr;
  }
}

// 通知主区域
.notice-main {
  .notice-tabs {
    @include flex-vertical-center;
    gap: $spacing-sm;
    margin-bottom: $spacing-lg;
    flex-wrap: wrap;
    
    .notice-tab {
      @include flex-vertical-center;
      gap: $spacing-sm;
      padding: $spacing-sm $spacing-lg;
      background: $white;
      border-radius: $radius-full;
      cursor: pointer;
      transition: all $transition-base;
      position: relative;
      
      span {
        font-size: $font-sm;
        color: $text-secondary;
      }
      
      &:hover {
        background: rgba(26, 86, 219, 0.1);
        color: $primary-color;
        
        span {
          color: $primary-color;
        }
      }
      
      &.active {
        @include gradient-primary;
        color: $white;
        box-shadow: 0 4px 12px rgba(26, 86, 219, 0.3);
        
        span {
          color: $white;
        }
        
        :deep(.el-badge__content) {
          background: $white;
          color: $primary-color;
        }
      }
    }
  }
  
  .notice-list {
    min-height: 400px;
    
    .notice-item {
      @include flex-vertical-center;
      gap: $spacing-md;
      padding: $spacing-lg;
      background: $white;
      border-radius: $radius-lg;
      margin-bottom: $spacing-md;
      cursor: pointer;
      transition: all $transition-base;
      position: relative;
      
      &::before {
        content: '';
        position: absolute;
        left: 0;
        top: 0;
        bottom: 0;
        width: 4px;
        background: transparent;
        border-radius: $radius-lg 0 0 $radius-lg;
        transition: all $transition-base;
      }
      
      &.unread {
        background: rgba(26, 86, 219, 0.05);
        
        &::before {
          background: $primary-color;
        }
        
        .notice-title {
          font-weight: $font-bold;
        }
      }
      
      &.selected,
      &:hover {
        box-shadow: $shadow-lg;
        transform: translateX(4px);
      }
      
      .notice-icon {
        width: 48px;
        height: 48px;
        @include flex-center;
        border-radius: $radius-md;
        font-size: 24px;
        flex-shrink: 0;
        
        &.system {
          background: rgba(59, 130, 246, 0.1);
          color: $info-color;
        }
        
        &.equipment {
          background: rgba(16, 185, 129, 0.1);
          color: $success-color;
        }
        
        &.training {
          background: rgba(251, 191, 36, 0.1);
          color: $warning-color;
        }
        
        &.important {
          background: rgba(239, 68, 68, 0.1);
          color: $danger-color;
        }
      }
      
      .notice-content {
        flex: 1;
        min-width: 0;
        
        .notice-header {
          @include flex-between;
          margin-bottom: $spacing-sm;
          
          .notice-title {
            flex: 1;
            font-size: $font-base;
            color: $text-primary;
            @include text-ellipsis;
          }
          
          .notice-badges {
            @include flex-vertical-center;
            gap: $spacing-sm;
          }
        }
        
        .notice-summary {
          font-size: $font-sm;
          color: $text-secondary;
          margin-bottom: $spacing-sm;
          @include text-ellipsis-multi(2);
        }
        
        .notice-meta {
          @include flex-vertical-center;
          gap: $spacing-lg;
          font-size: $font-xs;
          color: $text-tertiary;
        }
      }
      
      .notice-arrow {
        color: $text-tertiary;
        transition: all $transition-base;
      }
      
      &:hover .notice-arrow {
        color: $primary-color;
        transform: translateX(4px);
      }
    }
  }
}

// 通知详情
.notice-detail {
  background: $white;
  border-radius: $radius-xl;
  overflow: hidden;
  position: sticky;
  top: $spacing-lg;
  max-height: calc(100vh - #{$spacing-2xl});
  display: flex;
  flex-direction: column;
  
  &.empty-state {
    @include flex-center;
    min-height: 500px;
  }
  
  .detail-header {
    @include flex-between;
    padding: $spacing-lg;
    border-bottom: 1px solid $gray-200;
    
    > div {
      @include flex-vertical-center;
      gap: $spacing-sm;
    }
  }
  
  .detail-content {
    flex: 1;
    overflow-y: auto;
    padding: $spacing-xl;
    
    .detail-title {
      font-size: 24px;
      font-weight: $font-bold;
      color: $text-primary;
      margin-bottom: $spacing-lg;
      line-height: 1.4;
    }
    
    .detail-meta {
      @include flex-vertical-center;
      gap: $spacing-xl;
      padding: $spacing-md;
      background: $gray-50;
      border-radius: $radius-md;
      margin-bottom: $spacing-xl;
      
      .meta-item {
        @include flex-vertical-center;
        gap: $spacing-sm;
        font-size: $font-sm;
        color: $text-secondary;
      }
    }
    
    .detail-body {
      font-size: $font-base;
      color: $text-secondary;
      line-height: 1.8;
      margin-bottom: $spacing-xl;
      
      :deep(p) {
        margin-bottom: $spacing-md;
      }
      
      :deep(img) {
        max-width: 100%;
        border-radius: $radius-md;
        margin: $spacing-md 0;
      }
    }
    
    .detail-attachments {
      margin-bottom: $spacing-xl;
      
      h4 {
        font-size: $font-base;
        font-weight: $font-semibold;
        color: $text-primary;
        margin-bottom: $spacing-md;
      }
      
      .attachment-list {
        .attachment-item {
          @include flex-vertical-center;
          gap: $spacing-sm;
          padding: $spacing-md;
          background: $gray-50;
          border-radius: $radius-md;
          margin-bottom: $spacing-sm;
          cursor: pointer;
          transition: all $transition-base;
          
          &:hover {
            background: $gray-100;
            
            .download-icon {
              color: $primary-color;
            }
          }
          
          span {
            flex: 1;
            font-size: $font-sm;
            color: $text-secondary;
          }
          
          .download-icon {
            color: $text-tertiary;
            transition: color $transition-base;
          }
        }
      }
    }
    
    .detail-actions {
      @include flex-center;
      gap: $spacing-md;
      padding-top: $spacing-lg;
      border-top: 1px solid $gray-200;
    }
  }
}

// 分页
.pagination-wrapper {
  margin-top: $spacing-lg;
  @include flex-center;
}
</style>