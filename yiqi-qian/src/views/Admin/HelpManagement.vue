<template>
  <div class="help-management">
    <!-- 标签页切换 -->
    <el-tabs v-model="activeTab" type="card">
      <!-- 文档管理 -->
      <el-tab-pane label="文档管理" name="documents">
        <div class="toolbar">
          <div class="toolbar-left">
            <el-button type="primary" :icon="Plus" @click="showDialog('add')">
              新建文档
            </el-button>
            <el-button :icon="Delete" @click="batchDeleteDocs">批量删除</el-button>
          </div>
          <div class="toolbar-right">
            <el-select v-model="docFilter.docType" placeholder="文档类型" clearable style="width: 150px; margin-right: 10px" @change="loadDocuments">
              <el-option label="使用指南" value="GUIDE" />
              <el-option label="常见问题" value="FAQ" />
              <el-option label="视频教程" value="VIDEO" />
              <el-option label="文档下载" value="DOWNLOAD" />
              <el-option label="规章制度" value="RULE" />
            </el-select>
            <el-input
              v-model="docFilter.keyword"
              placeholder="搜索标题或内容..."
              :prefix-icon="Search"
              style="width: 300px"
              clearable
              @change="loadDocuments"
            />
          </div>
        </div>

        <el-table
          v-loading="loading"
          :data="documentList"
          stripe
          @selection-change="handleDocSelection"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
          <el-table-column label="类型" width="120">
            <template #default="{ row }">
              <el-tag :type="getDocTypeTag(row.docType)">{{ getDocTypeText(row.docType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="category" label="分类" width="120" />
          <el-table-column prop="sortOrder" label="排序" width="80" />
          <el-table-column prop="viewCount" label="浏览量" width="100" />
          <el-table-column label="发布状态" width="100">
            <template #default="{ row }">
              <el-switch
                v-model="row.isPublished"
                :active-value="1"
                :inactive-value="0"
                @change="togglePublish(row)"
              />
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="showDialog('view', row)">
                查看
              </el-button>
              <el-button type="primary" link @click="showDialog('edit', row)">
                编辑
              </el-button>
              <el-button type="danger" link @click="deleteDoc(row.id)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="docPagination.current"
            v-model:page-size="docPagination.size"
            :total="docPagination.total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="loadDocuments"
            @size-change="loadDocuments"
          />
        </div>
      </el-tab-pane>

      <!-- 反馈管理 -->
      <el-tab-pane label="反馈管理" name="feedback">
        <div class="toolbar">
          <div class="toolbar-left">
            <el-select v-model="feedbackFilter.status" placeholder="状态" clearable style="width: 150px; margin-right: 10px" @change="loadFeedbacks">
              <el-option label="待处理" value="PENDING" />
              <el-option label="处理中" value="PROCESSING" />
              <el-option label="已完成" value="COMPLETED" />
              <el-option label="已关闭" value="CLOSED" />
            </el-select>
            <el-select v-model="feedbackFilter.feedbackType" placeholder="类型" clearable style="width: 150px; margin-right: 10px" @change="loadFeedbacks">
              <el-option label="使用咨询" value="USAGE" />
              <el-option label="功能建议" value="SUGGESTION" />
              <el-option label="Bug反馈" value="BUG" />
              <el-option label="其他" value="OTHER" />
            </el-select>
          </div>
          <div class="toolbar-right">
            <el-input
              v-model="feedbackFilter.keyword"
              placeholder="搜索反馈内容..."
              :prefix-icon="Search"
              style="width: 300px"
              clearable
              @change="loadFeedbacks"
            />
          </div>
        </div>

        <el-table
          v-loading="loadingFeedback"
          :data="feedbackList"
          stripe
        >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
          <el-table-column label="类型" width="120">
            <template #default="{ row }">
              <el-tag>{{ getFeedbackTypeText(row.feedbackType) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getStatusTag(row.status)">{{ getStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="contactInfo" label="联系方式" width="150" />
          <el-table-column label="提交时间" width="160">
            <template #default="{ row }">
              {{ formatDateTime(row.createTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="showFeedbackDialog(row)">
                查看详情
              </el-button>
              <el-button
                v-if="!row.reply"
                type="success"
                link
                @click="showReplyDialog(row)"
              >
                回复
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrapper">
          <el-pagination
            v-model:current-page="feedbackPagination.current"
            v-model:page-size="feedbackPagination.size"
            :total="feedbackPagination.total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @current-change="loadFeedbacks"
            @size-change="loadFeedbacks"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 文档编辑对话框 -->
    <el-dialog
      v-model="docDialogVisible"
      :title="dialogTitle"
      width="900px"
      @close="resetDocForm"
    >
      <el-form
        ref="docFormRef"
        :model="docForm"
        :rules="docFormRules"
        label-width="100px"
        :disabled="dialogType === 'view'"
      >
        <el-row :gutter="16">
          <el-col :span="16">
            <el-form-item label="文档标题" prop="title">
              <el-input v-model="docForm.title" placeholder="请输入文档标题" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="排序号" prop="sortOrder">
              <el-input-number v-model="docForm.sortOrder" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="文档类型" prop="docType">
              <el-select v-model="docForm.docType" placeholder="选择类型" style="width: 100%">
                <el-option label="使用指南" value="GUIDE" />
                <el-option label="常见问题" value="FAQ" />
                <el-option label="视频教程" value="VIDEO" />
                <el-option label="文档下载" value="DOWNLOAD" />
                <el-option label="规章制度" value="RULE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="category">
              <el-input v-model="docForm.category" placeholder="如：新手入门、预约相关" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="文档内容" prop="content">
          <el-input
            v-model="docForm.content"
            type="textarea"
            :rows="12"
            placeholder="请输入文档内容，支持Markdown格式"
          />
        </el-form-item>
        <el-form-item label="发布状态">
          <el-switch
            v-model="docForm.isPublished"
            :active-value="1"
            :inactive-value="0"
            active-text="发布"
            inactive-text="草稿"
          />
        </el-form-item>
      </el-form>
      <template #footer v-if="dialogType !== 'view'">
        <el-button @click="docDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDocForm">保存</el-button>
      </template>
    </el-dialog>

    <!-- 反馈详情对话框 -->
    <el-dialog
      v-model="feedbackDetailVisible"
      title="反馈详情"
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="反馈ID">{{ currentFeedback.id }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ getFeedbackTypeText(currentFeedback.feedbackType) }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusTag(currentFeedback.status)">{{ getStatusText(currentFeedback.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="联系方式">{{ currentFeedback.contactInfo }}</el-descriptions-item>
        <el-descriptions-item label="标题" :span="2">{{ currentFeedback.title }}</el-descriptions-item>
        <el-descriptions-item label="内容" :span="2">
          <div style="white-space: pre-wrap;">{{ currentFeedback.content }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(currentFeedback.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(currentFeedback.updateTime) }}</el-descriptions-item>
        <el-descriptions-item v-if="currentFeedback.reply" label="管理员回复" :span="2">
          <div style="white-space: pre-wrap;">{{ currentFeedback.reply }}</div>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentFeedback.replyTime" label="回复时间" :span="2">
          {{ formatDateTime(currentFeedback.replyTime) }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 回复反馈对话框 -->
    <el-dialog
      v-model="replyDialogVisible"
      title="回复反馈"
      width="600px"
    >
      <el-form :model="replyForm" label-width="100px">
        <el-form-item label="反馈内容">
          <div style="white-space: pre-wrap; background: #f5f7fa; padding: 10px; border-radius: 4px;">
            {{ currentFeedback.content }}
          </div>
        </el-form-item>
        <el-form-item label="回复内容" required>
          <el-input
            v-model="replyForm.reply"
            type="textarea"
            :rows="6"
            placeholder="请输入回复内容..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Plus, Delete, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getDocumentPage,
  createDocument,
  updateDocument,
  deleteDocument,
  batchDeleteDocuments,
  updatePublishStatus
} from '@/api/help'
import {
  getFeedbackPage,
  replyFeedback,
  updateFeedbackStatus
} from '@/api/feedback'
import dayjs from 'dayjs'

const activeTab = ref('documents')
const loading = ref(false)
const loadingFeedback = ref(false)
const docDialogVisible = ref(false)
const dialogType = ref('add')
const docFormRef = ref(null)
const selectedDocs = ref([])

// 文档数据
const documentList = ref([])
const docFilter = ref({
  docType: '',
  keyword: ''
})
const docPagination = ref({
  current: 1,
  size: 10,
  total: 0
})

// 反馈数据
const feedbackList = ref([])
const feedbackFilter = ref({
  status: '',
  feedbackType: '',
  keyword: ''
})
const feedbackPagination = ref({
  current: 1,
  size: 10,
  total: 0
})

// 表单数据
const docForm = ref({
  title: '',
  content: '',
  docType: '',
  category: '',
  sortOrder: 0,
  isPublished: 1
})

const docFormRules = {
  title: [{ required: true, message: '请输入文档标题', trigger: 'blur' }],
  docType: [{ required: true, message: '请选择文档类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入文档内容', trigger: 'blur' }]
}

// 反馈相关
const feedbackDetailVisible = ref(false)
const replyDialogVisible = ref(false)
const currentFeedback = ref({})
const replyForm = ref({
  reply: ''
})

const dialogTitle = computed(() => {
  const titles = {
    add: '新建文档',
    edit: '编辑文档',
    view: '查看文档'
  }
  return titles[dialogType.value]
})

onMounted(() => {
  loadDocuments()
  loadFeedbacks()
})

const loadDocuments = async () => {
  loading.value = true
  try {
    const res = await getDocumentPage({
      current: docPagination.value.current,
      size: docPagination.value.size,
      ...docFilter.value
    })
    documentList.value = res.data.records
    docPagination.value.total = res.data.total
  } catch (error) {
    ElMessage.error('加载文档列表失败')
  } finally {
    loading.value = false
  }
}

const loadFeedbacks = async () => {
  loadingFeedback.value = true
  try {
    const res = await getFeedbackPage({
      current: feedbackPagination.value.current,
      size: feedbackPagination.value.size,
      ...feedbackFilter.value
    })
    feedbackList.value = res.data.records
    feedbackPagination.value.total = res.data.total
  } catch (error) {
    ElMessage.error('加载反馈列表失败')
  } finally {
    loadingFeedback.value = false
  }
}

const showDialog = (type, row = null) => {
  dialogType.value = type
  if (row) {
    docForm.value = { ...row }
  } else {
    resetDocForm()
  }
  docDialogVisible.value = true
}

const resetDocForm = () => {
  if (docFormRef.value) {
    docFormRef.value.resetFields()
  }
  docForm.value = {
    title: '',
    content: '',
    docType: '',
    category: '',
    sortOrder: 0,
    isPublished: 1
  }
}

const submitDocForm = () => {
  docFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          await createDocument(docForm.value)
          ElMessage.success('创建成功')
        } else {
          await updateDocument(docForm.value.id, docForm.value)
          ElMessage.success('更新成功')
        }
        docDialogVisible.value = false
        loadDocuments()
      } catch (error) {
        ElMessage.error(error.message || '操作失败')
      }
    }
  })
}

const togglePublish = async (row) => {
  try {
    await updatePublishStatus(row.id, row.isPublished)
    ElMessage.success(row.isPublished === 1 ? '已发布' : '已取消发布')
    loadDocuments()
  } catch (error) {
    row.isPublished = row.isPublished === 1 ? 0 : 1
    ElMessage.error('操作失败')
  }
}

const deleteDoc = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个文档吗？', '提示', {
      type: 'warning'
    })
    await deleteDocument(id)
    ElMessage.success('删除成功')
    loadDocuments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleDocSelection = (rows) => {
  selectedDocs.value = rows
}

const batchDeleteDocs = async () => {
  if (selectedDocs.value.length === 0) {
    ElMessage.warning('请先选择要删除的文档')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedDocs.value.length} 个文档吗？`, '提示', {
      type: 'warning'
    })
    const ids = selectedDocs.value.map(doc => doc.id)
    await batchDeleteDocuments(ids)
    ElMessage.success('批量删除成功')
    loadDocuments()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('批量删除失败')
    }
  }
}

const showFeedbackDialog = (row) => {
  currentFeedback.value = row
  feedbackDetailVisible.value = true
}

const showReplyDialog = (row) => {
  currentFeedback.value = row
  replyForm.value.reply = ''
  replyDialogVisible.value = true
}

const submitReply = async () => {
  if (!replyForm.value.reply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  try {
    await replyFeedback(currentFeedback.value.id, replyForm.value.reply)
    ElMessage.success('回复成功')
    replyDialogVisible.value = false
    loadFeedbacks()
  } catch (error) {
    ElMessage.error('回复失败')
  }
}

const getDocTypeTag = (type) => {
  const map = {
    'GUIDE': 'primary',
    'FAQ': 'success',
    'VIDEO': 'warning',
    'DOWNLOAD': 'info',
    'RULE': 'danger'
  }
  return map[type] || ''
}

const getDocTypeText = (type) => {
  const map = {
    'GUIDE': '使用指南',
    'FAQ': '常见问题',
    'VIDEO': '视频教程',
    'DOWNLOAD': '文档下载',
    'RULE': '规章制度'
  }
  return map[type] || '未知'
}

const getFeedbackTypeText = (type) => {
  const map = {
    'USAGE': '使用咨询',
    'SUGGESTION': '功能建议',
    'BUG': 'Bug反馈',
    'OTHER': '其他'
  }
  return map[type] || '未知'
}

const getStatusTag = (status) => {
  const map = {
    'PENDING': 'warning',
    'PROCESSING': 'primary',
    'COMPLETED': 'success',
    'CLOSED': 'info'
  }
  return map[status] || ''
}

const getStatusText = (status) => {
  const map = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'COMPLETED': '已完成',
    'CLOSED': '已关闭'
  }
  return map[status] || '未知'
}

const formatDateTime = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.help-management {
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
    
    .toolbar-right {
      @include flex-vertical-center;
      gap: $spacing-sm;
    }
  }
  
  .pagination-wrapper {
    margin-top: $spacing-lg;
    @include flex-center;
  }
}
</style>
