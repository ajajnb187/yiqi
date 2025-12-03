<template>
  <div class="ai-analysis-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <el-button 
        class="back-button" 
        @click="$router.push('/admin/dashboard')" 
        :icon="ArrowLeft"
        circle
      />
      <div class="header-content">
        <h2>📊 AI数据分析中心</h2>
        <p>基于AI的智能数据分析和运营报告生成</p>
      </div>
    </div>

    <!-- 分析类型选择 -->
    <el-card class="analysis-types">
      <h3>选择分析类型</h3>
      <div class="type-grid">
        <el-card 
          v-for="type in analysisTypes" 
          :key="type.value"
          class="type-card"
          :class="{ active: selectedType === type.value }"
          @click="selectedType = type.value"
        >
          <div class="type-icon">{{ type.icon }}</div>
          <h4>{{ type.label }}</h4>
          <p>{{ type.desc }}</p>
        </el-card>
      </div>

      <div class="action-buttons">
        <el-button 
          type="primary" 
          size="large"
          :loading="isLoading"
          @click="generateReport"
        >
          <el-icon><DataAnalysis /></el-icon>
          生成分析报告
        </el-button>
        <el-button size="large" @click="clearResult">清空结果</el-button>
      </div>
    </el-card>

    <!-- 分析结果展示 -->
    <el-collapse v-if="reportResult" v-model="activeCollapse" class="result-collapse">
      <el-collapse-item name="mainReport">
        <template #title>
          <div class="collapse-title">
            <el-icon class="title-icon"><Document /></el-icon>
            <span class="title-text">分析报告 - {{ getCurrentTypeName() }}</span>
            <el-tag type="success" size="small" style="margin-left: 10px">已生成</el-tag>
          </div>
        </template>
        <div class="collapse-content">
          <div class="content-actions">
            <el-button size="small" @click="copyReport" :icon="CopyDocument">
              复制报告
            </el-button>
            <el-text type="info" size="small">生成时间：{{ reportTime }}</el-text>
          </div>
          <el-divider style="margin: 12px 0" />
          <div class="report-content" v-html="formatReport(reportResult)"></div>
        </div>
      </el-collapse-item>
    </el-collapse>

    <!-- 设备分析 -->
    <el-card class="quick-analysis">
      <h3>快速设备分析</h3>
      <el-form inline>
        <el-form-item label="选择设备">
          <el-select 
            v-model="equipmentId" 
            placeholder="请选择设备"
            filterable
            style="width: 300px"
            :loading="equipmentLoading"
          >
            <el-option
              v-for="item in equipmentList"
              :key="item.id"
              :label="`${item.equipmentName} (${item.model})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary"
            :loading="isAnalyzing"
            :disabled="!equipmentId"
            @click="analyzeEquipment"
          >
            <el-icon><Search /></el-icon>
            分析设备
          </el-button>
        </el-form-item>
      </el-form>

      <el-collapse v-if="equipmentAnalysis" v-model="equipmentCollapseActive" class="result-collapse">
        <el-collapse-item name="equipment">
          <template #title>
            <div class="collapse-title">
              <el-icon class="title-icon"><Box /></el-icon>
              <span class="title-text">设备分析结果</span>
            </div>
          </template>
          <div class="collapse-content">
            <div v-html="formatReport(equipmentAnalysis)"></div>
          </div>
        </el-collapse-item>
      </el-collapse>
    </el-card>

    <!-- 用户分析 -->
    <el-card class="quick-analysis">
      <h3>快速用户分析</h3>
      <el-form inline>
        <el-form-item label="选择用户">
          <el-select 
            v-model="userId" 
            placeholder="请选择用户"
            filterable
            style="width: 300px"
            :loading="userLoading"
          >
            <el-option
              v-for="item in userList"
              :key="item.id"
              :label="`${item.realName} (${item.username})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button 
            type="primary"
            :loading="isAnalyzing"
            :disabled="!userId"
            @click="analyzeUser"
          >
            <el-icon><Search /></el-icon>
            分析用户
          </el-button>
        </el-form-item>
      </el-form>

      <el-collapse v-if="userAnalysis" v-model="userCollapseActive" class="result-collapse">
        <el-collapse-item name="user">
          <template #title>
            <div class="collapse-title">
              <el-icon class="title-icon"><User /></el-icon>
              <span class="title-text">用户分析结果</span>
            </div>
          </template>
          <div class="collapse-content">
            <div v-html="formatReport(userAnalysis)"></div>
          </div>
        </el-collapse-item>
      </el-collapse>
    </el-card>

    <!-- 管理员提示 -->
    <el-alert
      title="管理员功能说明"
      type="info"
      :closable="false"
      show-icon
    >
      <p>此页面为管理员专用的AI数据分析功能，包括：</p>
      <ul>
        <li><strong>平台概览：</strong>整体运营数据统计和趋势分析</li>
        <li><strong>设备分析：</strong>设备使用率、状态分布、优化建议</li>
        <li><strong>预约分析：</strong>预约数据趋势、完成率、问题诊断</li>
        <li><strong>用户分析：</strong>用户活跃度、使用习惯、行为分析</li>
      </ul>
    </el-alert>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  DataAnalysis,
  CopyDocument,
  Search,
  ArrowLeft,
  Document,
  Box,
  User
} from '@element-plus/icons-vue'
import {
  generateAnalysisReport,
  analyzeEquipment as analyzeEquipmentAPI,
  analyzeUser as analyzeUserAPI
} from '@/api/ai'
import { getEquipmentPage } from '@/api/equipment'
import { getUserPage } from '@/api/user'

