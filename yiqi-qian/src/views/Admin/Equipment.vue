<template>
  <div class="admin-equipment">
    <!-- 顶部操作栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" :icon="Plus" @click="showDialog('add')">
          添加设备
        </el-button>
        <el-button :icon="Upload">批量导入</el-button>
        <el-button :icon="Download">导出数据</el-button>
      </div>
      <div class="toolbar-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索设备名称、型号..."
          :prefix-icon="Search"
          style="width: 300px"
          clearable
          @change="loadEquipments"
        />
      </div>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-bar">
      <el-space wrap>
        <span class="filter-label">分类：</span>
        <el-select v-model="filterForm.categoryId" placeholder="全部分类" clearable @change="loadEquipments">
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.categoryName"
            :value="cat.id"
          />
        </el-select>

        <span class="filter-label">状态：</span>
        <el-select v-model="filterForm.status" placeholder="全部状态" clearable @change="loadEquipments">
          <el-option label="可用" value="AVAILABLE" />
          <el-option label="使用中" value="IN_USE" />
          <el-option label="维护中" value="MAINTENANCE" />
          <el-option label="故障" value="FAULT" />
          <el-option label="下线" value="OFFLINE" />
        </el-select>

        <span class="filter-label">学院：</span>
        <el-select v-model="filterForm.college" placeholder="全部学院" clearable @change="loadEquipments">
          <el-option
            v-for="college in colleges"
            :key="college"
            :label="college"
            :value="college"
          />
        </el-select>
      </el-space>
    </div>

    <!-- 设备列表 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="equipmentList"
        stripe
        style="width: 100%"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="设备信息" min-width="250">
          <template #default="{ row }">
            <div class="equipment-info">
              <img :src="getEquipmentImage(row)" class="equipment-thumb" />
              <div>
                <div class="equipment-name">{{ row.equipmentName }}</div>
                <div class="equipment-model">{{ row.model }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="120" />
        <el-table-column prop="college" label="所属学院" width="150" />
        <el-table-column prop="location" label="位置" width="150" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="使用情况" width="120">
          <template #default="{ row }">
            <div class="usage-info">
              <span>{{ row.reservationCount || 0 }} 次预约</span>
              <span>{{ row.viewCount || 0 }} 次浏览</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="showDialog('view', row)">
              查看
            </el-button>
            <el-button type="primary" link @click="showDialog('edit', row)">
              编辑
            </el-button>
            <el-button type="warning" link @click="showFeeDialog(row.id)">
              价格
            </el-button>
            <el-button type="danger" link @click="deleteEquipment(row.id)">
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
          @current-change="loadEquipments"
          @size-change="loadEquipments"
        />
      </div>
    </div>

    <!-- 设备对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="800px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        :disabled="dialogType === 'view'"
      >
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="设备名称" prop="equipmentName">
              <el-input v-model="formData.equipmentName" placeholder="请输入设备名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备型号" prop="model">
              <el-input v-model="formData.model" placeholder="请输入设备型号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备分类" prop="categoryId">
              <el-select v-model="formData.categoryId" placeholder="选择分类" style="width: 100%">
                <el-option
                  v-for="cat in categories"
                  :key="cat.id"
                  :label="cat.categoryName"
                  :value="cat.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="生产厂家" prop="manufacturer">
              <el-input v-model="formData.manufacturer" placeholder="请输入生产厂家" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属学院" prop="college">
              <el-select v-model="formData.college" placeholder="选择学院" style="width: 100%">
                <el-option
                  v-for="college in colleges"
                  :key="college"
                  :label="college"
                  :value="college"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备位置" prop="location">
              <el-input v-model="formData.location" placeholder="请输入设备位置" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备状态" prop="status">
              <el-select v-model="formData.status" placeholder="选择状态" style="width: 100%">
                <el-option label="可用" value="AVAILABLE" />
                <el-option label="使用中" value="IN_USE" />
                <el-option label="维护中" value="MAINTENANCE" />
                <el-option label="故障" value="FAULT" />
                <el-option label="下线" value="OFFLINE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="购置日期" prop="purchaseDate">
              <el-date-picker
                v-model="formData.purchaseDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系人" prop="contactPerson">
              <el-input v-model="formData.contactPerson" placeholder="请输入联系人姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="contactPhone">
              <el-input v-model="formData.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="设备图片" prop="images">
              <div class="image-upload-wrapper">
                <!-- 图片预览 -->
                <div v-if="imagePreview" class="image-preview">
                  <img :src="getImageUrl(imagePreview)" alt="设备图片" />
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
          </el-col>
          <el-col :span="24">
            <el-form-item label="设备简介" prop="description">
              <el-input
                v-model="formData.description"
                type="textarea"
                :rows="3"
                placeholder="请输入设备简介"
              />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="技术规格" prop="specifications">
              <el-input
                v-model="formData.specifications"
                type="textarea"
                :rows="3"
                placeholder="请输入技术规格"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer v-if="dialogType !== 'view'">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>

    <!-- 价格设置对话框 -->
    <el-dialog
      v-model="feeDialogVisible"
      title="设置收费标准"
      width="700px"
      @close="resetFeeList"
    >
      <div class="fee-setting">
        <el-alert
          title="提示"
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        >
          可以为校内和校外用户设置不同的收费标准，如果单价为0或不设置则表示免费
        </el-alert>
        
        <div v-for="(fee, index) in feeList" :key="index" class="fee-item">
          <h4>{{ fee.userType === 'INTERNAL' ? '校内用户' : '校外用户' }}</h4>
          <el-form label-width="120px">
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="计费类型">
                  <el-select v-model="fee.chargeType" placeholder="选择计费类型">
                    <el-option label="按小时" value="HOUR" />
                    <el-option label="按样品" value="SAMPLE" />
                    <el-option label="按次" value="TIMES" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="单价（元）">
                  <el-input-number
                    v-model="fee.unitPrice"
                    :min="0"
                    :precision="2"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="单位">
                  <el-input v-model="fee.unit" placeholder="如：小时、次、样品" />
                </el-form-item>
              </el-col>
              <el-col :span="12" v-if="fee.chargeType === 'HOUR'">
                <el-form-item label="最低计费时长">
                  <el-input-number
                    v-model="fee.minChargeTime"
                    :min="0"
                    placeholder="分钟"
                    style="width: 100%"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="24">
                <el-form-item label="收费说明">
                  <el-input
                    v-model="fee.description"
                    type="textarea"
                    :rows="2"
                    placeholder="可选，如特殊说明"
                  />
                </el-form-item>
              </el-col>
            </el-row>
          </el-form>
        </div>
      </div>
      <template #footer>
        <el-button @click="feeDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveFeeSettings">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Plus, Upload, Download, Search
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getEquipmentPage, createEquipment, updateEquipment, deleteEquipment as deleteEquipmentApi } from '@/api/equipment'
import { getTopCategories } from '@/api/category'
import { getEquipmentFeeList, saveBatchFee } from '@/api/equipmentFee'
import { uploadFile } from '@/api/file'

