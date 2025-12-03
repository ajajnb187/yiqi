<template>
  <div class="help-page">
    <!-- 页面头部 -->
    <header class="page-header">
      <div class="header-bg">
        <div class="bg-shapes">
          <div class="shape shape-1"></div>
          <div class="shape shape-2"></div>
        </div>
      </div>
      <div class="container">
        <div class="header-top">
          <router-link to="/home" class="back-link">
            <el-icon><ArrowLeft /></el-icon>
            <span>返回首页</span>
          </router-link>
        </div>
        <div class="header-content">
          <el-icon class="header-icon"><QuestionFilled /></el-icon>
          <h1>帮助中心</h1>
          <p>为您提供全面的使用指南和常见问题解答</p>
          
          <!-- 搜索框 -->
          <div class="header-search">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索您想了解的问题..."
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
        </div>
      </div>
    </header>

    <div class="page-content">
      <div class="container">
        <!-- 快速入口 -->
        <div class="quick-links">
          <div
            v-for="link in quickLinks"
            :key="link.key"
            class="quick-link-card"
            @click="scrollToSection(link.key)"
          >
            <div class="link-icon" :style="{ background: link.color }">
              <el-icon :component="link.icon" />
            </div>
            <h3>{{ link.title }}</h3>
            <p>{{ link.desc }}</p>
          </div>
        </div>

        <!-- 主要内容 -->
        <div class="help-content">
          <!-- 使用指南 -->
          <section id="guide" class="help-section">
            <div class="section-header">
              <el-icon><Document /></el-icon>
              <h2>使用指南</h2>
            </div>
            <div class="guide-grid">
              <div v-for="guide in guides" :key="guide.id" class="guide-card">
                <div class="guide-number">{{ guide.id }}</div>
                <div class="guide-content">
                  <h3>{{ guide.title }}</h3>
                  <p>{{ guide.description }}</p>
                  <ul class="guide-steps">
                    <li v-for="(step, index) in guide.steps" :key="index">{{ step }}</li>
                  </ul>
                </div>
              </div>
            </div>
          </section>

          <!-- 常见问题 -->
          <section id="faq" class="help-section">
            <div class="section-header">
              <el-icon><ChatDotSquare /></el-icon>
              <h2>常见问题</h2>
            </div>
            <div class="faq-categories">
              <div
                v-for="category in faqCategories"
                :key="category"
                class="category-tab"
                :class="{ active: selectedFaqCategory === category }"
                @click="selectedFaqCategory = category"
              >
                {{ category }}
              </div>
            </div>
            <el-collapse v-model="activeFaqs" class="faq-collapse">
              <el-collapse-item
                v-for="faq in filteredFaqs"
                :key="faq.id"
                :name="faq.id"
              >
                <template #title>
                  <div class="faq-title">
                    <el-icon><QuestionFilled /></el-icon>
                    <span>{{ faq.question }}</span>
                  </div>
                </template>
                <div class="faq-answer">{{ faq.answer }}</div>
              </el-collapse-item>
            </el-collapse>
          </section>

          <!-- 文档下载 -->
          <section id="downloads" class="help-section">
            <div class="section-header">
              <el-icon><Download /></el-icon>
              <h2>文档下载</h2>
            </div>
            <div v-if="documents.length === 0" class="empty-state">
              <el-empty description="暂无可下载文档" />
            </div>
            <div v-else class="downloads-list">
              <div v-for="doc in documents" :key="doc.id" class="document-card">
                <el-icon class="doc-icon"><Document /></el-icon>
                <div class="doc-info">
                  <h3>{{ doc.title }}</h3>
                  <p>{{ doc.description }}</p>
                  <div class="doc-meta">
                    <span>下载：{{ doc.downloadCount }}次</span>
                  </div>
                </div>
                <el-button type="primary" :icon="Download" @click="downloadDoc(doc)">下载</el-button>
              </div>
            </div>
          </section>

          <!-- 我的留言 -->
          <section id="my-feedback" class="help-section">
            <div class="section-header">
              <el-icon><Message /></el-icon>
              <h2>我的留言</h2>
            </div>
            <div v-if="myFeedbacks.length === 0" class="empty-state">
              <el-empty description="暂无留言记录" />
            </div>
            <div v-else class="feedback-list">
              <el-timeline>
                <el-timeline-item
                  v-for="feedback in myFeedbacks"
                  :key="feedback.id"
                  :timestamp="formatDate(feedback.createTime)"
                  placement="top"
                >
                  <el-card>
                    <div class="feedback-item">
                      <div class="feedback-header">
                        <el-tag :type="getFeedbackStatusType(feedback.status)">{{ getFeedbackStatusText(feedback.status) }}</el-tag>
                        <span class="feedback-type">{{ feedback.title }}</span>
                      </div>
                      <div class="feedback-content">{{ feedback.content }}</div>
                      <div v-if="feedback.reply" class="feedback-reply">
                        <div class="reply-label">
                          <el-icon><Service /></el-icon>
                          <span>管理员回复：</span>
                        </div>
                        <div class="reply-content">{{ feedback.reply }}</div>
                        <div class="reply-time">回复时间：{{ formatDate(feedback.replyTime) }}</div>
                      </div>
                    </div>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
            </div>
          </section>

          <!-- 联系客服 -->
          <section id="contact" class="help-section">
            <div class="section-header">
              <el-icon><Service /></el-icon>
              <h2>在线留言</h2>
            </div>
            <div class="contact-grid">
              <div class="contact-card">
                <div class="contact-icon phone">
                  <el-icon><Phone /></el-icon>
                </div>
                <h3>电话咨询</h3>
                <p>工作日 9:00-17:00</p>
                <div class="contact-value">0774-1234567</div>
              </div>
              <div class="contact-card">
                <div class="contact-icon email">
                  <el-icon><Message /></el-icon>
                </div>
                <h3>邮箱反馈</h3>
                <p>我们会在24小时内回复</p>
                <div class="contact-value">equipment@wzu.edu.cn</div>
              </div>
              <div class="contact-card">
                <div class="contact-icon location">
                  <el-icon><Location /></el-icon>
                </div>
                <h3>现场咨询</h3>
                <p>工作日 9:00-17:00</p>
                <div class="contact-value">行政楼501室</div>
              </div>
            </div>

            <!-- 在线留言 -->
            <div class="feedback-form">
              <h3>在线留言</h3>
              <p>如果您有任何问题或建议，欢迎给我们留言</p>
              <el-form :model="feedbackForm" label-width="80px">
                <el-row :gutter="16">
                  <el-col :span="12">
                    <el-form-item label="您的姓名">
                      <el-input v-model="feedbackForm.name" placeholder="请输入姓名" />
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="联系方式">
                      <el-input v-model="feedbackForm.contact" placeholder="电话或邮箱" />
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-form-item label="问题类型">
                  <el-select v-model="feedbackForm.type" placeholder="请选择问题类型">
                    <el-option label="使用咨询" value="USAGE" />
                    <el-option label="功能建议" value="SUGGESTION" />
                    <el-option label="Bug反馈" value="BUG" />
                    <el-option label="其他" value="OTHER" />
                  </el-select>
                </el-form-item>
                <el-form-item label="留言内容">
                  <el-input
                    v-model="feedbackForm.content"
                    type="textarea"
                    :rows="4"
                    placeholder="请详细描述您的问题或建议..."
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="submitFeedback">提交留言</el-button>
                  <el-button @click="resetFeedbackForm">重置</el-button>
                </el-form-item>
              </el-form>
            </div>
          </section>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import {
  QuestionFilled, Search, Document, ChatDotSquare, VideoPlay, Download,
  Service, Phone, Message, Location, View, Clock, ArrowLeft
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getDocumentsByType, getFaqs, searchDocuments } from '@/api/help'
import { submitFeedbackApi, getFeedbackList } from '@/api/feedback'
import { useUserStore } from '@/stores/user'
import dayjs from 'dayjs'

