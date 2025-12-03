<template>
  <div class="equipment-page">
    <!-- 顶部导航 -->
    <header class="page-header">
      <div class="container">
        <div class="header-left">
          <router-link to="/home" class="back-link">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回首页</span>
          </router-link>
        </div>
        <div class="header-center">
          <h1>设备中心</h1>
          <p>探索高端科研仪器设备</p>
        </div>
        <div class="header-right">
          <el-button :icon="List" :type="viewMode === 'list' ? 'primary' : ''" @click="viewMode = 'list'" circle />
          <el-button :icon="Grid" :type="viewMode === 'grid' ? 'primary' : ''" @click="viewMode = 'grid'" circle />
        </div>
      </div>
    </header>

    <div class="page-content">
      <div class="container">
        <div class="content-layout">
          <!-- 左侧筛选面板 -->
          <aside class="filter-panel">
            <div class="filter-section">
              <div class="section-header">
                <h3>设备分类</h3>
                <el-button text @click="resetFilters">重置</el-button>
              </div>
              <div class="category-tree">
                <div
                  v-for="category in categories"
                  :key="category.id"
                  class="category-item"
                  :class="{ active: filterForm.categoryId === category.id }"
                  @click="selectCategory(category.id)"
                >
                  <el-icon><Box /></el-icon>
                  <span>{{ category.categoryName }}</span>
                </div>
              </div>
            </div>

            <div class="filter-section">
              <div class="section-header">
                <h3>设备状态</h3>
              </div>
              <div class="filter-options">
                <div
                  v-for="status in statusOptions"
                  :key="status.value"
                  class="filter-option"
                  :class="{ active: filterForm.status === status.value }"
                  @click="selectStatus(status.value)"
                >
                  <div class="option-badge" :style="{ background: status.color }"></div>
                  <span>{{ status.label }}</span>
                </div>
              </div>
            </div>

            <div class="filter-section">
              <div class="section-header">
                <h3>所属学院</h3>
              </div>
              <el-select
                v-model="filterForm.college"
                placeholder="选择学院"
                clearable
                size="large"
                @change="handleSearch"
              >
                <el-option
                  v-for="college in colleges"
                  :key="college"
                  :label="college"
                  :value="college"
                />
              </el-select>
            </div>
          </aside>

          <!-- 右侧设备列表 -->
          <main class="equipment-main">
            <!-- 搜索栏 -->
            <div class="search-bar">
              <el-input
                v-model="searchKeyword"
                placeholder="搜索设备名称、型号、厂家、功能..."
                size="large"
                clearable
                @keyup.enter="handleSearch"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
                <template #append>
                  <el-button :icon="Search" @click="handleSearch">搜索</el-button>
                </template>
              </el-input>
            </div>

            <!-- 结果统计 -->
            <div class="result-header">
              <div class="result-info">
                <span class="result-count">找到 <strong>{{ pagination.total }}</strong> 个设备</span>
                <span class="result-tips" v-if="hasActiveFilters">已应用筛选条件</span>
              </div>
              <el-select
                v-model="sortBy"
                size="default"
                style="width: 160px"
                @change="handleSearch"
              >
                <el-option label="最新入网" value="latest" />
                <el-option label="最受欢迎" value="popular" />
                <el-option label="预约最多" value="reservation" />
              </el-select>
            </div>

            <!-- 设备列表 -->
            <div v-loading="loading" class="equipment-list" :class="viewMode">
              <!-- 网格视图 -->
              <template v-if="viewMode === 'grid'">
                <div
                  v-for="equipment in equipmentList"
                  :key="equipment.id"
                  class="equipment-card-grid"
                  @click="goToDetail(equipment.id)"
                >
                  <div class="card-image">
                    <img :src="getEquipmentImage(equipment)" :alt="equipment.equipmentName">
                    <div class="image-overlay">
                      <el-icon><View /></el-icon>
                      <span>查看详情</span>
                    </div>
                  </div>
                  <div class="card-body">
                    <div class="card-tags">
                      <el-tag :type="getStatusType(equipment.status)" size="small">
                        {{ getStatusText(equipment.status) }}
                      </el-tag>
                    </div>
                    <h3 class="card-title">{{ equipment.equipmentName }}</h3>
                    <p class="card-model">{{ equipment.model }}</p>
                    <div class="card-info">
                      <span class="info-item">
                        <el-icon><OfficeBuilding /></el-icon>
                        {{ equipment.college }}
                      </span>
                      <span class="info-item">
                        <el-icon><Location /></el-icon>
                        {{ equipment.location }}
                      </span>
                    </div>
                    <div class="card-footer">
                      <div class="card-stats">
                        <span><el-icon><View /></el-icon> {{ equipment.viewCount }}</span>
                        <span><el-icon><Calendar /></el-icon> {{ equipment.reservationCount }}</span>
                      </div>
                      <el-button type="primary" size="small" :icon="ArrowRight" circle />
                    </div>
                  </div>
                </div>
              </template>

              <!-- 列表视图 -->
              <template v-else>
                <div
                  v-for="equipment in equipmentList"
                  :key="equipment.id"
                  class="equipment-card-list"
                  @click="goToDetail(equipment.id)"
                >
                  <div class="card-image">
                    <img :src="getEquipmentImage(equipment)" :alt="equipment.equipmentName">
                  </div>
                  <div class="card-body">
                    <div class="card-header">
                      <h3 class="card-title">{{ equipment.equipmentName }}</h3>
                      <el-tag :type="getStatusType(equipment.status)" size="small">
                        {{ getStatusText(equipment.status) }}
                      </el-tag>
                    </div>
                    <div class="card-details">
                      <div class="detail-item">
                        <span class="label">型号：</span>
                        <span class="value">{{ equipment.model }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="label">厂家：</span>
                        <span class="value">{{ equipment.manufacturer }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="label">地点：</span>
                        <span class="value">{{ equipment.location }}</span>
                      </div>
                      <div class="detail-item">
                        <span class="label">学院：</span>
                        <span class="value">{{ equipment.college }}</span>
                      </div>
                    </div>
                    <div class="card-specs" v-if="equipment.specifications">
                      <p>{{ getSpecPreview(equipment.specifications) }}</p>
                    </div>
                  </div>
                  <div class="card-actions">
                    <div class="card-stats">
                      <div class="stat-item">
                        <el-icon><View /></el-icon>
                        <span>{{ equipment.viewCount }}</span>
                      </div>
                      <div class="stat-item">
                        <el-icon><Calendar /></el-icon>
                        <span>{{ equipment.reservationCount }}</span>
                      </div>
                    </div>
                    <el-button type="primary" :icon="ArrowRight">查看详情</el-button>
                  </div>
                </div>
              </template>

              <!-- 空状态 -->
              <el-empty
                v-if="!loading && equipmentList.length === 0"
                description="没有找到符合条件的设备"
                :image-size="160"
              >
                <el-button type="primary" @click="resetFilters">清除筛选条件</el-button>
              </el-empty>
            </div>

            <!-- 分页 -->
            <div class="pagination-wrapper" v-if="equipmentList.length > 0">
              <el-pagination
                v-model:current-page="pagination.current"
                v-model:page-size="pagination.size"
                :total="pagination.total"
                :page-sizes="[12, 24, 48, 96]"
                layout="total, sizes, prev, pager, next, jumper"
                @current-change="handlePageChange"
                @size-change="handleSizeChange"
              />
            </div>
          </main>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Search, ArrowLeft, ArrowRight, List, Grid, Box, View, Location,
  Calendar, OfficeBuilding
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getEquipmentPage } from '@/api/equipment'
import { getTopCategories } from '@/api/category'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const viewMode = ref('grid')
const searchKeyword = ref(route.query.keyword || '')
const sortBy = ref('latest')

const categories = ref([])
const equipmentList = ref([])
const filterForm = ref({
  categoryId: route.query.categoryId ? Number(route.query.categoryId) : null,
  status: null,
  college: null
})

const pagination = ref({
  current: 1,
  size: 12,
  total: 0
})

const statusOptions = [
  { label: '全部', value: null, color: 'transparent' },
  { label: '可用', value: 'AVAILABLE', color: '#10b981' },
  { label: '使用中', value: 'IN_USE', color: '#f59e0b' },
  { label: '维护中', value: 'MAINTENANCE', color: '#6b7280' }
]

const colleges = [
  '机械工程学院',
  '电气工程学院',
  '化学化工学院',
  '物理科学与工程技术学院',
  '生命科学与技术学院',
  '资源环境与材料学院'
]

const hasActiveFilters = computed(() => {
  return filterForm.value.categoryId || filterForm.value.status || filterForm.value.college || searchKeyword.value
})

onMounted(() => {
  loadCategories()
  loadEquipments()
})

const loadCategories = async () => {
  try {
    const res = await getTopCategories()
    categories.value = res.data
  } catch (error) {
    console.error('加载分类失败:', error)
  }
}

const loadEquipments = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.value.current,
      size: pagination.value.size,
      keyword: searchKeyword.value,
      categoryId: filterForm.value.categoryId,
      status: filterForm.value.status,
      college: filterForm.value.college
    }
    const res = await getEquipmentPage(params)
    equipmentList.value = res.data.records
    pagination.value.total = res.data.total
  } catch (error) {
    console.error('加载设备失败:', error)
  } finally {
    loading.value = false
  }
}

