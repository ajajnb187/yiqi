<template>
  <div class="equipment-detail-page" v-loading="loading">
    <!-- 顶部导航 -->
    <header class="page-header">
      <div class="container">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: '/equipment' }">设备中心</el-breadcrumb-item>
          <el-breadcrumb-item>{{ equipment.equipmentName }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </header>

    <div class="page-content" v-if="equipment.id">
      <div class="container">
        <!-- 设备概览 -->
        <div class="equipment-overview">
          <!-- 左侧图片展示 -->
          <div class="image-section">
            <div class="main-image">
              <img :src="currentImage" :alt="equipment.equipmentName">
              <div class="image-actions">
                <el-button :icon="ZoomIn" circle @click="handlePreviewImage" title="查看大图" />
                <el-button :icon="favorite ? StarFilled : Star" circle @click="toggleFavorite" :title="favorite ? '取消收藏' : '收藏设备'" :class="{ 'is-favorite': favorite }" />
              </div>
            </div>
            <div class="image-thumbnails" v-if="imageList.length > 1">
              <div
                v-for="(img, index) in imageList"
                :key="index"
                class="thumbnail"
                :class="{ active: currentImageIndex === index }"
                @click="currentImageIndex = index"
              >
                <img :src="img" :alt="`设备图片${index + 1}`">
              </div>
            </div>
          </div>

          <!-- 右侧信息 -->
          <div class="info-section">
            <div class="equipment-header">
              <el-tag :type="getStatusType(equipment.status)" size="large">
                {{ getStatusText(equipment.status) }}
              </el-tag>
              <h1 class="equipment-title">{{ equipment.equipmentName }}</h1>
              <p class="equipment-subtitle">{{ equipment.model }}</p>
            </div>

            <div class="equipment-stats">
              <div class="stat-item">
                <div class="stat-value">{{ equipment.viewCount || 0 }}</div>
                <div class="stat-label">浏览次数</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ equipment.reservationCount || 0 }}</div>
                <div class="stat-label">预约次数</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ equipment.rating || '5.0' }}</div>
                <div class="stat-label">用户评分</div>
              </div>
            </div>

            <div class="equipment-quick-info">
              <div class="info-row">
                <span class="label">所属学院</span>
                <span class="value">{{ equipment.college }}</span>
              </div>
              <div class="info-row">
                <span class="label">设备地点</span>
                <span class="value">{{ equipment.location }}</span>
              </div>
              <div class="info-row">
                <span class="label">联系人</span>
                <span class="value">{{ equipment.contactPerson }}</span>
              </div>
              <div class="info-row">
                <span class="label">联系电话</span>
                <span class="value">{{ equipment.contactPhone }}</span>
              </div>
            </div>

            <!-- 收费标准 -->
            <div class="fee-card" v-if="feeList.length > 0">
              <div class="fee-card-header">
                <el-icon><Coin /></el-icon>
                <span>使用费用</span>
              </div>
              <div class="fee-card-content">
                <div 
                  class="fee-item" 
                  v-for="fee in feeList" 
                  :key="fee.id"
                  :class="{ 'current-user': fee.isCurrent }"
                >
                  <div class="fee-type">
                    {{ fee.userType === 'INTERNAL' ? '校内用户' : '校外用户' }}
                    <el-tag v-if="fee.isCurrent" size="small" type="primary">适用</el-tag>
                  </div>
                  <div class="fee-price">¥{{ fee.unitPrice }}<span class="fee-unit">/{{ fee.unit }}</span></div>
                </div>
              </div>
            </div>
            <div class="fee-card free" v-else>
              <div class="fee-card-header">
                <el-icon><Coin /></el-icon>
                <span>使用费用</span>
              </div>
              <div class="fee-card-content">
                <div class="fee-free">免费使用</div>
              </div>
            </div>

            <div class="action-buttons">
              <el-button
                type="primary"
                size="large"
                :icon="Calendar"
                @click="showReservationDialog = true"
                :disabled="equipment.status !== 'AVAILABLE'"
              >
                立即预约
              </el-button>
              <el-button size="large" :icon="ChatLineSquare" @click="showChatDialog = true">在线咨询</el-button>
              <el-button size="large" :icon="Share" @click="handleShare">分享设备</el-button>
            </div>
          </div>
        </div>

        <!-- 详细信息标签页 -->
        <div class="detail-tabs">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="设备详情" name="detail">
              <div class="tab-content">
                <div class="detail-section">
                  <h3><el-icon><Document /></el-icon> 设备简介</h3>
                  <p class="description">{{ equipment.description }}</p>
                </div>

                <div class="detail-section">
                  <h3><el-icon><Cpu /></el-icon> 技术规格</h3>
                  <div class="specs-grid">
                    <div class="spec-item" v-for="(spec, index) in equipmentSpecs" :key="index">
                      <span class="spec-label">{{ spec.label }}</span>
                      <span class="spec-value">{{ spec.value }}</span>
                    </div>
                  </div>
                </div>

                <div class="detail-section" v-if="equipment.features">
                  <h3><el-icon><Star /></el-icon> 主要功能</h3>
                  <ul class="features-list">
                    <li v-for="(feature, index) in features" :key="index">{{ feature }}</li>
                  </ul>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="使用说明" name="usage">
              <div class="tab-content">
                <div class="usage-content">
                  <div class="usage-section">
                    <h4>操作流程</h4>
                    <el-steps direction="vertical" :active="4" finish-status="success">
                      <el-step title="提前预约" description="在线预约使用时间"></el-step>
                      <el-step title="培训考核" description="参加设备使用培训并通过考核"></el-step>
                      <el-step title="到场使用" description="按预约时间到达实验室"></el-step>
                      <el-step title="规范操作" description="严格按照操作规程使用设备"></el-step>
                    </el-steps>
                  </div>
                  <div class="usage-section">
                    <h4>注意事项</h4>
                    <ul class="notice-list">
                      <li>使用前必须经过专业培训并获得操作资格</li>
                      <li>严格按照设备操作规程进行操作</li>
                      <li>如遇设备故障请立即停止使用并报告管理员</li>
                      <li>使用完毕后请及时清理设备和实验台面</li>
                      <li>禁止未经许可将设备用于商业用途</li>
                    </ul>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="预约信息" name="reservation">
              <div class="tab-content">
                <div class="reservation-calendar">
                  <h4>本周预约情况</h4>
                  <el-calendar>
                    <template #date-cell="{ data }">
                      <div class="calendar-day">
                        <p>{{ data.day.split('-').slice(2).join('') }}</p>
                        <span class="dot" v-if="Math.random() > 0.5"></span>
                      </div>
                    </template>
                  </el-calendar>
                </div>
                <div class="reservation-rules">
                  <h4>预约规则</h4>
                  <div class="rule-item">
                    <el-icon><Clock /></el-icon>
                    <span>可提前7天预约</span>
                  </div>
                  <div class="rule-item">
                    <el-icon><Timer /></el-icon>
                    <span>每次预约时长：{{ equipment.reservationDuration || '2小时' }}</span>
                  </div>
                  <div v-if="feeList.length > 0">
                    <h4 style="margin-top: 20px;">收费标准</h4>
                    <div class="rule-item" v-for="fee in feeList" :key="fee.id">
                      <el-icon><Coin /></el-icon>
                      <div>
                        <div>{{ getFeeText(fee) }}</div>
                        <div v-if="fee.minChargeTime" style="font-size: 12px; color: #94a3b8; margin-top: 4px;">
                          最低计费时长：{{ fee.minChargeTime }}分钟
                        </div>
                        <div v-if="fee.description" style="font-size: 12px; color: #94a3b8; margin-top: 4px;">
                          {{ fee.description }}
                        </div>
                      </div>
                    </div>
                  </div>
                  <div class="rule-item" v-else>
                    <el-icon><Coin /></el-icon>
                    <span>使用费用：免费</span>
                  </div>
                </div>
              </div>
            </el-tab-pane>

            <el-tab-pane label="用户评价" name="reviews">
              <div class="tab-content">
                <div class="reviews-summary">
                  <div class="summary-score">
                    <div class="score-number">{{ equipment.rating || '5.0' }}</div>
                    <el-rate v-model="ratingValue" disabled show-score text-color="#ff9900" />
                    <div class="score-count">基于 {{ reviews.length }} 条评价</div>
                  </div>
                </div>
                <div class="reviews-list">
                  <div class="review-item" v-for="review in reviews" :key="review.id">
                    <div class="review-header">
                      <div class="reviewer-info">
                        <el-avatar :size="40">{{ review.userName?.charAt(0) }}</el-avatar>
                        <div>
                          <div class="reviewer-name">{{ review.userName }}</div>
                          <el-rate v-model="review.rating" disabled size="small" />
                        </div>
                      </div>
                      <div class="review-date">{{ formatDate(review.createTime) }}</div>
                    </div>
                    <div class="review-content">{{ review.content }}</div>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>

        <!-- 相关设备推荐 -->
        <div class="related-equipment">
          <h3>相关设备推荐</h3>
          <div class="equipment-grid">
            <div class="equipment-card" v-for="item in relatedEquipment" :key="item.id" @click="goToDetail(item.id)">
              <img :src="getEquipmentImage(item)" :alt="item.equipmentName">
              <div class="card-body">
                <h4>{{ item.equipmentName }}</h4>
                <p>{{ item.model }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 预约对话框 -->
    <el-dialog v-model="showReservationDialog" title="预约设备" width="600px">
      <el-form :model="reservationForm" label-width="100px">
        <el-form-item label="预约日期">
          <el-date-picker
            v-model="reservationForm.date"
            type="date"
            placeholder="选择预约日期"
            :disabled-date="disabledDate"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="使用时间">
          <el-time-picker
            v-model="reservationForm.startTime"
            placeholder="开始时间"
            format="HH:mm"
            :disabled-hours="disabledHours"
            :disabled-minutes="disabledMinutes"
            @change="calculateReservationFee"
          />
          <span style="margin: 0 10px">至</span>
          <el-time-picker
            v-model="reservationForm.endTime"
            placeholder="结束时间"
            format="HH:mm"
            :disabled-hours="disabledHours"
            :disabled-minutes="disabledMinutes"
            @change="calculateReservationFee"
          />
        </el-form-item>
        <el-form-item label="预计费用" v-if="calculatedFee > 0">
          <div class="fee-info">
            <span class="fee-amount">¥{{ calculatedFee }}</span>
            <span class="fee-note">（实际费用以审核通过后为准）</span>
          </div>
        </el-form-item>
        <el-form-item label="使用目的">
          <el-input
            v-model="reservationForm.purpose"
            type="textarea"
            :rows="3"
            placeholder="请简要说明使用目的"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReservationDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReservation">确认预约</el-button>
      </template>
    </el-dialog>

    <!-- 图片预览器 -->
    <el-image-viewer
      v-if="showImageViewer"
      :url-list="imageList"
      :initial-index="currentImageIndex"
      @close="showImageViewer = false"
      teleported
      hide-on-click-modal
    />

    <!-- 在线聊天对话框 -->
    <ChatDialog v-model="showChatDialog" :equipment-id="equipment.id" />

    <!-- 分享对话框 -->
    <el-dialog
      v-model="showShareDialog"
      title="分享设备"
      width="400px"
    >
      <div class="share-dialog">
        <div class="share-info">
          <h4>{{ equipment.equipmentName }}</h4>
          <p>{{ equipment.model }}</p>
        </div>
        <div class="share-methods">
          <el-button
            v-for="method in shareMethods"
            :key="method.name"
            :icon="method.icon"
            @click="shareToSocial(method.name)"
            class="share-btn"
          >
            {{ method.label }}
          </el-button>
        </div>
        <el-divider>或复制链接</el-divider>
        <div class="share-link">
          <el-input v-model="shareLink" readonly>
            <template #append>
              <el-button @click="copyShareLink">
                <el-icon><DocumentCopy /></el-icon>
                复制
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  Calendar, ChatLineSquare, Share, ZoomIn, Star, StarFilled, Document,
  Cpu, Clock, Timer, Coin, DocumentCopy, Link, ChatDotRound
} from '@element-plus/icons-vue'
import { ElMessage, ElImageViewer } from 'element-plus'
import { getEquipmentById } from '@/api/equipment'
import { createReservation, getOccupiedTimesByRange } from '@/api/reservation'
import { addFavorite, removeFavorite, checkFavorite } from '@/api/favorite'
import { getEquipmentFeeList, calculateFee } from '@/api/equipmentFee'
import ChatDialog from '@/components/ChatDialog.vue'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const equipment = ref({})
const activeTab = ref('detail')
const currentImageIndex = ref(0)
const favorite = ref(false)
const ratingValue = ref(5)
const showReservationDialog = ref(false)
const showImageViewer = ref(false)
const showChatDialog = ref(false)
const showShareDialog = ref(false)