// 分析类型
const analysisTypes = [
  { 
    value: 'overview', 
    label: '平台概览', 
    desc: '整体运营数据统计', 
    icon: '📈' 
  },
  { 
    value: 'equipment', 
    label: '设备分析', 
    desc: '设备使用情况分析', 
    icon: '🔬' 
  },
  { 
    value: 'reservation', 
    label: '预约分析', 
    desc: '预约数据趋势分析', 
    icon: '📅' 
  },
  { 
    value: 'user', 
    label: '用户分析', 
    desc: '用户活跃度分析', 
    icon: '👥' 
  }
]

const selectedType = ref('overview')
const isLoading = ref(false)
const reportResult = ref('')
const reportTime = ref('')

// 折叠面板状态
const activeCollapse = ref(['mainReport'])
const equipmentCollapseActive = ref(['equipment'])
const userCollapseActive = ref(['user'])

// 快速分析
const equipmentId = ref(null)
const userId = ref(null)
const equipmentAnalysis = ref('')
const userAnalysis = ref('')
const isAnalyzing = ref(false)

// 设备和用户列表
const equipmentList = ref([])
const userList = ref([])
const equipmentLoading = ref(false)
const userLoading = ref(false)

// 生成报告
const generateReport = async () => {
  isLoading.value = true
  try {
    const res = await generateAnalysisReport(selectedType.value)
    reportResult.value = res.data
    reportTime.value = new Date().toLocaleString()
    ElMessage.success('报告生成成功')
  } catch (error) {
    console.error('生成报告失败:', error)
    ElMessage.error('生成失败，请重试')
  } finally {
    isLoading.value = false
  }
}

// 设备分析
const analyzeEquipment = async () => {
  if (!equipmentId.value) {
    ElMessage.warning('请输入设备ID')
    return
  }
  
  isAnalyzing.value = true
  try {
    const res = await analyzeEquipmentAPI(equipmentId.value)
    equipmentAnalysis.value = res.data
    ElMessage.success('分析完成')
  } catch (error) {
    console.error('设备分析失败:', error)
    ElMessage.error('分析失败，请重试')
  } finally {
    isAnalyzing.value = false
  }
}

// 用户分析
const analyzeUser = async () => {
  if (!userId.value) {
    ElMessage.warning('请输入用户ID')
    return
  }
  
  isAnalyzing.value = true
  try {
    const res = await analyzeUserAPI(userId.value)
    userAnalysis.value = res.data
    ElMessage.success('分析完成')
  } catch (error) {
    console.error('用户分析失败:', error)
    ElMessage.error('分析失败，请重试')
  } finally {
    isAnalyzing.value = false
  }
}

// 清空结果
const clearResult = () => {
  reportResult.value = ''
  reportTime.value = ''
}

// 获取当前类型名称
const getCurrentTypeName = () => {
  const type = analysisTypes.find(t => t.value === selectedType.value)
  return type ? type.label : '分析报告'
}

// 格式化报告
const formatReport = (text) => {
  if (!text) return ''
  
  let formatted = text.replace(/\n/g, '<br>')
  formatted = formatted.replace(/^[-•]\s/gm, '&bull; ')
  formatted = formatted.replace(/【([^】]+)】/g, '<strong>$1</strong>')
  formatted = formatted.replace(/✓/g, '<span style="color: #67c23a;">✓</span>')
  formatted = formatted.replace(/✗/g, '<span style="color: #f56c6c;">✗</span>')
  
  return formatted
}

