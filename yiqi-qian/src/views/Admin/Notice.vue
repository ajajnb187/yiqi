<template>
  <div class="admin-notice">
    <!-- 顶部操作栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" :icon="Plus" @click="showDialog('add')">
          发布通知
        </el-button>
        <el-button :icon="Delete" @click="batchDelete">批量删除</el-button>
      </div>
      <div class="toolbar-right">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索通知标题..."
          :prefix-icon="Search"
          style="width: 300px"
          clearable
          @change="loadNotices"
        />
      </div>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-bar">
      <el-space wrap>
        <span class="filter-label">通知类型：</span>
        <el-select v-model="filterForm.noticeType" placeholder="全部类型" clearable @change="loadNotices">
          <el-option label="系统公告" value="SYSTEM" />
          <el-option label="设备通知" value="EQUIPMENT" />
          <el-option label="培训通知" value="TRAINING" />
          <el-option label="重要公告" value="IMPORTANT" />
        </el-select>

        <span class="filter-label">优先级：</span>
        <el-select v-model="filterForm.priority" placeholder="全部优先级" clearable @change="loadNotices">
          <el-option label="普通" value="NORMAL" />
          <el-option label="重要" value="HIGH" />
        </el-select>
      </el-space>
    </div>

    <!-- 通知列表 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="noticeList"
        stripe
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="通知标题" min-width="250" show-overflow-tooltip />
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.noticeType)">{{ getTypeText(row.noticeType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优先级" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.priority === 'HIGH'" type="danger">重要</el-tag>
            <el-tag v-else type="info">普通</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisher" label="发布者" width="120" />
        <el-table-column label="发布时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.publishTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="viewCount" label="浏览次数" width="100" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="showDialog('view', row)">
              查看
            </el-button>
            <el-button type="primary" link @click="showDialog('edit', row)">
              编辑
            </el-button>
            <el-button type="danger" link @click="deleteNotice(row.id)">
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
          @current-change="loadNotices"
          @size-change="loadNotices"
        />
      </div>
    </div>

    <!-- 通知对话框 -->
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
        <el-form-item label="通知标题" prop="title">
          <el-input v-model="formData.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="通知类型" prop="noticeType">
              <el-select v-model="formData.noticeType" placeholder="选择类型" style="width: 100%">
                <el-option label="系统公告" value="SYSTEM" />
                <el-option label="设备通知" value="EQUIPMENT" />
                <el-option label="培训通知" value="TRAINING" />
                <el-option label="重要公告" value="IMPORTANT" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="优先级" prop="priority">
              <el-select v-model="formData.priority" placeholder="选择优先级" style="width: 100%">
                <el-option label="普通" value="NORMAL" />
                <el-option label="重要" value="HIGH" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="发布时间" prop="publishTime">
              <el-date-picker
                v-model="formData.publishTime"
                type="datetime"
                placeholder="选择时间"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="通知摘要" prop="summary">
          <el-input
            v-model="formData.summary"
            type="textarea"
            :rows="2"
            placeholder="请输入通知摘要"
          />
        </el-form-item>
        <el-form-item label="通知内容" prop="content">
          <el-input
            v-model="formData.content"
            type="textarea"
            :rows="8"
            placeholder="请输入通知内容"
          />
        </el-form-item>
      </el-form>
      <template #footer v-if="dialogType !== 'view'">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitForm">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  Plus, Delete, Search
} from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNoticePage, createNotice, updateNotice, deleteNotice as deleteNoticeApi, batchDeleteNotice } from '@/api/notice'
import dayjs from 'dayjs'

const loading = ref(false)
const dialogVisible = ref(false)
const dialogType = ref('add')
const searchKeyword = ref('')
const formRef = ref(null)
const selectedRows = ref([])

const noticeList = ref([])

const filterForm = ref({
  noticeType: null,
  priority: null
})

const pagination = ref({
  current: 1,
  size: 10,
  total: 0
})

const formData = ref({
  title: '',
  noticeType: '',
  priority: 'NORMAL',
  publishTime: new Date(),
  summary: '',
  content: ''
})

const formRules = {
  title: [{ required: true, message: '请输入通知标题', trigger: 'blur' }],
  noticeType: [{ required: true, message: '请选择通知类型', trigger: 'change' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }],
  summary: [{ required: true, message: '请输入通知摘要', trigger: 'blur' }],
  content: [{ required: true, message: '请输入通知内容', trigger: 'blur' }]
}

const dialogTitle = computed(() => {
  const titles = {
    add: '发布通知',
    edit: '编辑通知',
    view: '查看通知'
  }
  return titles[dialogType.value]
})

onMounted(() => {
  loadNotices()
})

const loadNotices = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.value.current,
      size: pagination.value.size,
      keyword: searchKeyword.value,
      ...filterForm.value
    }
    const res = await getNoticePage(params)
    noticeList.value = res.data.records
    pagination.value.total = res.data.total
  } catch (error) {
    ElMessage.error('加载通知列表失败')
  } finally {
    loading.value = false
  }
}

const showDialog = (type, row = null) => {
  dialogType.value = type
  if (row) {
    formData.value = { ...row }
  }
  dialogVisible.value = true
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  formData.value = {
    title: '',
    noticeType: '',
    priority: 'NORMAL',
    publishTime: new Date(),
    summary: '',
    content: ''
  }
}

const submitForm = () => {
  formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          // 发布通知时标记为已发布
          const noticeData = {
            ...formData.value,
            isPublished: 1
          }
          await createNotice(noticeData)
          ElMessage.success('发布成功')
        } else {
          await updateNotice(formData.value.id, formData.value)
          ElMessage.success('修改成功')
        }
        dialogVisible.value = false
        resetForm()
        loadNotices()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      }
    }
  })
}

const deleteNotice = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条通知吗？', '提示', {
      type: 'warning'
    })
    await deleteNoticeApi(id)
    ElMessage.success('删除成功')
    loadNotices()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSelectionChange = (rows) => {
  selectedRows.value = rows
}

const batchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请先选择要删除的通知')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedRows.value.length} 条通知吗？`, '提示', {
      type: 'warning'
    })
    // 批量删除逻辑
    const ids = selectedRows.value.map(row => row.id)
    await batchDeleteNotice(ids)
    ElMessage.success('批量删除成功')
    loadNotices()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
    }
  }
}

const getTypeTag = (noticeType) => {
  const tagMap = {
    'SYSTEM': 'primary',
    'EQUIPMENT': 'success',
    'TRAINING': 'warning',
    'IMPORTANT': 'danger'
  }
  return tagMap[noticeType] || 'info'
}

const getTypeText = (noticeType) => {
  const typeMap = {
    'SYSTEM': '系统公告',
    'EQUIPMENT': '设备通知',
    'TRAINING': '培训通知',
    'IMPORTANT': '重要公告'
  }
  return typeMap[noticeType] || '未知'
}

const formatDateTime = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.admin-notice {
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
  }
  
  .pagination-wrapper {
    margin-top: $spacing-lg;
    @include flex-center;
  }
}
</style>