const reviews = ref([])
const relatedEquipment = ref([])
const feeList = ref([])
const currentUserFee = ref(null) // 当前用户适用的收费标准
const calculatedFee = ref(0)

const reservationForm = ref({
  date: null,
  startTime: null,
  endTime: null,
  purpose: ''
})

const shareLink = ref('')
const shareMethods = ref([
  { name: 'wechat', label: '微信', icon: ChatDotRound },
  { name: 'qq', label: 'QQ', icon: ChatDotRound },
  { name: 'weibo', label: '微博', icon: Share },
  { name: 'link', label: '复制链接', icon: Link }
])

const occupiedTimes = ref([]) // 存储所有预约时间段
const occupiedTimesMap = ref({}) // 按日期分组的预约时间段

const imageList = computed(() => {
  if (equipment.value.images) {
    try {
      // 尝试作为 JSON 数组解析
      const parsed = JSON.parse(equipment.value.images)
      if (Array.isArray(parsed)) {
        // 处理数组中的每个图片URL
        return parsed.map(img => getImageUrl(img))
      }
    } catch {
      // 如果解析失败，作为单个图片URL处理
      if (typeof equipment.value.images === 'string') {
        return [getImageUrl(equipment.value.images)]
      }
    }
  }
  return []
})

// 处理图片URL（与Equipment.vue保持一致的简洁逻辑）
const getImageUrl = (path) => {
  if (!path) return '/placeholder-equipment.png'
  // 直接返回路径（网络URL或本地路径）
  return path
}

