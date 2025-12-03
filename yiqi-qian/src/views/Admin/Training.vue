<template>
  <div class="admin-training">
    <!-- 顶部操作栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" :icon="Plus" @click="showDialog('add')">
          创建培训
        </el-button>
        <el-button :icon="Download">导出数据</el-button>
      </div>
      <div class="toolbar-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索培训标题..."
          :prefix-icon="Search"
          style="width: 300px"
          clearable
          @change="loadTrainings"
        />
      </div>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-bar">
      <el-space wrap>
        <span class="filter-label">培训状态：</span>
        <el-select v-model="filterForm.status" placeholder="全部状态" clearable @change="loadTrainings">
          <el-option label="待开始" value="UPCOMING" />
          <el-option label="进行中" value="ONGOING" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>

        <span class="filter-label">培训级别：</span>
        <el-select v-model="filterForm.level" placeholder="全部级别" clearable @change="loadTrainings">
          <el-option label="基础" value="基础" />
          <el-option label="中级" value="中级" />
          <el-option label="高级" value="高级" />
        </el-select>
      </el-space>
    </div>

    <!-- 培训列表 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="trainingList"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="培训图片" width="100">
          <template #default="{ row }">
            <div class="table-image">
              <img v-if="row.images" :src="getTrainingImage(row)" :alt="row.title">
              <span v-else class="no-image">暂无图片</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="培训标题" min-width="200" show-overflow-tooltip />
        <el-table-column label="培训级别" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)">{{ row.level }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="instructor" label="讲师" width="120" />
        <el-table-column prop="location" label="培训地点" width="150" />
        <el-table-column label="培训日期" width="120">
          <template #default="{ row }">
            {{ formatDate(row.trainingDate) }}
          </template>
        </el-table-column>
        <el-table-column label="招生情况" width="150">
          <template #default="{ row }">
            <div class="enrollment-info">
              <span>{{ row.enrolledCount }}/{{ row.maxCapacity }}人</span>
              <el-progress
                :percentage="getEnrollmentPercentage(row)"
                :color="getProgressColor(row)"
                :show-text="false"
              />
            </div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewEnrollments(row)">
              学员名单
            </el-button>
            <el-button type="primary" link @click="showDialog('edit', row)">
              编辑
            </el-button>
            <el-button type="danger" link @click="deleteTraining(row.id)">
              删除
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
          @current-change="loadTrainings"
          @size-change="loadTrainings"
        />
      </div>
    </div>

    <!-- 培训对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '创建培训' : '编辑培训'"
      width="800px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="培训标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入培训标题" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="培训级别" prop="level">
              <el-select v-model="formData.level" placeholder="选择级别" style="width: 100%">
                <el-option label="基础" value="基础" />
                <el-option label="中级" value="中级" />
                <el-option label="高级" value="高级" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="培训日期" prop="trainingDate">
              <el-date-picker
                v-model="formData.trainingDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="开始时间" prop="startTime">
              <el-time-picker
                v-model="formData.startTime"
                placeholder="选择开始时间"
                format="HH:mm"
                value-format="HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="结束时间" prop="endTime">
              <el-time-picker
                v-model="formData.endTime"
                placeholder="选择结束时间"
                format="HH:mm"
                value-format="HH:mm:ss"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="16">
            <el-alert
              title="请选择具体的培训开始时间和结束时间"
              type="info"
              :closable="false"
              show-icon
            />
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="讲师" prop="instructor">
              <el-input v-model="formData.instructor" placeholder="请输入讲师姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="培训地点" prop="location">
              <el-input v-model="formData.location" placeholder="请输入培训地点" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="最大人数" prop="maxCapacity">
              <el-input-number
                v-model="formData.maxCapacity"
                :min="1"
                :max="200"
                placeholder="人"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="培训状态" prop="status">
              <el-select v-model="formData.status" placeholder="选择状态" style="width: 100%">
                <el-option label="待开始" value="UPCOMING" />
                <el-option label="进行中" value="ONGOING" />
                <el-option label="已完成" value="COMPLETED" />
                <el-option label="已取消" value="CANCELLED" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="培训图片" prop="images">
          <div class="image-upload-wrapper">
            <!-- 图片预览 -->
            <div v-if="imagePreview" class="image-preview">
              <img :src="getImageUrl(imagePreview)" alt="培训图片" />
              <div class="image-actions">
                <el-button type="danger" size="small" @click="formData.images = ''; imagePreview = ''">删除</el-button>
              </div>
            </div>
            
            <!-- 上传选项 -->
            <div v-else class="upload-options">
              <el-radio-group v-model="uploadType" class="upload-type-selector">
                <el-radio-button value="file">上传文件</el-radio-button>
                <el-radio-button value="url">输入URL</el-radio-button>
              </el-radio-group>
              
              <!-- 文件上传 -->
              <el-upload
                v-if="uploadType === 'file'"
                class="image-uploader"
                action="#"
                :show-file-list="false"
                :before-upload="beforeImageUpload"
                :http-request="handleImageUpload"
                accept="image/*"
              >
                <el-button type="primary" :icon="Upload">选择图片</el-button>
                <template #tip>
                  <div class="el-upload__tip">支持 jpg/png/gif 格式，文件大小不超过 5MB</div>
                </template>
              </el-upload>
              
              <!-- URL输入 -->
              <div v-else class="url-input-wrapper">
                <el-input
                  v-model="imageUrlInput"
                  type="textarea"
                  :rows="3"
                  placeholder="请输入图片的直接URL地址，必须以.jpg、.png、.gif等图片格式结尾&#10;例如：https://example.com/image.jpg"
                  clearable
                />
                <div style="margin-top: 8px; display: flex; gap: 8px;">
                  <el-button type="primary" @click="setImageUrl">确定</el-button>
                  <el-button @click="extractImageUrl">从必应/百度URL提取</el-button>
                </div>
                <div class="el-upload__tip">
                  ⚠️ 提示：如果从百度/必应图片搜索复制，请：<br>
                  1. 右键点击图片 → "在新标签页中打开图片"<br>
                  2. 复制新标签页的URL（通常以.jpg/.png结尾）<br>
                  3. 或点击"从必应/百度URL提取"按钮自动提取
                </div>
              </div>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="培训简介" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            placeholder="请输入培训简介"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 学员名单对话框 -->
    <el-dialog v-model="enrollmentDialogVisible" title="学员名单" width="900px">
      <el-table :data="enrollmentList" stripe max-height="500">
        <el-table-column type="index" label="序号" width="60" />
        <el-table-column prop="userName" label="姓名" width="100" />
        <el-table-column prop="userNo" label="学号/工号" width="120" />
        <el-table-column prop="userPhone" label="联系电话" width="130" />
        <el-table-column label="报名时间" width="160">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getEnrollmentStatusType(row.status)" size="small">
              {{ getEnrollmentStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <!-- 报名审核 -->
            <el-button
              v-if="row.status === 'ENROLLED'"
              type="success"
              link
              @click="handleApprove(row)"
            >
              审核通过
            </el-button>
            <el-button
              v-if="row.status === 'ENROLLED'"
              type="danger"
              link
              @click="handleReject(row)"
            >
              拒绝
            </el-button>
            
            <!-- 取消申请审批 -->
            <el-button
              v-if="row.status === 'CANCEL_PENDING'"
              type="success"
              link
              @click="handleApproveCancellation(row)"
            >
              同意取消
            </el-button>
            <el-button
              v-if="row.status === 'CANCEL_PENDING'"
              type="warning"
              link
              @click="handleRejectCancellation(row)"
            >
              拒绝取消
            </el-button>
            
            <!-- 请假审批 -->
            <el-button
              v-if="row.status === 'LEAVE_PENDING'"
              type="success"
              link
              @click="handleApproveLeave(row)"
            >
              批准请假
            </el-button>
            <el-button
              v-if="row.status === 'LEAVE_PENDING'"
              type="warning"
              link
              @click="handleRejectLeave(row)"
            >
              拒绝请假
            </el-button>
            
            <span v-if="row.remark" style="font-size: 12px; color: #909399; display: block; margin-top: 4px;">
              备注：{{ row.remark }}
            </span>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import {
  Plus, Download, Search, Upload
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTrainingPage, createTraining, updateTraining, deleteTraining as deleteTrainingApi, getTrainingEnrollments, approveEnrollment, rejectEnrollment } from '@/api/training'
import { uploadFile } from '@/api/file'
import dayjs from 'dayjs'

const loading = ref(false)
const dialogVisible = ref(false)
const enrollmentDialogVisible = ref(false)
const dialogType = ref('add')
const searchKeyword = ref('')
const formRef = ref(null)
const uploadType = ref('file') // 'file' 或 'url'
const imageUrlInput = ref('')
const imagePreview = ref('')

const trainingList = ref([])
const enrollmentList = ref([])

const filterForm = ref({
  status: null,
  level: null
})

const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

const formData = ref({
  title: '',
  level: '',
  trainingDate: null,
  startTime: null,
  endTime: null,
  instructor: '',
  location: '',
  maxCapacity: 30,
  status: 'UPCOMING',
  description: '',
  images: ''
})

const formRules = {
  title: [{ required: true, message: '请输入培训标题', trigger: 'blur' }],
  level: [{ required: true, message: '请选择培训级别', trigger: 'change' }],
  trainingDate: [{ required: true, message: '请选择培训日期', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  instructor: [{ required: true, message: '请输入讲师姓名', trigger: 'blur' }],
  location: [{ required: true, message: '请输入培训地点', trigger: 'blur' }],
  maxCapacity: [{ required: true, message: '请输入最大人数', trigger: 'blur' }],
  status: [{ required: true, message: '请选择培训状态', trigger: 'change' }],
  description: [{ required: true, message: '请输入培训简介', trigger: 'blur' }]
}

onMounted(() => {
  loadTrainings()
})

const loadTrainings = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.value.current,
      size: pagination.value.size,
      keyword: searchKeyword.value,
      ...filterForm.value
    }
    const res = await getTrainingPage(params)
    trainingList.value = res.data.records
    pagination.value.total = res.data.total
  } catch (error) {
    ElMessage.error('加载培训列表失败')
  } finally {
    loading.value = false
  }
}

const showDialog = (type, row = null) => {
  dialogType.value = type
  if (row) {
    // 字段映射：后端字段 -> 前端表单字段
    formData.value = {
      id: row.id,
      title: row.title || '',
      level: row.level || '',
      trainingDate: row.trainingDate || null,
      startTime: row.startTime || null,
      endTime: row.endTime || null,
      instructor: row.instructor || '',
      location: row.location || '',
      maxCapacity: row.capacity || 30,  // 后端是capacity，前端是maxCapacity
      status: row.status || 'UPCOMING',
      description: row.content || '',  // 后端是content，前端是description
      images: row.images || ''
    }
    imagePreview.value = row.images || ''
  }
  dialogVisible.value = true
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  formData.value = {
    title: '',
    level: '',
    trainingDate: null,
    startTime: null,
    endTime: null,
    instructor: '',
    location: '',
    maxCapacity: 30,
    status: 'UPCOMING',
    description: '',
    images: ''
  }
  uploadType.value = 'file'
  imageUrlInput.value = ''
  imagePreview.value = ''
}

const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 字段映射：前端表单字段 -> 后端字段
        const submitData = {
          id: formData.value.id,
          title: formData.value.title,
          level: formData.value.level,
          equipmentId: null,  // 如果需要关联设备，这里需要设置
          trainer: formData.value.instructor,
          trainingDate: formData.value.trainingDate ? dayjs(formData.value.trainingDate).format('YYYY-MM-DD') : null,
          startTime: formData.value.startTime,
          endTime: formData.value.endTime,
          location: formData.value.location,
          capacity: formData.value.maxCapacity,
          content: formData.value.description,
          requirements: null,  // 如果需要要求，需要添加表单字段
          status: formData.value.status,
          images: formData.value.images
        }
        
        if (dialogType.value === 'add') {
          await createTraining(submitData)
          ElMessage.success('创建成功')
        } else {
          await updateTraining(submitData.id, submitData)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        loadTrainings()
      } catch (error) {
        console.error('提交错误:', error)
        ElMessage.error(error.response?.data?.message || error.message || '操作失败')
      }
    }
  })
}