const loading = ref(false)
const dialogVisible = ref(false)
const feeDialogVisible = ref(false)
const dialogType = ref('add')
const searchKeyword = ref('')
const formRef = ref(null)
const currentEquipmentId = ref(null)
const uploadType = ref('file') // 'file' 或 'url'
const imageUrlInput = ref('')

const categories = ref([])
const equipmentList = ref([])
const feeList = ref([
  {
    userType: 'INTERNAL',
    chargeType: 'HOUR',
    unitPrice: 0,
    unit: '小时',
    minChargeTime: 30,
    description: '',
    isActive: 1
  },
  {
    userType: 'EXTERNAL',
    chargeType: 'HOUR',
    unitPrice: 0,
    unit: '小时',
    minChargeTime: 60,
    description: '',
    isActive: 1
  }
])

const colleges = [
  '机械工程学院',
  '电气工程学院',
  '化学化工学院',
  '物理科学与工程技术学院',
  '生命科学与技术学院',
  '资源环境与材料学院'
]

const filterForm = ref({
  categoryId: null,
  status: null,
  college: null
})

const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

const formData = ref({
  equipmentName: '',
  model: '',
  categoryId: null,
  manufacturer: '',
  college: '',
  location: '',
  status: 'AVAILABLE',
  purchaseDate: null,
  contactPerson: '',
  contactPhone: '',
  description: '',
  specifications: '',
  images: ''
})