const currentImage = computed(() => {
  if (imageList.value.length > 0) {
    return imageList.value[currentImageIndex.value] || imageList.value[0]
  }
  // 返回空字符串，让 img 标签显示 alt 文本
  return ''
})

const equipmentSpecs = computed(() => {
  if (!equipment.value.specifications) return []
  // 简单解析规格说明
  return [
    { label: '设备型号', value: equipment.value.model },
    { label: '生产厂家', value: equipment.value.manufacturer },
    { label: '购置时间', value: formatDate(equipment.value.purchaseDate) },
    { label: '设备价值', value: equipment.value.price ? `¥${equipment.value.price}` : '暂无' }
  ]
})

const features = computed(() => {
  if (!equipment.value.features) return []
  try {
    return JSON.parse(equipment.value.features)
  } catch {
    return equipment.value.features.split(/[,，；;]/).filter(Boolean)
  }
})

onMounted(() => {
  loadEquipmentDetail()
})

const loadEquipmentDetail = async () => {
  loading.value = true
  try {
    const res = await getEquipmentById(route.params.id)
    equipment.value = res.data
    // 加载相关数据
    loadRelatedEquipment()
    loadReviews()
    loadFeeList()
    loadFavoriteStatus()
    // 加载未来30天的所有预约时间段
    loadAllOccupiedTimes()
  } catch (error) {
    ElMessage.error('加载设备详情失败')
  } finally {
    loading.value = false
  }
}

