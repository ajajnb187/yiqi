<template>
  <div class="admin-user">
    <!-- 顶部操作栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" :icon="Plus" @click="showDialog('add')">
          添加用户
        </el-button>
        <el-button :icon="Upload">批量导入</el-button>
        <el-button :icon="Download">导出数据</el-button>
      </div>
      <div class="toolbar-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名、姓名、手机号..."
          :prefix-icon="Search"
          style="width: 300px"
          clearable
          @change="loadUsers"
        />
      </div>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-bar">
      <el-space wrap>
        <span class="filter-label">用户类别：</span>
        <el-select v-model="filterForm.userCategory" placeholder="全部类别" clearable @change="handleCategoryChange">
          <el-option label="校内用户" value="INTERNAL" />
          <el-option label="校外用户" value="EXTERNAL" />
        </el-select>

        <span class="filter-label">身份类型：</span>
        <el-select v-model="filterForm.identityType" placeholder="全部身份" clearable @change="loadUsers">
          <el-option-group label="校内用户">
            <el-option label="教师" value="TEACHER" />
            <el-option label="学生" value="STUDENT" />
            <el-option label="科研人员" value="RESEARCHER" />
            <el-option label="博士后" value="POSTDOC" />
            <el-option label="管理员" value="ADMIN" />
          </el-option-group>
          <el-option-group label="校外用户">
            <el-option label="校外用户" value="EXTERNAL" />
          </el-option-group>
        </el-select>

        <span class="filter-label">学院：</span>
        <el-select v-model="filterForm.college" placeholder="全部学院" clearable @change="loadUsers">
          <el-option
            v-for="college in colleges"
            :key="college"
            :label="college"
            :value="college"
          />
        </el-select>

        <span class="filter-label">认证状态：</span>
        <el-select v-model="filterForm.isVerified" placeholder="全部状态" clearable @change="loadUsers">
          <el-option label="已认证" :value="true" />
          <el-option label="未认证" :value="false" />
        </el-select>
      </el-space>
    </div>

    <!-- 用户列表 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="userList"
        stripe
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="用户信息" min-width="200">
          <template #default="{ row }">
            <div class="user-info">
              <el-avatar :size="40">{{ row.realName?.charAt(0) }}</el-avatar>
              <div>
                <div class="user-name">{{ row.realName }}</div>
                <div class="username">@{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="身份类型" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ getIdentityText(row.identityType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="studentId" label="学号/工号" width="120" />
        <el-table-column prop="college" label="所属学院" min-width="150" />
        <el-table-column prop="phone" label="手机号" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column label="认证状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isVerified ? 'success' : 'warning'" size="small">
              {{ row.isVerified ? '已认证' : '未认证' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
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
            <el-button
              v-if="!row.isVerified"
              type="success"
              link
              @click="certifyUser(row.id)"
            >
              认证
            </el-button>
            <el-button type="danger" link @click="deleteUser(row.id)">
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
          @current-change="loadUsers"
          @size-change="loadUsers"
        />
      </div>
    </div>

    <!-- 用户对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="700px"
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
            <el-form-item label="用户名" prop="username">
              <el-input v-model="formData.username" placeholder="请输入用户名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="formData.realName" placeholder="请输入真实姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="formData.phone" placeholder="请输入手机号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="formData.email" placeholder="请输入邮箱" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="用户类别" prop="userCategory">
              <el-radio-group v-model="userCategory" @change="handleUserCategoryChange">
                <el-radio-button label="INTERNAL">校内用户</el-radio-button>
                <el-radio-button label="EXTERNAL">校外用户</el-radio-button>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="身份类型" prop="identityType">
              <el-select 
                v-model="formData.identityType" 
                placeholder="选择具体身份" 
                style="width: 100%"
                :disabled="!userCategory"
              >
                <el-option-group v-if="userCategory === 'INTERNAL'" label="校内身份">
                  <el-option label="🎓 教师" value="TEACHER" />
                  <el-option label="📚 学生" value="STUDENT" />
                  <el-option label="🔬 科研人员" value="RESEARCHER" />
                  <el-option label="🎯 博士后" value="POSTDOC" />
                  <el-option label="⚙️ 管理员" value="ADMIN" />
                </el-option-group>
                <el-option-group v-if="userCategory === 'EXTERNAL'" label="校外身份">
                  <el-option label="🏢 校外用户" value="EXTERNAL" />
                </el-option-group>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学号/工号" prop="studentId">
              <el-input v-model="formData.studentId" placeholder="请输入学号或工号" />
            </el-form-item>
          </el-col>
          <el-col :span="12" v-if="userCategory === 'INTERNAL'">
            <el-form-item label="所属学院" prop="college">
              <el-select 
                v-model="formData.college" 
                placeholder="选择学院" 
                style="width: 100%"
                clearable
              >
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
            <el-form-item label="认证状态">
              <el-switch v-model="formData.isVerified" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer v-if="dialogType !== 'view'">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">确定</el-button>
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
import { getUserPage, createUser, updateUserInfoAdmin, deleteUser as deleteUserApi, certifyUser as certifyUserApi } from '@/api/user'
import dayjs from 'dayjs'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogType = ref('add')
const searchKeyword = ref('')
const formRef = ref(null)

const userList = ref([])

const colleges = [
  '机械工程学院',
  '电气工程学院',
  '化学化工学院',
  '物理科学与工程技术学院',
  '生命科学与技术学院',
  '资源环境与材料学院'
]

const filterForm = ref({
  userCategory: null,  // 用户类别：INTERNAL/EXTERNAL
  identityType: null,
  college: null,
  isVerified: null
})

// 用户类别（编辑表单用）
const userCategory = ref('INTERNAL')

const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

const formData = ref({
  id: null,
  username: '',
  realName: '',
  phone: '',
  email: '',
  identityType: '',
  studentId: '',
  college: '',
  department: '',
  researchField: '',
  status: 1,
  isVerified: false
})

// 动态表单验证规则
const formRules = computed(() => ({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    // 手机号可以为空，但格式必须正确
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }],
  identityType: [{ required: true, message: '请选择身份类型', trigger: 'change' }],
  // 校外用户不需要填写学院
  college: userCategory.value === 'INTERNAL' 
    ? [{ required: true, message: '请选择所属学院', trigger: 'change' }]
    : []
}))

const dialogTitle = computed(() => {
  const titles = {
    add: '添加用户',
    edit: '编辑用户',
    view: '查看用户'
  }
  return titles[dialogType.value]
})

onMounted(() => {
  loadUsers()
})

const loadUsers = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.value.current,
      size: pagination.value.size,
      keyword: searchKeyword.value,
      ...filterForm.value
    }
    const res = await getUserPage(params)
    userList.value = res.data.records
    pagination.value.total = res.data.total
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const showDialog = (type, row = null) => {
  dialogType.value = type
  if (row) {
    formData.value = { ...row }
    // 转换isVerified：Integer (0/1) -> boolean
    formData.value.isVerified = row.isVerified === 1
    // 根据身份类型自动设置用户类别
    userCategory.value = row.identityType === 'EXTERNAL' ? 'EXTERNAL' : 'INTERNAL'
  } else {
    // 新增用户时默认为校内用户
    userCategory.value = 'INTERNAL'
  }
  dialogVisible.value = true
}

// 处理筛选条件中的用户类别变化
const handleCategoryChange = () => {
  // 当选择用户类别时，自动过滤身份类型
  if (filterForm.value.userCategory === 'EXTERNAL') {
    filterForm.value.identityType = 'EXTERNAL'
  } else if (filterForm.value.userCategory === 'INTERNAL') {
    // 清空身份类型，显示所有校内用户
    if (filterForm.value.identityType === 'EXTERNAL') {
      filterForm.value.identityType = null
    }
  }
  loadUsers()
}

// 处理编辑表单中的用户类别变化
const handleUserCategoryChange = (value) => {
  // 当切换用户类别时，自动调整身份类型
  if (value === 'EXTERNAL') {
    formData.value.identityType = 'EXTERNAL'
    // 清空校内用户相关信息
    formData.value.college = null
    formData.value.studentId = ''
  } else {
    // 切换到校内用户时，清空身份类型让用户重新选择
    if (formData.value.identityType === 'EXTERNAL') {
      formData.value.identityType = ''
    }
  }
  
  // 清除表单验证错误（重要！）
  if (formRef.value) {
    formRef.value.clearValidate()
  }
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  formData.value = {
    id: null,
    username: '',
    realName: '',
    phone: '',
    email: '',
    identityType: '',
    studentId: '',
    college: '',
    department: '',
    researchField: '',
    status: 1,
    isVerified: false
  }
  // 重置用户类别
  userCategory.value = 'INTERNAL'
}

const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        // 准备提交的数据
        const submitData = { ...formData.value }
        
        // 编辑时必须有id
        if (dialogType.value === 'edit' && !submitData.id) {
          ElMessage.error('用户ID不能为空')
          return
        }
        
        // 转换isVerified：boolean -> Integer (0/1)
        submitData.isVerified = submitData.isVerified ? 1 : 0
        
        // 校外用户清空学院和工号信息
        if (userCategory.value === 'EXTERNAL') {
          submitData.college = null
          submitData.studentId = null
        }
        
        // 手机号和邮箱空字符串转null
        if (!submitData.phone || submitData.phone.trim() === '') {
          submitData.phone = null
        }
        if (!submitData.email || submitData.email.trim() === '') {
          submitData.email = null
        }
        
        console.log('提交数据:', submitData)
        
        // 添加时移除id
        if (dialogType.value === 'add') {
          delete submitData.id
          await createUser(submitData)
          ElMessage.success('添加成功')
        } else {
          await updateUserInfoAdmin(submitData)
          ElMessage.success('修改成功')
        }
        
        dialogVisible.value = false
        loadUsers()
      } catch (error) {
        console.error('提交表单失败:', error)
        console.error('错误详情:', error.response)
        ElMessage.error(error.response?.data?.message || error.message || '操作失败')
      }
    }
  })
}