// 图片预览URL（用于显示，不保存到数据库）
const imagePreview = ref('')

const formRules = {
  equipmentName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  model: [{ required: true, message: '请输入设备型号', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择设备分类', trigger: 'change' }],
  college: [{ required: true, message: '请选择所属学院', trigger: 'change' }],
  location: [{ required: true, message: '请输入设备位置', trigger: 'blur' }],
  status: [{ required: true, message: '请选择设备状态', trigger: 'change' }]
}

const dialogTitle = computed(() => {
  const titles = {
    add: '添加设备',
    edit: '编辑设备',
    view: '查看设备'
  }
  return titles[dialogType.value]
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
      ...filterForm.value
    }
    const res = await getEquipmentPage(params)
    equipmentList.value = res.data.records
    pagination.value.total = res.data.total
  } catch (error) {
    ElMessage.error('加载设备列表失败')
  } finally {
    loading.value = false
  }
}

const showDialog = (type, row = null) => {
  dialogType.value = type
  if (row) {
    formData.value = { ...row }
    imagePreview.value = row.images || ''
  }
  dialogVisible.value = true
}

// 图片上传前验证和预览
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
  
  // 创建本地预览（仅用于显示）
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
      // 上传成功后，设置真实的服务器路径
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
    // 尝试解析URL
    const urlObj = new URL(url)
    
    // 必应图片搜索 - 从mediaurl参数提取
    if (url.includes('bing.com') && url.includes('mediaurl=')) {
      const params = new URLSearchParams(urlObj.search)
      const mediaUrl = params.get('mediaurl')
      if (mediaUrl) {
        const decodedUrl = decodeURIComponent(mediaUrl)
        imageUrlInput.value = decodedUrl
        // 自动显示预览
        formData.value.images = decodedUrl
        imagePreview.value = decodedUrl
        ElMessage.success('已提取必应图片地址！预览已更新')
        return
      }
    }
    
    // 百度图片搜索 - 从objURL参数提取
    if (url.includes('baidu.com') && url.includes('objURL=')) {
      const params = new URLSearchParams(urlObj.search)
      const objUrl = params.get('objURL')
      if (objUrl) {
        const decodedUrl = decodeURIComponent(objUrl)
        imageUrlInput.value = decodedUrl
        // 自动显示预览
        formData.value.images = decodedUrl
        imagePreview.value = decodedUrl
        ElMessage.success('已提取百度图片地址！预览已更新')
        return
      }
    }
    
    // 如果已经是图片直链（以图片格式结尾）
    if (/\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(urlObj.pathname)) {
      // 自动显示预览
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
  
  // 简单验证URL格式
  if (!url.startsWith('http://') && !url.startsWith('https://')) {
    ElMessage.warning('请输入有效的URL，必须以http://或https://开头')
    return
  }
  
  // 检查是否是图片直链
  if (!/\.(jpg|jpeg|png|gif|webp|bmp)$/i.test(url)) {
    ElMessage.warning('URL必须以图片格式结尾（.jpg、.png、.gif等），请使用"提取"按钮从搜索页面提取')
    return
  }
  
  // 设置URL并显示预览
  formData.value.images = url
  imagePreview.value = url
  imageUrlInput.value = ''
  ElMessage.success('图片URL设置成功，预览已更新')
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  formData.value = {
    equipmentName: '',
    model: '',
    categoryId: null,
    manufacturer: '',
    college: '',
    location: '',
    status: 'AVAILABLE',
    purchaseDate: null,
    contactPerson: '',
    contactPhone: '',
    description: '',
    specifications: '',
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
        if (dialogType.value === 'add') {
          await createEquipment(formData.value)
          ElMessage.success('添加成功')
        } else {
          await updateEquipment(formData.value.id, formData.value)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        loadEquipments()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      }
    }
  })
}