const loadFeeList = async () => {
  try {
    const res = await getEquipmentFeeList(route.params.id)
    let fees = res.data || []
    
    // 判断当前用户类型
    const userType = getUserType()
    
    // 标记当前用户适用的收费
    fees = fees.map(fee => ({
      ...fee,
      isCurrent: fee.userType === userType
    }))
    
    // 找到当前用户适用的收费标准
    currentUserFee.value = fees.find(fee => fee.userType === userType)
    
    // 按当前用户类型排序：当前用户的放在前面
    fees.sort((a, b) => {
      if (a.isCurrent && !b.isCurrent) return -1
      if (!a.isCurrent && b.isCurrent) return 1
      return 0
    })
    
    feeList.value = fees
    console.log('收费标准数据:', fees)
    console.log('当前用户适用:', currentUserFee.value)
  } catch (error) {
    console.error('加载收费标准失败:', error)
    feeList.value = []
    currentUserFee.value = null
  }
}

// 获取用户类型
const getUserType = () => {
  // 判断是否为校外用户
  const identityType = userStore.userInfo?.identityType
  return identityType === 'EXTERNAL' ? 'EXTERNAL' : 'INTERNAL'
}

const loadRelatedEquipment = async () => {
  try {
    // TODO: 调用API获取相关设备
    // const res = await getRelatedEquipment(equipment.value.categoryId)
    // relatedEquipment.value = res.data
  } catch (error) {
    console.error('加载相关设备失败:', error)
  }
}

const loadReviews = async () => {
  try {
    // TODO: 调用API获取设备评价
    // const res = await getEquipmentReviews(route.params.id)
    // reviews.value = res.data
  } catch (error) {
    console.error('加载评价失败:', error)
  }
}

// 检查收藏状态
const loadFavoriteStatus = async () => {
  try {
    if (!userStore.userInfo?.id) {
      favorite.value = false
      return
    }
    const res = await checkFavorite(userStore.userInfo.id, route.params.id)
    favorite.value = res.data || false
  } catch (error) {
    console.error('检查收藏状态失败:', error)
    favorite.value = false
  }
}

const toggleFavorite = async () => {
  try {
    // 检查登录状态
    if (!userStore.userInfo?.id) {
      ElMessage.warning('请先登录')
      router.push('/login')
      return
    }
    
    const userId = userStore.userInfo.id
    const equipmentId = equipment.value.id
    
    if (favorite.value) {
      await removeFavorite(userId, equipmentId)
      ElMessage.success('已取消收藏')
      favorite.value = false
    } else {
      await addFavorite(userId, equipmentId)
      ElMessage.success('收藏成功')
      favorite.value = true
    }
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage.error(error.response?.data?.message || error.message || '操作失败')
  }
}

// 图片预览
const handlePreviewImage = () => {
  showImageViewer.value = true
}

// 分享设备
const handleShare = () => {
  // 生成分享链接
  shareLink.value = window.location.href
  
  // 检查浏览器是否支持Web Share API（主要是移动端）
  if (navigator.share && /mobile/i.test(navigator.userAgent)) {
    navigator.share({
      title: equipment.value.equipmentName,
      text: `${equipment.value.model} - ${equipment.value.college}`,
      url: window.location.href
    }).then(() => {
      ElMessage.success('分享成功')
    }).catch((error) => {
      if (error.name !== 'AbortError') {
        // 如果不是用户取消，则显示分享对话框
        showShareDialog.value = true
      }
    })
  } else {
    // 桌面端或不支持的浏览器，显示分享对话框
    showShareDialog.value = true
  }
}