const searchKeyword = ref('')
const selectedFaqCategory = ref('全部')
const activeFaqs = ref([])
const loading = ref(false)

const feedbackForm = ref({
  name: '',
  contact: '',
  type: '',
  content: ''
})

const quickLinks = [
  {
    key: 'guide',
    title: '使用指南',
    desc: '详细的操作步骤说明',
    icon: Document,
    color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    key: 'faq',
    title: '常见问题',
    desc: '快速找到问题答案',
    icon: ChatDotSquare,
    color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  },
  {
    key: 'contact',
    title: '联系客服',
    desc: '在线咨询与反馈',
    icon: Service,
    color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
  }
]

const guides = ref([])

const faqCategories = ref(['全部'])
const faqs = ref([])

const documents = ref([])

const myFeedbacks = ref([])

const filteredFaqs = computed(() => {
  if (selectedFaqCategory.value === '全部') {
    return faqs.value
  }
  return faqs.value.filter(faq => faq.category === selectedFaqCategory.value)
})

onMounted(() => {
  loadGuides()
  loadFaqs()
  loadDocuments()
  loadMyFeedbacks()
})

const loadGuides = async () => {
  try {
    const res = await getDocumentsByType('GUIDE')
    guides.value = res.data.map(doc => ({
      id: doc.id,
      title: doc.title,
      description: doc.content.substring(0, 100),
      steps: parseSteps(doc.content)
    }))
  } catch (error) {
    console.error('加载使用指南失败:', error)
  }
}

