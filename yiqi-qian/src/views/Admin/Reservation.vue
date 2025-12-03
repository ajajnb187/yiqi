<template>
  <div class="admin-reservation">
    <!-- 顶部统计 -->
    <el-row :gutter="16" class="stats-row">
      <el-col :span="6" v-for="stat in stats" :key="stat.key">
        <div class="stat-card" :class="stat.key">
          <div class="stat-label">{{ stat.label }}</div>
          <div class="stat-value">{{ stat.value }}</div>
        </div>
      </el-col>
    </el-row>

    <!-- 筛选条件 -->
    <div class="filter-bar">
      <el-space wrap>
        <el-select v-model="filterForm.status" placeholder="全部状态" clearable @change="loadReservations">
          <el-option label="待审核" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已拒绝" value="REJECTED" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>

        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          @change="loadReservations"
        />

        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名、设备名..."
          :prefix-icon="Search"
          style="width: 250px"
          clearable
          @change="loadReservations"
        />
      </el-space>
    </div>

    <!-- 预约列表 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="reservationList"
        stripe
      >
        <el-table-column prop="id" label="预约编号" width="100" />
        <el-table-column label="用户信息" width="150">
          <template #default="{ row }">
            <div class="user-info">
              <div class="user-name">{{ row.userName }}</div>
              <div class="user-identity">{{ row.userIdentity }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="设备信息" min-width="200">
          <template #default="{ row }">
            <div class="equipment-info">
              <div class="equipment-name">{{ row.equipmentName }}</div>
              <div class="equipment-location">{{ row.location }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="预约时间" width="180">
          <template #default="{ row }">
            <div class="time-info">
              <div>{{ formatDate(row.startTime) }}</div>
              <div class="time-slot">{{ formatTime(row.startTime) }} - {{ formatTime(row.endTime) }}</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="使用目的" min-width="150" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提交时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              type="success"
              link
              @click="handleApprove(row.id)"
            >
              通过
            </el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              type="danger"
              link
              @click="showRejectDialog(row)"
            >
              拒绝
            </el-button>
            <el-button type="primary" link @click="viewDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @current-change="loadReservations"
          @size-change="loadReservations"
        />
      </div>
    </div>

    <!-- 拒绝对话框 -->
    <el-dialog v-model="rejectDialogVisible" title="拒绝预约" width="500px">
      <el-form :model="rejectForm" label-width="80px">
        <el-form-item label="拒绝原因">
          <el-input
            v-model="rejectForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝原因..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="handleReject">确定拒绝</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border v-if="currentReservation">
        <el-descriptions-item label="预约编号">{{ currentReservation.id }}</el-descriptions-item>
        <el-descriptions-item label="预约状态">
          <el-tag :type="getStatusType(currentReservation.status)">
            {{ getStatusText(currentReservation.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="用户姓名">{{ currentReservation.userName }}</el-descriptions-item>
        <el-descriptions-item label="用户身份">{{ currentReservation.userIdentity }}</el-descriptions-item>
        <el-descriptions-item label="设备名称" :span="2">{{ currentReservation.equipmentName }}</el-descriptions-item>
        <el-descriptions-item label="设备位置" :span="2">{{ currentReservation.location }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ formatDate(currentReservation.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="使用时段">{{ formatTime(currentReservation.startTime) }} - {{ formatTime(currentReservation.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="使用目的" :span="2">{{ currentReservation.purpose }}</el-descriptions-item>
        <el-descriptions-item label="提交时间" :span="2">{{ formatDateTime(currentReservation.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="审批意见" :span="2" v-if="currentReservation.approvalOpinion && currentReservation.status === 'REJECTED'">
          <span class="reject-reason">{{ currentReservation.approvalOpinion }}</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReservationPage, approveReservation, rejectReservation } from '@/api/reservation'
import dayjs from 'dayjs'

const loading = ref(false)
const searchKeyword = ref('')
const dateRange = ref([])
const rejectDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentReservation = ref(null)

const reservationList = ref([])

const stats = ref([
  { key: 'pending', label: '待审核', value: 23 },
  { key: 'approved', label: '已通过', value: 156 },
  { key: 'completed', label: '已完成', value: 489 },
  { key: 'rejected', label: '已拒绝', value: 12 }
])

const filterForm = ref({
  status: null
})

const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

const rejectForm = ref({
  id: null,
  reason: ''
})

onMounted(() => {
  loadReservations()
})

const loadReservations = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.value.current,
      size: pagination.value.size,
      keyword: searchKeyword.value,
      status: filterForm.value.status
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dayjs(dateRange.value[0]).format('YYYY-MM-DD')
      params.endDate = dayjs(dateRange.value[1]).format('YYYY-MM-DD')
    }
    
    const res = await getReservationPage(params)
    reservationList.value = res.data.records
    pagination.value.total = res.data.total
  } catch (error) {
    ElMessage.error('加载预约列表失败')
  } finally {
    loading.value = false
  }
}

const handleApprove = async (id) => {
  try {
    await ElMessageBox.confirm('确定通过这个预约吗？', '提示', {
      type: 'success'
    })
    // 获取当前管理员ID
    const approverId = localStorage.getItem('userId') || 1
    await approveReservation(id, approverId, '通过', true)
    ElMessage.success('审核通过')
    loadReservations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.msg || '操作失败')
    }
  }
}

const showRejectDialog = (row) => {
  rejectForm.value.id = row.id
  rejectForm.value.reason = ''
  rejectDialogVisible.value = true
}

const handleReject = async () => {
  if (!rejectForm.value.reason) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  try {
    // 获取当前管理员ID
    const approverId = localStorage.getItem('userId') || 1
    await rejectReservation(rejectForm.value.id, approverId, rejectForm.value.reason)
    ElMessage.success('已拒绝预约')
    rejectDialogVisible.value = false
    loadReservations()
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '操作失败')
  }
}

const viewDetail = (row) => {
  currentReservation.value = row
  detailDialogVisible.value = true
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
  return date ? dayjs(date).format('YYYY-MM-DD') : '-'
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

.admin-reservation {
  .stats-row {
    margin-bottom: $spacing-lg;
  }
  
  .stat-card {
    background: $white;
    border-radius: $radius-lg;
    padding: $spacing-lg;
    text-align: center;
    
    .stat-label {
      font-size: $font-sm;
      color: $text-tertiary;
      margin-bottom: $spacing-sm;
    }
    
    .stat-value {
      font-size: 32px;
      font-weight: $font-bold;
    }
    
    &.pending .stat-value {
      color: $warning-color;
    }
    
    &.approved .stat-value {
      color: $success-color;
    }
    
    &.completed .stat-value {
      color: $info-color;
    }
    
    &.rejected .stat-value {
      color: $danger-color;
    }
  }
  
  .filter-bar {
    padding: $spacing-md;
    background: $white;
    border-radius: $radius-lg;
    margin-bottom: $spacing-lg;
  }
  
  .table-container {
    background: $white;
    border-radius: $radius-lg;
    padding: $spacing-md;
    
    .user-info,
    .equipment-info {
      .user-name,
      .equipment-name {
        font-weight: $font-medium;
        margin-bottom: 4px;
      }
      
      .user-identity,
      .equipment-location {
        font-size: $font-xs;
        color: $text-tertiary;
      }
    }
    
    .time-info {
      .time-slot {
        font-size: $font-xs;
        color: $text-tertiary;
        margin-top: 4px;
      }
    }
  }
  
  .pagination-wrapper {
    margin-top: $spacing-lg;
    @include flex-center;
  }
  
  .reject-reason {
    color: $danger-color;
  }
}
</style>