// 分享到社交平台
const shareToSocial = (platform) => {
  const url = encodeURIComponent(window.location.href)
  const title = encodeURIComponent(equipment.value.equipmentName)
  const description = encodeURIComponent(equipment.value.model || '')
  
  let shareUrl = ''
  
  switch (platform) {
    case 'wechat':
      // 微信分享需要使用微信JS-SDK，这里提示用户复制链接
      ElMessage.info('请复制链接后在微信中分享')
      copyShareLink()
      break
    case 'qq':
      shareUrl = `https://connect.qq.com/widget/shareqq/index.html?url=${url}&title=${title}&desc=${description}`
      window.open(shareUrl, '_blank')
      break
    case 'weibo':
      shareUrl = `https://service.weibo.com/share/share.php?url=${url}&title=${title}&pic=`
      window.open(shareUrl, '_blank')
      break
    case 'link':
      copyShareLink()
      break
  }
}

// 复制分享链接
const copyShareLink = () => {
  navigator.clipboard.writeText(shareLink.value).then(() => {
    ElMessage.success('链接已复制到剪贴板')
  }).catch(() => {
    // 降级方案
    const textarea = document.createElement('textarea')
    textarea.value = shareLink.value
    document.body.appendChild(textarea)
    textarea.select()
    try {
      document.execCommand('copy')
      ElMessage.success('链接已复制到剪贴板')
    } catch (err) {
      ElMessage.error('复制失败，请手动复制')
    }
    document.body.removeChild(textarea)
  })
}

const submitReservation = async () => {
  try {
    // 获取当前登录用户ID
    if (!userStore.userInfo?.id) {
      ElMessage.error('请先登录')
      router.push('/login')
      return
    }
    
    // 组合日期和时间为完整的日期时间格式
    const dateStr = dayjs(reservationForm.value.date).format('YYYY-MM-DD')
    const startTimeStr = dayjs(reservationForm.value.startTime).format('HH:mm:ss')
    const endTimeStr = dayjs(reservationForm.value.endTime).format('HH:mm:ss')
    
    const data = {
      equipmentId: equipment.value.id,
      userId: userStore.userInfo.id,
      reservationType: 'SELF_SERVICE',  // 默认自主使用
      startTime: `${dateStr} ${startTimeStr}`,
      endTime: `${dateStr} ${endTimeStr}`,
      purpose: reservationForm.value.purpose,
      fee: calculatedFee.value || 0
    }
    
    console.log('发送预约数据:', data)
    
    const response = await createReservation(data)
    console.log('预约响应:', response)
    ElMessage.success('预约成功，请等待审核')
    showReservationDialog.value = false
    resetReservationForm()
  } catch (error) {
    console.error('预约失败详情:', error)
    console.error('错误响应:', error.response)
    const errorMsg = error.response?.data?.msg || error.response?.data?.message || error.message || '预约失败'
    ElMessage.error(errorMsg)
  }
}

// 重置预约表单
const resetReservationForm = () => {
  reservationForm.value = {
    date: null,
    startTime: null,
    endTime: null,
    purpose: ''
  }
  calculatedFee.value = 0
}

// 计算预约费用
const calculateReservationFee = async () => {
  if (!reservationForm.value.startTime || !reservationForm.value.endTime) {
    calculatedFee.value = 0
    return
  }
  
  const start = dayjs(reservationForm.value.startTime)
  const end = dayjs(reservationForm.value.endTime)
  const duration = end.diff(start, 'minute')
  
  if (duration <= 0) {
    calculatedFee.value = 0
    return
  }
  
  try {
    // 判断用户类型（这里简化处理，实际应该从用户信息中获取）
    const userType = userStore.userInfo?.identityType === 'EXTERNAL' ? 'EXTERNAL' : 'INTERNAL'
    const res = await calculateFee(equipment.value.id, userType, duration)
    calculatedFee.value = res.data
  } catch (error) {
    console.error('计算费用失败:', error)
    calculatedFee.value = 0
  }
}

const getFeeText = (fee) => {
  const typeMap = {
    'HOUR': '按小时',
    'SAMPLE': '按样品',
    'TIMES': '按次'
  }
  const userTypeMap = {
    'INTERNAL': '校内',
    'EXTERNAL': '校外'
  }
  return `${userTypeMap[fee.userType] || ''} ${typeMap[fee.chargeType] || ''}: ¥${fee.unitPrice}/${fee.unit || '次'}`
}