const loadFaqs = async () => {
  try {
    const res = await getFaqs(null)
    faqs.value = res.data.map(doc => ({
      id: doc.id,
      category: doc.category || '其他问题',
      question: doc.title,
      answer: doc.content
    }))
    // 提取分类
    const categories = ['全部', ...new Set(faqs.value.map(f => f.category))]
    faqCategories.value = categories
  } catch (error) {
    console.error('加载常见问题失败:', error)
  }
}

const loadDocuments = async () => {
  try {
    const res = await getDocumentsByType('DOWNLOAD')
    documents.value = res.data.map(doc => ({
      id: doc.id,
      title: doc.title,
      description: doc.content.substring(0, 50),
      downloadCount: doc.viewCount || 0
    }))
  } catch (error) {
    console.error('加载文档列表失败:', error)
  }
}

const loadMyFeedbacks = async () => {
  try {
    const userStore = useUserStore()
    if (!userStore.token) {
      return // 未登录不加载
    }
    // 获取当前用户的反馈列表
    const res = await getFeedbackList()
    myFeedbacks.value = res.data || []
  } catch (error) {
    console.error('加载留言记录失败:', error)
  }
}

const parseSteps = (content) => {
  // 从内容中提取步骤（简单示例）
  const lines = content.split('\n').filter(line => line.trim())
  return lines.slice(0, 4).map(line => line.replace(/^[0-9.\-\s]+/, '').trim())
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  loading.value = true
  try {
    const res = await searchDocuments(searchKeyword.value)
    if (res.data.length === 0) {
      ElMessage.info('未找到相关内容')
    } else {
      ElMessage.success(`找到 ${res.data.length} 条相关内容`)
      // 可以跳转到搜索结果页或显示搜索结果
    }
  } catch (error) {
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

const scrollToSection = (key) => {
  const element = document.getElementById(key)
  if (element) {
    element.scrollIntoView({ behavior: 'smooth' })
  }
}

const downloadDoc = (doc) => {
  ElMessage.success('正在下载：' + doc.title)
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

const getFeedbackStatusType = (status) => {
  const map = {
    'PENDING': 'warning',
    'PROCESSING': 'primary',
    'COMPLETED': 'success',
    'CLOSED': 'info'
  }
  return map[status] || 'info'
}

const getFeedbackStatusText = (status) => {
  const map = {
    'PENDING': '待处理',
    'PROCESSING': '处理中',
    'COMPLETED': '已完成',
    'CLOSED': '已关闭'
  }
  return map[status] || '未知'
}

const submitFeedback = async () => {
  if (!feedbackForm.value.content) {
    ElMessage.warning('请填写留言内容')
    return
  }
  if (!feedbackForm.value.type) {
    ElMessage.warning('请选择问题类型')
    return
  }
  
  try {
    await submitFeedbackApi(feedbackForm.value)
    ElMessage.success('留言提交成功，我们会尽快回复您！')
    resetFeedbackForm()
    // 重新加载留言列表
    await loadMyFeedbacks()
  } catch (error) {
    ElMessage.error('留言提交失败，请重试')
  }
}

const resetFeedbackForm = () => {
  feedbackForm.value = {
    name: '',
    contact: '',
    type: '',
    content: ''
  }
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.help-page {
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
    
    .bg-shapes {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      
      .shape {
        position: absolute;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.1);
        
        &.shape-1 {
          width: 400px;
          height: 400px;
          top: -200px;
          right: -100px;
          animation: float 20s infinite ease-in-out;
        }
        
        &.shape-2 {
          width: 300px;
          height: 300px;
          bottom: -150px;
          left: 10%;
          animation: float 25s infinite ease-in-out reverse;
        }
      }
    }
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
    
    .header-icon {
      font-size: 64px;
      margin-bottom: $spacing-md;
      opacity: 0.9;
    }
    
    h1 {
      font-size: 42px;
      font-weight: $font-bold;
      margin-bottom: $spacing-sm;
    }
    
    p {
      font-size: $font-lg;
      opacity: 0.9;
      margin-bottom: $spacing-xl;
    }
    
    .header-search {
      max-width: 600px;
      margin: 0 auto;
      
      :deep(.el-input__wrapper) {
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
      }
    }
  }
}

.page-content {
  padding: $spacing-xl 0 $spacing-3xl;
  margin-top: -$spacing-xl;
}

.container {
  @include container;
}

// 快速入口
.quick-links {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: $spacing-lg;
  margin-bottom: $spacing-3xl;
  
  @include responsive(md) {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .quick-link-card {
    @include card-base;
    padding: $spacing-xl;
    text-align: center;
    cursor: pointer;
    transition: all $transition-base;
    
    &:hover {
      transform: translateY(-8px);
      box-shadow: $shadow-xl;
    }
    
    .link-icon {
      width: 72px;
      height: 72px;
      @include flex-center;
      border-radius: $radius-lg;
      color: $white;
      font-size: 32px;
      margin: 0 auto $spacing-lg;
    }
    
    h3 {
      font-size: $font-lg;
      font-weight: $font-semibold;
      color: $text-primary;
      margin-bottom: $spacing-sm;
    }
    
    p {
      font-size: $font-sm;
      color: $text-secondary;
    }
  }
}

// 帮助内容
.help-content {
  .help-section {
    background: $white;
    border-radius: $radius-xl;
    padding: $spacing-2xl;
    margin-bottom: $spacing-xl;
    
    .section-header {
      @include flex-vertical-center;
      gap: $spacing-md;
      margin-bottom: $spacing-xl;
      padding-bottom: $spacing-lg;
      border-bottom: 2px solid $gray-200;
      
      h2 {
        font-size: 28px;
        font-weight: $font-bold;
        color: $text-primary;
      }
    }
  }
}

// 使用指南
.guide-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: $spacing-lg;
  
  @include responsive(md) {
    grid-template-columns: 1fr;
  }
  
  .guide-card {
    display: flex;
    gap: $spacing-lg;
    padding: $spacing-xl;
    background: $gray-50;
    border-radius: $radius-lg;
    
    .guide-number {
      width: 48px;
      height: 48px;
      @include flex-center;
      @include gradient-primary;
      border-radius: $radius-md;
      color: $white;
      font-size: 24px;
      font-weight: $font-bold;
      flex-shrink: 0;
    }
    
    .guide-content {
      flex: 1;
      
      h3 {
        font-size: $font-lg;
        font-weight: $font-semibold;
        margin-bottom: $spacing-sm;
      }
      
      p {
        font-size: $font-sm;
        color: $text-secondary;
        margin-bottom: $spacing-md;
      }
      
      .guide-steps {
        list-style: none;
        
        li {
          position: relative;
          padding-left: $spacing-lg;
          margin-bottom: $spacing-sm;
          font-size: $font-sm;
          color: $text-secondary;
          
          &::before {
            content: '→';
            position: absolute;
            left: 0;
            color: $primary-color;
            font-weight: $font-bold;
          }
        }
      }
    }
  }
}

// 常见问题
.faq-categories {
  @include flex-vertical-center;
  gap: $spacing-sm;
  margin-bottom: $spacing-lg;
  flex-wrap: wrap;
  
  .category-tab {
    padding: $spacing-sm $spacing-lg;
    border-radius: $radius-full;
    background: $gray-100;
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
    }
  }
}

.faq-collapse {
  border: none;
  
  :deep(.el-collapse-item) {
    margin-bottom: $spacing-sm;
    border-radius: $radius-md;
    overflow: hidden;
    
    .el-collapse-item__header {
      background: $gray-50;
      padding: $spacing-md $spacing-lg;
      border: none;
      
      &:hover {
        background: $gray-100;
      }
    }
    
    .el-collapse-item__wrap {
      border: none;
    }
    
    .el-collapse-item__content {
      padding: $spacing-lg;
    }
  }
  
  .faq-title {
    @include flex-vertical-center;
    gap: $spacing-sm;
    font-weight: $font-medium;
  }
  
  .faq-answer {
    color: $text-secondary;
    line-height: 1.8;
  }
}

// 文档下载
.downloads-list {
  .document-card {
    @include flex-vertical-center;
    gap: $spacing-lg;
    padding: $spacing-lg;
    background: $gray-50;
    border-radius: $radius-lg;
    margin-bottom: $spacing-md;
    transition: all $transition-base;
    
    &:hover {
      background: $gray-100;
    }
    
    .doc-icon {
      width: 56px;
      height: 56px;
      @include flex-center;
      @include gradient-primary;
      border-radius: $radius-md;
      color: $white;
      font-size: 28px;
      flex-shrink: 0;
    }
    
    .doc-info {
      flex: 1;
      
      h4 {
        font-size: $font-base;
        font-weight: $font-medium;
        margin-bottom: 4px;
      }
      
      p {
        font-size: $font-sm;
        color: $text-secondary;
        margin-bottom: 4px;
      }
      
      .doc-meta {
        @include flex-vertical-center;
        gap: $spacing-md;
        font-size: $font-xs;
        color: $text-tertiary;
      }
    }
  }
}

// 留言列表
.feedback-list {
  .feedback-item {
    .feedback-header {
      @include flex-vertical-center;
      gap: $spacing-sm;
      margin-bottom: $spacing-md;
      
      .feedback-type {
        font-weight: $font-medium;
      }
    }
    
    .feedback-content {
      padding: $spacing-md;
      background: $gray-50;
      border-radius: $radius-md;
      margin-bottom: $spacing-md;
      white-space: pre-wrap;
      line-height: 1.6;
    }
    
    .feedback-reply {
      padding: $spacing-md;
      background: linear-gradient(135deg, #e3f2fd 0%, #f3e5f5 100%);
      border-radius: $radius-md;
      border-left: 4px solid $primary-color;
      
      .reply-label {
        @include flex-vertical-center;
        gap: $spacing-xs;
        font-weight: $font-medium;
        color: $primary-color;
        margin-bottom: $spacing-sm;
      }
      
      .reply-content {
        margin-bottom: $spacing-sm;
        line-height: 1.6;
        white-space: pre-wrap;
      }
      
      .reply-time {
        font-size: $font-xs;
        color: $text-tertiary;
      }
    }
  }
}

.empty-state {
  padding: $spacing-xl 0;
  text-align: center;
}

// 联系方式
.contact-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: $spacing-lg;
  margin-bottom: $spacing-3xl;
  
  @include responsive(md) {
    grid-template-columns: 1fr;
  }
  
  .contact-card {
    text-align: center;
    padding: $spacing-xl;
    background: $gray-50;
    border-radius: $radius-lg;
    
    .contact-icon {
      width: 72px;
      height: 72px;
      @include flex-center;
      border-radius: 50%;
      color: $white;
      font-size: 32px;
      margin: 0 auto $spacing-lg;
      
      &.phone {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      
      &.email {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      
      &.location {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
    }
    
    h3 {
      font-size: $font-lg;
      font-weight: $font-semibold;
      margin-bottom: $spacing-sm;
    }
    
    p {
      font-size: $font-sm;
      color: $text-secondary;
      margin-bottom: $spacing-md;
    }
    
    .contact-value {
      font-size: $font-lg;
      font-weight: $font-semibold;
      color: $primary-color;
    }
  }
}

// 反馈表单
.feedback-form {
  padding: $spacing-xl;
  background: $gray-50;
  border-radius: $radius-lg;
  
  h3 {
    font-size: $font-xl;
    font-weight: $font-semibold;
    margin-bottom: $spacing-sm;
  }
  
  p {
    font-size: $font-sm;
    color: $text-secondary;
    margin-bottom: $spacing-lg;
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-20px);
  }
}
</style>