const selectCategory = (categoryId) => {
  filterForm.value.categoryId = filterForm.value.categoryId === categoryId ? null : categoryId
  handleSearch()
}

const selectStatus = (status) => {
  filterForm.value.status = filterForm.value.status === status ? null : status
  handleSearch()
}

const resetFilters = () => {
  searchKeyword.value = ''
  filterForm.value = {
    categoryId: null,
    status: null,
    college: null
  }
  handleSearch()
}

const handleSearch = () => {
  pagination.value.current = 1
  loadEquipments()
}

const handlePageChange = () => {
  loadEquipments()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleSizeChange = () => {
  pagination.value.current = 1
  loadEquipments()
}

const goToDetail = (id) => {
  router.push(`/equipment/${id}`)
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

// 处理图片URL（图片在前端public目录，直接返回路径）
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

const getSpecPreview = (spec) => {
  if (!spec) return ''
  return spec.length > 120 ? spec.substring(0, 120) + '...' : spec
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.equipment-page {
  min-height: 100vh;
  background: $bg-secondary;
}

// 页面头部
.page-header {
  background: $white;
  border-bottom: 1px solid $gray-200;
  padding: $spacing-xl 0;
  
  .container {
    @include container;
    @include flex-between;
  }
  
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
  
  .header-right {
    @include flex-vertical-center;
    gap: $spacing-sm;
  }
}

// 页面内容
.page-content {
  padding: $spacing-xl 0;
}

.content-layout {
  @include container;
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: $spacing-xl;
  
  @include responsive(md) {
    grid-template-columns: 1fr;
  }
}

// 筛选面板
.filter-panel {
  .filter-section {
    background: $white;
    border-radius: $radius-lg;
    padding: $spacing-lg;
    margin-bottom: $spacing-md;
    
    .section-header {
      @include flex-between;
      margin-bottom: $spacing-md;
      
      h3 {
        font-size: $font-base;
        font-weight: $font-semibold;
        color: $text-primary;
      }
    }
    
    .category-tree {
      .category-item {
        @include flex-vertical-center;
        gap: $spacing-sm;
        padding: $spacing-sm $spacing-md;
        border-radius: $radius-md;
        cursor: pointer;
        transition: all $transition-base;
        margin-bottom: 4px;
        
        &:hover {
          background: $gray-50;
        }
        
        &.active {
          background: rgba(26, 86, 219, 0.1);
          color: $primary-color;
          font-weight: $font-medium;
        }
        
        span {
          font-size: $font-sm;
        }
      }
    }
    
    .filter-options {
      .filter-option {
        @include flex-vertical-center;
        gap: $spacing-sm;
        padding: $spacing-sm;
        border-radius: $radius-md;
        cursor: pointer;
        transition: all $transition-base;
        margin-bottom: 4px;
        
        .option-badge {
          width: 12px;
          height: 12px;
          border-radius: 50%;
          border: 2px solid $gray-300;
        }
        
        &:hover {
          background: $gray-50;
        }
        
        &.active {
          background: rgba(26, 86, 219, 0.1);
          color: $primary-color;
          font-weight: $font-medium;
          
          .option-badge {
            border-color: $primary-color;
          }
        }
        
        span {
          font-size: $font-sm;
        }
      }
    }
  }
  
  @include responsive(md) {
    display: none;
  }
}

// 主内容区
.equipment-main {
  .search-bar {
    margin-bottom: $spacing-lg;
    
    :deep(.el-input__wrapper) {
      box-shadow: $shadow-md;
    }
  }
  
  .result-header {
    @include flex-between;
    margin-bottom: $spacing-lg;
    padding: $spacing-md $spacing-lg;
    background: $white;
    border-radius: $radius-lg;
    
    .result-info {
      @include flex-vertical-center;
      gap: $spacing-md;
      
      .result-count {
        font-size: $font-sm;
        color: $text-secondary;
        
        strong {
          color: $primary-color;
          font-size: $font-lg;
          margin: 0 4px;
        }
      }
      
      .result-tips {
        font-size: $font-xs;
        color: $text-tertiary;
        padding: 4px 12px;
        background: rgba(26, 86, 219, 0.1);
        border-radius: $radius-full;
      }
    }
  }
}

// 设备列表
.equipment-list {
  min-height: 500px;
  
  // 网格视图
  &.grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: $spacing-lg;
  }
  
  // 列表视图
  &.list {
    display: flex;
    flex-direction: column;
    gap: $spacing-md;
  }
}

// 网格卡片
.equipment-card-grid {
  @include card-base;
  overflow: hidden;
  cursor: pointer;
  transition: all $transition-base;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: $shadow-xl;
    
    .card-image {
      img {
        transform: scale(1.05);
      }
      
      .image-overlay {
        opacity: 1;
      }
    }
  }
  
  .card-image {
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
    
    .image-overlay {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      @include flex-center;
      flex-direction: column;
      gap: $spacing-sm;
      background: rgba(0, 0, 0, 0.6);
      color: $white;
      opacity: 0;
      transition: opacity $transition-base;
      
      span {
        font-size: $font-sm;
        font-weight: $font-medium;
      }
    }
  }
  
  .card-body {
    padding: $spacing-lg;
    
    .card-tags {
      margin-bottom: $spacing-sm;
    }
    
    .card-title {
      font-size: $font-lg;
      font-weight: $font-semibold;
      color: $text-primary;
      margin-bottom: $spacing-sm;
      @include text-ellipsis;
    }
    
    .card-model {
      font-size: $font-sm;
      color: $text-secondary;
      margin-bottom: $spacing-md;
      @include text-ellipsis;
    }
    
    .card-info {
      margin-bottom: $spacing-md;
      
      .info-item {
        @include flex-vertical-center;
        gap: 4px;
        font-size: $font-xs;
        color: $text-tertiary;
        margin-bottom: 4px;
        @include text-ellipsis;
      }
    }
    
    .card-footer {
      @include flex-between;
      padding-top: $spacing-md;
      border-top: 1px solid $gray-200;
      
      .card-stats {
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
  }
}

// 列表卡片
.equipment-card-list {
  @include card-base;
  @include flex-vertical-center;
  gap: $spacing-lg;
  padding: $spacing-lg;
  cursor: pointer;
  transition: all $transition-base;
  
  &:hover {
    box-shadow: $shadow-lg;
    
    .card-image img {
      transform: scale(1.05);
    }
  }
  
  .card-image {
    width: 200px;
    height: 150px;
    flex-shrink: 0;
    border-radius: $radius-md;
    overflow: hidden;
    background: $gray-100;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform $transition-slow;
    }
  }
  
  .card-body {
    flex: 1;
    min-width: 0;
    
    .card-header {
      @include flex-between;
      margin-bottom: $spacing-sm;
      
      .card-title {
        font-size: $font-xl;
        font-weight: $font-semibold;
        color: $text-primary;
      }
    }
    
    .card-details {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: $spacing-sm;
      margin-bottom: $spacing-sm;
      
      .detail-item {
        font-size: $font-sm;
        
        .label {
          color: $text-tertiary;
        }
        
        .value {
          color: $text-secondary;
        }
      }
    }
    
    .card-specs {
      p {
        font-size: $font-sm;
        color: $text-tertiary;
        line-height: 1.6;
        @include text-ellipsis-multi(2);
      }
    }
  }
  
  .card-actions {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: $spacing-md;
    
    .card-stats {
      @include flex-vertical-center;
      gap: $spacing-md;
      
      .stat-item {
        @include flex-center;
        flex-direction: column;
        gap: 4px;
        font-size: $font-xs;
        color: $text-tertiary;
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