const previewImage = () => {
  // 图片预览功能
  ElMessage.info('图片预览功能')
}

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

// 加载未来30天的所有预约时间段
const loadAllOccupiedTimes = async () => {
  if (!equipment.value.id) {
    return
  }
  
  try {
    const res = await getOccupiedTimesByRange(equipment.value.id, 30)
    occupiedTimes.value = res.data || []
    
    // 按日期分组，方便查询
    occupiedTimesMap.value = {}
    occupiedTimes.value.forEach(item => {
      if (!occupiedTimesMap.value[item.date]) {
        occupiedTimesMap.value[item.date] = []
      }
      occupiedTimesMap.value[item.date].push({
        startTime: item.startTime,
        endTime: item.endTime
      })
    })
    
    console.log('已加载预约时间段:', occupiedTimes.value.length, '条记录')
  } catch (error) {
    console.error('加载预约时间段失败:', error)
    occupiedTimes.value = []
    occupiedTimesMap.value = {}
  }
}

// 判断某个时间是否在已占用时间段内
const isTimeOccupied = (hour, minute) => {
  if (!reservationForm.value.date) {
    return false
  }
  
  // 获取选中日期
  const dateStr = dayjs(reservationForm.value.date).format('YYYY-MM-DD')
  const daySlots = occupiedTimesMap.value[dateStr]
  
  if (!daySlots || daySlots.length === 0) {
    return false
  }
  
  const checkTime = hour * 60 + minute // 转换为分钟
  
  for (const slot of daySlots) {
    const [startH, startM] = slot.startTime.split(':').map(Number)
    const [endH, endM] = slot.endTime.split(':').map(Number)
    const startMinutes = startH * 60 + startM
    const endMinutes = endH * 60 + endM
    
    // 如果当前时间在已占用时间段内，则禁用
    if (checkTime >= startMinutes && checkTime < endMinutes) {
      return true
    }
  }
  
  return false
}

// 禁用的小时
const disabledHours = () => {
  if (!reservationForm.value.date) {
    return []
  }
  
  const dateStr = dayjs(reservationForm.value.date).format('YYYY-MM-DD')
  const daySlots = occupiedTimesMap.value[dateStr]
  
  if (!daySlots || daySlots.length === 0) {
    return []
  }
  
  const disabled = []
  for (let hour = 0; hour < 24; hour++) {
    // 检查这个小时内的所有分钟是否都被占用
    let allMinutesOccupied = true
    for (let minute = 0; minute < 60; minute += 15) { // 每15分钟检查一次
      if (!isTimeOccupied(hour, minute)) {
        allMinutesOccupied = false
        break
      }
    }
    if (allMinutesOccupied) {
      disabled.push(hour)
    }
  }
  return disabled
}

// 禁用的分钟
const disabledMinutes = (hour) => {
  const disabled = []
  for (let minute = 0; minute < 60; minute++) {
    if (isTimeOccupied(hour, minute)) {
      disabled.push(minute)
    }
  }
  return disabled
}