const deleteEquipment = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个设备吗？', '提示', {
      type: 'warning'
    })
    await deleteEquipmentApi(id)
    ElMessage.success('删除成功')
    loadEquipments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const getEquipmentImage = (equipment) => {
  // 使用images字段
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

// 显示价格设置对话框
const showFeeDialog = async (equipmentId) => {
  currentEquipmentId.value = equipmentId
  try {
    const res = await getEquipmentFeeList(equipmentId)
    if (res.data && res.data.length > 0) {
      feeList.value = res.data
    } else {
      // 如果没有收费标准，使用默认值
      resetFeeList()
    }
  } catch (error) {
    resetFeeList()
  }
  feeDialogVisible.value = true
}

// 重置收费列表
const resetFeeList = () => {
  feeList.value = [
    {
      userType: 'INTERNAL',
      chargeType: 'HOUR',
      unitPrice: 0,
      unit: '小时',
      minChargeTime: 30,
      description: '',
      isActive: 1
    },
    {
      userType: 'EXTERNAL',
      chargeType: 'HOUR',
      unitPrice: 0,
      unit: '小时',
      minChargeTime: 60,
      description: '',
      isActive: 1
    }
  ]
}

// 保存收费设置
const saveFeeSettings = async () => {
  try {
    // 过滤掉单价为0的项（表示免费）
    const validFees = feeList.value.filter(fee => fee.unitPrice > 0)
    await saveBatchFee(currentEquipmentId.value, validFees)
    ElMessage.success('保存成功')
    feeDialogVisible.value = false
  } catch (error) {
    ElMessage.error('保存失败')
  }
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.admin-equipment {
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
    
    .equipment-info {
      @include flex-vertical-center;
      gap: $spacing-md;
      
      .equipment-thumb {
        width: 60px;
        height: 45px;
        border-radius: $radius-sm;
        object-fit: cover;
      }
      
      .equipment-name {
        font-weight: $font-medium;
        margin-bottom: 4px;
      }
      
      .equipment-model {
        font-size: $font-xs;
        color: $text-tertiary;
      }
    }
    
    .usage-info {
      display: flex;
      flex-direction: column;
      gap: 4px;
      font-size: $font-xs;
      color: $text-tertiary;
    }
  }
  
  .pagination-wrapper {
    margin-top: $spacing-lg;
    @include flex-center;
  }
}

.fee-setting {
  .fee-item {
    padding: $spacing-lg;
    background: $gray-50;
    border-radius: $radius-md;
    margin-bottom: $spacing-md;
    
    h4 {
      font-size: $font-lg;
      font-weight: $font-semibold;
      margin-bottom: $spacing-md;
      color: $primary-color;
    }
  }
}

// 图片上传样式
.image-upload-wrapper {
  .image-preview {
    position: relative;
    display: inline-block;
    
    img {
      width: 300px;
      height: 200px;
      object-fit: cover;
      border-radius: $radius-md;
      border: 1px solid $gray-300;
    }
    
    .image-actions {
      margin-top: $spacing-sm;
      text-align: center;
    }
  }
  
  .upload-options {
    .upload-type-selector {
      margin-bottom: $spacing-md;
      display: block;
    }
    
    .image-uploader {
      :deep(.el-upload) {
        width: 100%;
      }
    }
    
    .url-input-wrapper {
      .el-upload__tip {
        margin-top: $spacing-sm;
        color: $text-tertiary;
        font-size: $font-xs;
      }
    }
  }
  
  .el-upload__tip {
    margin-top: $spacing-sm;
    color: $text-tertiary;
    font-size: $font-xs;
  }
}
</style>