// 复制报告
const copyReport = () => {
  if (!reportResult.value) return
  
  // 去除HTML标签
  const text = reportResult.value.replace(/<[^>]+>/g, '')
  
  navigator.clipboard.writeText(text).then(() => {
    ElMessage.success('报告已复制到剪贴板')
  }).catch(() => {
    ElMessage.error('复制失败，请手动复制')
  })
}

// 加载设备列表
const loadEquipmentList = async () => {
  equipmentLoading.value = true
  try {
    const res = await getEquipmentPage({ current: 1, size: 100 })
    equipmentList.value = res.data.records || []
  } catch (error) {
    console.error('加载设备列表失败:', error)
    ElMessage.error('加载设备列表失败')
  } finally {
    equipmentLoading.value = false
  }
}

// 加载用户列表
const loadUserList = async () => {
  userLoading.value = true
  try {
    const res = await getUserPage({ current: 1, size: 100 })
    userList.value = res.data.records || []
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  } finally {
    userLoading.value = false
  }
}

// 页面加载时获取数据
onMounted(() => {
  loadEquipmentList()
  loadUserList()
})
</script>

<style scoped>
.ai-analysis-container {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  position: relative;
  text-align: center;
  margin-bottom: 24px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
}

.back-button {
  position: absolute;
  left: 20px;
  top: 50%;
  transform: translateY(-50%);
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
}

.back-button:hover {
  background: rgba(255, 255, 255, 0.3);
}

.header-content {
  display: inline-block;
}

.page-header h2 {
  font-size: 28px;
  margin-bottom: 8px;
  font-weight: 600;
}

.page-header p {
  font-size: 14px;
  opacity: 0.9;
}

.analysis-types {
  margin-bottom: 20px;
}

.analysis-types h3 {
  margin-bottom: 16px;
  color: #303133;
}

.type-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 20px;
}

.type-card {
  cursor: pointer;
  text-align: center;
  transition: all 0.3s;
  border: 2px solid transparent;
  position: relative;
  overflow: hidden;
}

.type-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(64, 158, 255, 0.1), transparent);
  transition: left 0.5s;
}

.type-card:hover::before {
  left: 100%;
}

.type-card:hover,
.type-card.active {
  border-color: #409eff;
  background: linear-gradient(135deg, #ecf5ff 0%, #f0f9ff 100%);
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(64, 158, 255, 0.2);
}

.type-icon {
  font-size: 48px;
  margin-bottom: 12px;
  filter: drop-shadow(0 2px 4px rgba(0,0,0,0.1));
}

.type-card h4 {
  margin: 8px 0 4px;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.type-card p {
  font-size: 13px;
  color: #909399;
}

.action-buttons {
  text-align: center;
  display: flex;
  gap: 12px;
  justify-content: center;
}

.action-buttons .el-button {
  min-width: 140px;
  font-weight: 500;
}

.result-collapse {
  margin-bottom: 20px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border-radius: 8px;
  overflow: hidden;
}

.result-collapse :deep(.el-collapse-item__header) {
  background: linear-gradient(135deg, #f5f7fa 0%, #ffffff 100%);
  padding: 16px 20px;
  font-size: 16px;
  border: none;
}

.result-collapse :deep(.el-collapse-item__wrap) {
  border: none;
}

.result-collapse :deep(.el-collapse-item__content) {
  padding: 0;
}

.collapse-title {
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #303133;
}

.title-icon {
  font-size: 20px;
  margin-right: 8px;
  color: #409eff;
}

.title-text {
  flex: 1;
}

.collapse-content {
  padding: 20px;
  background: #fafbfc;
}

.content-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.report-content {
  padding: 20px;
  background: white;
  border-radius: 8px;
  line-height: 1.8;
  color: #606266;
  min-height: 150px;
  max-height: 500px;
  overflow-y: auto;
  box-shadow: inset 0 2px 8px rgba(0, 0, 0, 0.05);
}

.report-content::-webkit-scrollbar {
  width: 8px;
}

.report-content::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 4px;
}

.report-content::-webkit-scrollbar-thumb:hover {
  background: #c0c4cc;
}

.quick-analysis {
  margin-bottom: 20px;
  border: 1px solid #e4e7ed;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.quick-analysis:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.quick-analysis h3 {
  margin-bottom: 16px;
  color: #303133;
  font-size: 18px;
  font-weight: 600;
  padding-bottom: 12px;
  border-bottom: 2px solid #409eff;
}

.el-alert {
  margin-top: 20px;
  border-radius: 8px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.el-alert ul {
  margin: 10px 0 0 20px;
}

.el-alert li {
  margin-bottom: 8px;
  line-height: 1.8;
}

/* 动画效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.result-collapse,
.quick-analysis {
  animation: fadeIn 0.3s ease-out;
}
</style>