const certifyUser = async (id) => {
  try {
    await ElMessageBox.confirm('确定要认证这个用户吗？', '提示', {
      type: 'success'
    })
    await certifyUserApi(id)
    ElMessage.success('认证成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('认证失败')
    }
  }
}

const deleteUser = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个用户吗？', '提示', {
      type: 'warning'
    })
    await deleteUserApi(id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const getIdentityText = (type) => {
  const types = {
    'TEACHER': '🎓 教师',
    'STUDENT': '📚 学生',
    'RESEARCHER': '🔬 科研人员',
    'POSTDOC': '🎯 博士后',
    'ADMIN': '⚙️ 管理员',
    'EXTERNAL': '🏢 校外用户'
  }
  return types[type] || '未知'
}

// 判断是否为校内用户
const isInternalUser = (identityType) => {
  return identityType && identityType !== 'EXTERNAL'
}

const formatDateTime = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.admin-user {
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
    margin-bottom: $spacing-lg;
    padding: $spacing-md;
    background: $white;
    border-radius: $radius-lg;

    .filter-label {
      font-weight: 600;
      color: $text-primary;
    }
  }

  .user-info {
    display: flex;
    align-items: center;
    gap: $spacing-sm;

    .user-name {
      font-weight: 600;
      color: $text-primary;
    }

    .username {
      font-size: 12px;
      color: $text-secondary;
    }
  }

  .form-tip {
    margin-top: 8px;
    font-size: 12px;
    color: #faad14;
    line-height: 1.4;

    &::before {
      content: '💡 ';
    }
  }

  .table-container {
    background: $white;
    border-radius: $radius-lg;
    padding: $spacing-md;

    .pagination-wrapper {
      margin-top: $spacing-lg;
      display: flex;
      justify-content: flex-end;
    }
  }
}

:deep(.el-radio-button) {
  .el-radio-button__inner {
    padding: 8px 20px;
  }
}
</style>