const deleteTraining = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个培训吗？', '提示', {
      type: 'warning'
    })
    await deleteTrainingApi(id)
    ElMessage.success('删除成功')
    loadTrainings()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const viewEnrollments = async (training) => {
  try {
    const res = await getTrainingEnrollments(training.id)
    enrollmentList.value = res.data || []
    enrollmentDialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载学员名单失败')
  }
}

// 审核通过
const handleApprove = async (enrollment) => {
  try {
    await approveEnrollment(enrollment.id)
    ElMessage.success('审核通过')
    // 重新加载学员名单
    const res = await getTrainingEnrollments(enrollment.trainingId)
    enrollmentList.value = res.data || []
  } catch (error) {
    ElMessage.error('审核失败')
  }
}

// 拒绝报名
const handleReject = async (enrollment) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝报名', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.+/,
      inputErrorMessage: '请输入拒绝原因'
    })
    await rejectEnrollment(enrollment.id, reason)
    ElMessage.success('已拒绝报名')
    // 重新加载学员名单
    const res = await getTrainingEnrollments(enrollment.trainingId)
    enrollmentList.value = res.data || []
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 审批取消申请
const handleApproveCancellation = async (enrollment) => {
  try {
    await ElMessageBox.confirm('确定同意该学员取消报名吗？', '提示', {
      type: 'warning'
    })
    await approveEnrollment(enrollment.id) // 复用审核接口，传递特殊参数
    ElMessage.success('已同意取消申请')
    const res = await getTrainingEnrollments(enrollment.trainingId)
    enrollmentList.value = res.data || []
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleRejectCancellation = async (enrollment) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝取消申请', {
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    await rejectEnrollment(enrollment.id, reason)
    ElMessage.success('已拒绝取消申请')
    const res = await getTrainingEnrollments(enrollment.trainingId)
    enrollmentList.value = res.data || []
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 批准请假
const handleApproveLeave = async (enrollment) => {
  try {
    await ElMessageBox.confirm('确定批准该学员请假吗？', '提示', {
      type: 'info'
    })
    await approveEnrollment(enrollment.id)
    ElMessage.success('已批准请假')
    const res = await getTrainingEnrollments(enrollment.trainingId)
    enrollmentList.value = res.data || []
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleRejectLeave = async (enrollment) => {
  try {
    const { value: reason } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝请假申请', {
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    await rejectEnrollment(enrollment.id, reason)
    ElMessage.success('已拒绝请假申请')
    const res = await getTrainingEnrollments(enrollment.trainingId)
    enrollmentList.value = res.data || []
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 获取报名状态文本
const getEnrollmentStatusText = (status) => {
  const statusMap = {
    'ENROLLED': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝',
    'CANCEL_PENDING': '申请取消中',
    'CANCELLED': '已取消',
    'LEAVE_PENDING': '请假申请中',
    'APPROVED_LEAVE': '请假已批准',
    'ATTENDED': '已签到',
    'PASSED': '已完成'
  }
  return statusMap[status] || status
}

// 获取报名状态类型
const getEnrollmentStatusType = (status) => {
  const typeMap = {
    'ENROLLED': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger',
    'CANCEL_PENDING': 'warning',
    'CANCELLED': 'info',
    'LEAVE_PENDING': 'warning',
    'APPROVED_LEAVE': 'info',
    'ATTENDED': 'primary',
    'PASSED': 'success'
  }
  return typeMap[status] || ''
}

const getLevelType = (level) => {
  const typeMap = {
    '基础': '',
    '中级': 'warning',
    '高级': 'danger'
  }
  return typeMap[level] || ''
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
  return statusMap[status] || '未知'
}

const getEnrollmentPercentage = (training) => {
  return Math.round((training.enrolledCount / training.maxCapacity) * 100)
}

const getProgressColor = (training) => {
  const percentage = getEnrollmentPercentage(training)
  if (percentage >= 90) return '#f56c6c'
  if (percentage >= 70) return '#e6a23c'
  return '#67c23a'
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD') : '-'
}

const formatDateTime = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

// 图片上传前验证
const beforeImageUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB！')
    return false
  }
  
  // 创建本地预览
  const reader = new FileReader()
  reader.onload = (e) => {
    imagePreview.value = e.target.result
  }
  reader.readAsDataURL(file)
  
  return true
}

// 处理图片上传
const handleImageUpload = async ({ file }) => {
  try {
    const res = await uploadFile(file)
    if (res.code === 200) {
      formData.value.images = res.data
      imagePreview.value = res.data
      ElMessage.success('图片上传成功')
    } else {
      ElMessage.error('图片上传失败: ' + res.message)
    }
  } catch (error) {
    ElMessage.error('图片上传失败: ' + error.message)
  }
}

// 从搜索引擎URL中提取真实图片地址
const extractImageUrl = () => {
  if (!imageUrlInput.value) {
    ElMessage.warning('请先粘贴URL')
    return
  }
  
  const url = imageUrlInput.value.trim()
  
  try {
    const urlObj = new URL(url)
    
    // 必应图片搜索
    if (url.includes('bing.com') && url.includes('mediaurl=')) {
      const params = new URLSearchParams(urlObj.search)
      const mediaUrl = params.get('mediaurl')
      if (mediaUrl) {
        const decodedUrl = decodeURIComponent(mediaUrl)
        imageUrlInput.value = decodedUrl
        formData.value.images = decodedUrl
        imagePreview.value = decodedUrl
        ElMessage.success('已提取必应图片地址！预览已更新')
        return
      }
    }
    
    // 百度图片搜索
    if (url.includes('baidu.com') && url.includes('objURL=')) {
      const params = new URLSearchParams(urlObj.search)
      const objUrl = params.get('objURL')
      if (objUrl) {
        const decodedUrl = decodeURIComponent(objUrl)
        imageUrlInput.value = decodedUrl
        formData.value.images = decodedUrl
        imagePreview.value = decodedUrl
        ElMessage.success('已提取百度图片地址！预览已更新')
        return
      }
    }
    
    // 如果已经是图片直链
    if (/\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(urlObj.pathname)) {
      formData.value.images = url
      imagePreview.value = url
      ElMessage.success('已识别为图片直链，预览已更新')
      return
    }
    
    ElMessage.warning('无法从该URL提取图片地址，请确保是搜索引擎的图片页面URL')
  } catch (error) {
    ElMessage.error('URL格式错误')
  }
}

// 设置图片URL
const setImageUrl = () => {
  if (!imageUrlInput.value) {
    ElMessage.warning('请输入图片URL')
    return
  }
  
  const url = imageUrlInput.value.trim()
  
  if (!url.startsWith('http://') && !url.startsWith('https://')) {
    ElMessage.warning('请输入有效的URL，必须以http://或https://开头')
    return
  }
  
  if (!/\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(url)) {
    ElMessage.warning('URL必须以图片格式结尾（.jpg、.png、.gif等），请使用"提取"按钮从搜索页面提取')
    return
  }
  
  formData.value.images = url
  imagePreview.value = url
  imageUrlInput.value = ''
  ElMessage.success('图片URL设置成功，预览已更新')
}

// 处理图片URL
const getImageUrl = (path) => {
  if (!path) return '/placeholder-training.png'
  return path
}

// 获取培训图片
const getTrainingImage = (training) => {
  if (training && training.images) {
    try {
      // 尝试作为 JSON 数组解析
      const images = JSON.parse(training.images)
      if (Array.isArray(images) && images.length > 0) {
        return images[0]
      }
    } catch {
      // 如果解析失败，直接返回字符串
      return training.images
    }
  }
  return '/placeholder-training.png'
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.admin-training {
  .toolbar {
    @include flex-between;
    margin-bottom: $spacing-lg;
    padding: $spacing-md;
    background: $white;
    border-radius: $radius-lg;
    
    .toolbar-left {
      @include flex-vertical-center;
      gap: $spacing-sm;
    }
  }
  
  .filter-bar {
    padding: $spacing-md;
    background: $white;
    border-radius: $radius-lg;
    margin-bottom: $spacing-lg;
    
    .filter-label {
      font-size: $font-sm;
      color: $text-secondary;
    }
  }
  
  .table-container {
    background: $white;
    border-radius: $radius-lg;
    padding: $spacing-md;
    
    .table-image {
      display: flex;
      align-items: center;
      justify-content: center;
      
      img {
        width: 60px;
        height: 60px;
        object-fit: cover;
        border-radius: $radius-md;
        border: 1px solid $gray-200;
      }
      
      .no-image {
        font-size: $font-xs;
        color: $gray-400;
      }
    }
    
    .enrollment-info {
      span {
        display: block;
        font-size: $font-xs;
        margin-bottom: 4px;
      }
    }
  }
  
  .pagination-wrapper {
    margin-top: $spacing-lg;
    @include flex-center;
  }
}

// 图片上传样式
.image-upload-wrapper {
  .image-preview {
    position: relative;
    width: 200px;
    
    img {
      width: 100%;
      height: auto;
      border-radius: $radius-md;
      border: 1px solid $gray-300;
    }
    
    .image-actions {
      margin-top: $spacing-sm;
    }
  }
  
  .upload-options {
    .upload-type-selector {
      margin-bottom: $spacing-md;
    }
    
    .url-input-wrapper {
      margin-top: $spacing-md;
    }
  }
}
</style>