const goToDetail = (id) => {
  router.push(`/equipment/${id}`)
  loadEquipmentDetail()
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

const getEquipmentImage = (item) => {
  // 使用images字段（可以是JSON数组或单个URL字符串）
  if (item && item.images) {
    try {
      // 尝试作为 JSON 数组解析
      const images = JSON.parse(item.images)
      if (Array.isArray(images) && images.length > 0) {
        return getImageUrl(images[0])
      }
    } catch {
      // 如果解析失败，直接返回字符串（可能是本地路径或网络URL）
      return getImageUrl(item.images)
    }
  }
  
  // 返回默认图片
  return '/placeholder-equipment.png'
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : '-'
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.equipment-detail-page {
  min-height: 100vh;
  background: $bg-secondary;
}

.page-header {
  background: $white;
  padding: $spacing-lg 0;
  border-bottom: 1px solid $gray-200;
  
  .container {
    @include container;
  }
}

.page-content {
  padding: $spacing-xl 0;
}

.container {
  @include container;
}

// 设备概览
.equipment-overview {
  background: $white;
  border-radius: $radius-xl;
  padding: $spacing-2xl;
  margin-bottom: $spacing-xl;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: $spacing-3xl;
  
  @include responsive(md) {
    grid-template-columns: 1fr;
  }
}

.image-section {
  .main-image {
    position: relative;
    width: 100%;
    aspect-ratio: 4/3;
    border-radius: $radius-lg;
    overflow: hidden;
    background: $gray-100;
    margin-bottom: $spacing-md;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .image-actions {
      position: absolute;
      top: $spacing-md;
      right: $spacing-md;
      @include flex-vertical-center;
      gap: $spacing-sm;
      
      .el-button.is-favorite {
        color: $warning-color;
        background: rgba(255, 255, 255, 0.9);
        
        &:hover {
          color: $warning-color;
          background: white;
        }
      }
    }
  }
  
  .image-thumbnails {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: $spacing-sm;
    
    .thumbnail {
      aspect-ratio: 1;
      border-radius: $radius-md;
      overflow: hidden;
      cursor: pointer;
      border: 2px solid transparent;
      transition: all $transition-base;
      
      &.active {
        border-color: $primary-color;
      }
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }
  }
}

.info-section {
  .equipment-header {
    margin-bottom: $spacing-xl;
    
    .equipment-title {
      font-size: 32px;
      font-weight: $font-bold;
      color: $text-primary;
      margin: $spacing-md 0 $spacing-sm;
    }
    
    .equipment-subtitle {
      font-size: $font-lg;
      color: $text-secondary;
    }
  }
  
  .equipment-stats {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: $spacing-lg;
    padding: $spacing-lg;
    background: $gray-50;
    border-radius: $radius-lg;
    margin-bottom: $spacing-xl;
    
    .stat-item {
      text-align: center;
      
      .stat-value {
        font-size: 32px;
        font-weight: $font-bold;
        color: $primary-color;
        margin-bottom: 4px;
      }
      
      .stat-label {
        font-size: $font-sm;
        color: $text-tertiary;
      }
    }
  }
  
  .equipment-quick-info {
    margin-bottom: $spacing-xl;
    
    .info-row {
      @include flex-between;
      padding: $spacing-md 0;
      border-bottom: 1px solid $gray-200;
      
      .label {
        font-size: $font-sm;
        color: $text-tertiary;
      }
      
      .value {
        font-size: $font-base;
        font-weight: $font-medium;
        color: $text-primary;
      }
    }
  }
  
  .fee-card {
    margin-bottom: $spacing-xl;
    padding: $spacing-lg;
    background: linear-gradient(135deg, #667eea15 0%, #764ba215 100%);
    border-radius: $radius-lg;
    border: 1px solid #667eea30;
    
    &.free {
      background: linear-gradient(135deg, #10b98115 0%, #06b6d415 100%);
      border-color: #10b98130;
    }
    
    .fee-card-header {
      @include flex-vertical-center;
      gap: $spacing-sm;
      margin-bottom: $spacing-md;
      font-size: $font-base;
      font-weight: $font-semibold;
      color: $text-primary;
    }
    
    .fee-card-content {
      .fee-item {
        @include flex-between;
        padding: $spacing-sm $spacing-md;
        margin-bottom: $spacing-sm;
        border-radius: $radius-md;
        background: $gray-50;
        opacity: 0.6;
        transition: all $transition-base;
        
        &:not(:last-child) {
          border-bottom: 1px solid rgba(0, 0, 0, 0.05);
        }
        
        // 当前用户适用的收费标准高亮
        &.current-user {
          opacity: 1;
          background: rgba(26, 86, 219, 0.08);
          border: 1px solid rgba(26, 86, 219, 0.3);
          box-shadow: 0 2px 8px rgba(26, 86, 219, 0.1);
          
          .fee-type {
            color: $primary-color;
            font-weight: $font-medium;
          }
          
          .fee-price {
            color: $primary-color;
          }
        }
        
        .fee-type {
          font-size: $font-sm;
          color: $text-secondary;
          display: flex;
          align-items: center;
          gap: $spacing-xs;
        }
        
        .fee-price {
          font-size: $font-xl;
          font-weight: $font-bold;
          color: $primary-color;
          
          .fee-unit {
            font-size: $font-sm;
            font-weight: $font-normal;
            color: $text-tertiary;
            margin-left: 4px;
          }
        }
      }
      
      .fee-free {
        text-align: center;
        font-size: $font-lg;
        font-weight: $font-semibold;
        color: $success-color;
        padding: $spacing-sm 0;
      }
    }
  }
  
  .action-buttons {
    display: grid;
    grid-template-columns: 2fr 1fr 1fr;
    gap: $spacing-md;
  }
}

// 详细信息标签页
.detail-tabs {
  background: $white;
  border-radius: $radius-xl;
  padding: $spacing-xl;
  margin-bottom: $spacing-xl;
  
  .tab-content {
    padding: $spacing-lg 0;
  }
  
  .detail-section {
    margin-bottom: $spacing-2xl;
    
    h3 {
      @include flex-vertical-center;
      gap: $spacing-sm;
      font-size: $font-xl;
      font-weight: $font-semibold;
      color: $text-primary;
      margin-bottom: $spacing-lg;
    }
    
    .description {
      font-size: $font-base;
      color: $text-secondary;
      line-height: 1.8;
    }
    
    .specs-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: $spacing-md;
      
      .spec-item {
        @include flex-between;
        padding: $spacing-md;
        background: $gray-50;
        border-radius: $radius-md;
        
        .spec-label {
          font-size: $font-sm;
          color: $text-tertiary;
        }
        
        .spec-value {
          font-size: $font-sm;
          font-weight: $font-medium;
          color: $text-primary;
        }
      }
    }
    
    .features-list {
      list-style: none;
      
      li {
        position: relative;
        padding-left: $spacing-lg;
        margin-bottom: $spacing-sm;
        color: $text-secondary;
        
        &::before {
          content: '✓';
          position: absolute;
          left: 0;
          color: $success-color;
          font-weight: $font-bold;
        }
      }
    }
  }
  
  .usage-content {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: $spacing-3xl;
    
    @include responsive(md) {
      grid-template-columns: 1fr;
    }
    
    h4 {
      font-size: $font-lg;
      font-weight: $font-semibold;
      margin-bottom: $spacing-lg;
    }
    
    .notice-list {
      list-style: none;
      
      li {
        position: relative;
        padding-left: $spacing-lg;
        margin-bottom: $spacing-md;
        color: $text-secondary;
        
        &::before {
          content: '•';
          position: absolute;
          left: 0;
          color: $warning-color;
          font-size: 20px;
        }
      }
    }
  }
  
  .reservation-calendar {
    margin-bottom: $spacing-xl;
    
    .calendar-day {
      text-align: center;
      
      .dot {
        display: inline-block;
        width: 6px;
        height: 6px;
        background: $primary-color;
        border-radius: 50%;
        margin-top: 4px;
      }
    }
  }
  
  .reservation-rules {
    h4 {
      font-size: $font-lg;
      font-weight: $font-semibold;
      margin-bottom: $spacing-lg;
    }
    
    .rule-item {
      @include flex-vertical-center;
      gap: $spacing-sm;
      padding: $spacing-md;
      margin-bottom: $spacing-sm;
      background: $gray-50;
      border-radius: $radius-md;
      color: $text-secondary;
    }
  }
  
  .reviews-summary {
    text-align: center;
    padding: $spacing-2xl;
    background: $gray-50;
    border-radius: $radius-lg;
    margin-bottom: $spacing-xl;
    
    .score-number {
      font-size: 48px;
      font-weight: $font-bold;
      color: $primary-color;
      margin-bottom: $spacing-sm;
    }
    
    .score-count {
      font-size: $font-sm;
      color: $text-tertiary;
      margin-top: $spacing-sm;
    }
  }
  
  .reviews-list {
    .review-item {
      padding: $spacing-lg;
      border-bottom: 1px solid $gray-200;
      
      .review-header {
        @include flex-between;
        margin-bottom: $spacing-md;
        
        .reviewer-info {
          @include flex-vertical-center;
          gap: $spacing-md;
          
          .reviewer-name {
            font-weight: $font-medium;
            color: $text-primary;
            margin-bottom: 4px;
          }
        }
        
        .review-date {
          font-size: $font-sm;
          color: $text-tertiary;
        }
      }
      
      .review-content {
        color: $text-secondary;
        line-height: 1.6;
      }
    }
  }
}

// 相关设备推荐
.related-equipment {
  background: $white;
  border-radius: $radius-xl;
  padding: $spacing-xl;
  
  h3 {
    font-size: $font-xl;
    font-weight: $font-semibold;
    margin-bottom: $spacing-lg;
  }
  
  .equipment-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: $spacing-lg;
    
    @include responsive(md) {
      grid-template-columns: 1fr;
    }
    
    .equipment-card {
      @include card-base;
      overflow: hidden;
      cursor: pointer;
      transition: all $transition-base;
      
      &:hover {
        transform: translateY(-4px);
        box-shadow: $shadow-lg;
      }
      
      img {
        width: 100%;
        aspect-ratio: 16/9;
        object-fit: cover;
      }
      
      .card-body {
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
          @include text-ellipsis;
        }
      }
    }
  }
}

// 预约对话框费用显示
.fee-info {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .fee-amount {
    font-size: 24px;
    font-weight: bold;
    color: $danger-color;
  }
  
  .fee-note {
    font-size: 12px;
    color: $text-tertiary;
  }
}

// 分享对话框样式
.share-dialog {
  .share-info {
    text-align: center;
    padding: $spacing-md 0;
    border-bottom: 1px solid $gray-200;
    margin-bottom: $spacing-lg;
    
    h4 {
      font-size: $font-lg;
      font-weight: $font-medium;
      margin-bottom: $spacing-xs;
    }
    
    p {
      color: $text-secondary;
      font-size: $font-sm;
    }
  }
  
  .share-methods {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: $spacing-md;
    margin-bottom: $spacing-lg;
    
    .share-btn {
      width: 100%;
      height: 50px;
      font-size: $font-base;
    }
  }
  
  .share-link {
    .el-input {
      .el-input__wrapper {
        padding-right: 0;
      }
    }
  }
}
</style>