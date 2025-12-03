<template>
  <div class="register-page">
    <div class="register-container">
      <!-- 顶部进度条 -->
      <div class="progress-bar">
        <div class="progress-step" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
          <div class="step-circle">
            <el-icon v-if="currentStep > 1"><CircleCheck /></el-icon>
            <span v-else>1</span>
          </div>
          <span class="step-label">账号信息</span>
        </div>
        <div class="progress-line" :class="{ active: currentStep >= 2 }"></div>
        <div class="progress-step" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
          <div class="step-circle">
            <el-icon v-if="currentStep > 2"><CircleCheck /></el-icon>
            <span v-else>2</span>
          </div>
          <span class="step-label">个人资料</span>
        </div>
        <div class="progress-line" :class="{ active: currentStep >= 3 }"></div>
        <div class="progress-step" :class="{ active: currentStep >= 3 }">
          <div class="step-circle">3</div>
          <span class="step-label">完成注册</span>
        </div>
      </div>
      
      <!-- 注册卡片 -->
      <div class="register-card">
        <div class="card-header">
          <h2>{{ stepTitles[currentStep - 1] }}</h2>
          <p>{{ stepSubtitles[currentStep - 1] }}</p>
        </div>
        
        <el-form
          ref="registerFormRef"
          :model="registerForm"
          :rules="rules"
          class="register-form"
          label-position="top"
        >
          <!-- 第一步：账号信息 -->
          <div v-show="currentStep === 1" class="form-step">
            <el-form-item label="用户名" prop="username">
              <el-input
                v-model="registerForm.username"
                placeholder="请设置用户名"
                size="large"
                clearable
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请设置登录密码"
                size="large"
                show-password
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
              <div class="password-strength">
                <div class="strength-bar" :class="passwordStrength"></div>
                <span class="strength-text">{{ getPasswordStrengthText() }}</span>
              </div>
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                type="password"
                placeholder="请再次输入密码"
                size="large"
                show-password
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </div>
          
          <!-- 第二步：个人资料 -->
          <div v-show="currentStep === 2" class="form-step">
            <el-form-item label="真实姓名" prop="realName">
              <el-input
                v-model="registerForm.realName"
                placeholder="请输入您的真实姓名"
                size="large"
                clearable
              />
            </el-form-item>
            
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input
                    v-model="registerForm.phone"
                    placeholder="手机号码"
                    size="large"
                    clearable
                  >
                    <template #prefix>
                      <el-icon><Phone /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input
                    v-model="registerForm.email"
                    placeholder="电子邮箱"
                    size="large"
                    clearable
                  >
                    <template #prefix>
                      <el-icon><Message /></el-icon>
                    </template>
                  </el-input>
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="身份类型" prop="identityType">
                  <el-select
                    v-model="registerForm.identityType"
                    placeholder="请选择身份"
                    size="large"
                    style="width: 100%"
                  >
                    <el-option label="教师" value="TEACHER" />
                    <el-option label="学生" value="STUDENT" />
                    <el-option label="科研人员" value="RESEARCHER" />
                    <el-option label="外部用户" value="EXTERNAL" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="学号/工号" prop="studentId">
                  <el-input
                    v-model="registerForm.studentId"
                    placeholder="学号或工号"
                    size="large"
                    clearable
                  />
                </el-form-item>
              </el-col>
            </el-row>
            
            <el-form-item label="所属学院" prop="college">
              <el-input
                v-model="registerForm.college"
                placeholder="请输入所属学院"
                size="large"
                clearable
              />
            </el-form-item>
          </div>
          
          <!-- 第三步：完成注册 -->
          <div v-show="currentStep === 3" class="form-step success-step">
            <div class="success-icon">
              <el-icon><CircleCheck /></el-icon>
            </div>
            <h3>注册成功！</h3>
            <p>您已成功创建账号，现在可以开始使用平台了</p>
            
            <div class="account-info">
              <div class="info-item">
                <span class="label">用户名：</span>
                <span class="value">{{ registerForm.username }}</span>
              </div>
              <div class="info-item">
                <span class="label">真实姓名：</span>
                <span class="value">{{ registerForm.realName }}</span>
              </div>
              <div class="info-item">
                <span class="label">身份类型：</span>
                <span class="value">{{ getIdentityText(registerForm.identityType) }}</span>
              </div>
            </div>
          </div>
        </el-form>
        
        <!-- 操作按钮 -->
        <div class="form-actions">
          <el-button
            v-if="currentStep > 1 && currentStep < 3"
            size="large"
            @click="prevStep"
            class="action-btn"
          >
            上一步
          </el-button>
          
          <el-button
            v-if="currentStep < 2"
            type="primary"
            size="large"
            @click="nextStep"
            class="action-btn primary-btn"
          >
            下一步
          </el-button>
          
          <el-button
            v-if="currentStep === 2"
            type="primary"
            size="large"
            :loading="loading"
            @click="handleRegister"
            class="action-btn primary-btn"
          >
            完成注册
          </el-button>
          
          <el-button
            v-if="currentStep === 3"
            type="primary"
            size="large"
            @click="goToLogin"
            class="action-btn primary-btn"
          >
            立即登录
          </el-button>
        </div>
        
        <!-- 底部提示 -->
        <div class="form-footer">
          <p>已有账号？<router-link to="/login" class="login-link">立即登录</router-link></p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { register } from '@/api/user'
import { CircleCheck, User, Lock, Phone, Message } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()

const currentStep = ref(1)
const registerFormRef = ref(null)
const loading = ref(false)

const stepTitles = ['创建账号', '完善资料', '注册成功']
const stepSubtitles = [
  '设置您的登录账号和密码',
  '填写个人基本信息',
  '欢迎加入梧州学院设备共享平台'
]

const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: '',
  email: '',
  identityType: '',
  college: '',
  studentId: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.value.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  identityType: [
    { required: true, message: '请选择身份类型', trigger: 'change' }
  ]
}

const passwordStrength = computed(() => {
  const pwd = registerForm.value.password
  if (!pwd) return 'weak'
  if (pwd.length < 6) return 'weak'
  if (pwd.length >= 10 && /[A-Z]/.test(pwd) && /[a-z]/.test(pwd) && /[0-9]/.test(pwd)) return 'strong'
  if (pwd.length >= 8) return 'medium'
  return 'weak'
})

const getPasswordStrengthText = () => {
  const strength = passwordStrength.value
  const texts = {
    weak: '弱',
    medium: '中',
    strong: '强'
  }
  return texts[strength] || ''
}

const getIdentityText = (type) => {
  const types = {
    TEACHER: '教师',
    STUDENT: '学生',
    RESEARCHER: '科研人员',
    EXTERNAL: '外部用户'
  }
  return types[type] || ''
}

const nextStep = async () => {
  const fieldsToValidate = currentStep.value === 1 
    ? ['username', 'password', 'confirmPassword']
    : []
  
  if (fieldsToValidate.length > 0) {
    try {
      await registerFormRef.value.validateField(fieldsToValidate)
      currentStep.value++
    } catch (error) {
      // 验证失败
    }
  } else {
    currentStep.value++
  }
}

const prevStep = () => {
  currentStep.value--
}

const handleRegister = () => {
  registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await register(registerForm.value)
        currentStep.value = 3
      } catch (error) {
        ElMessage.error(error.message || '注册失败')
      } finally {
        loading.value = false
      }
    }
  })
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.register-page {
  min-height: 100vh;
  @include flex-center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: $spacing-2xl $spacing-lg;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: radial-gradient(circle at 20% 80%, rgba(255, 255, 255, 0.1) 0%, transparent 50%);
  }
}

.register-container {
  width: 100%;
  max-width: 800px;
  position: relative;
  z-index: 1;
}

// 进度条
.progress-bar {
  @include flex-between;
  margin-bottom: $spacing-3xl;
  padding: 0 $spacing-2xl;
  
  .progress-step {
    @include flex-center;
    flex-direction: column;
    gap: $spacing-sm;
    position: relative;
    
    .step-circle {
      width: 48px;
      height: 48px;
      @include flex-center;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.3);
      color: $white;
      font-weight: $font-bold;
      font-size: $font-lg;
      transition: all $transition-base;
    }
    
    .step-label {
      color: rgba(255, 255, 255, 0.7);
      font-size: $font-sm;
      white-space: nowrap;
      transition: all $transition-base;
    }
    
    &.active {
      .step-circle {
        background: $white;
        color: $primary-color;
        box-shadow: 0 4px 12px rgba(255, 255, 255, 0.3);
      }
      
      .step-label {
        color: $white;
        font-weight: $font-semibold;
      }
    }
    
    &.completed .step-circle {
      background: $success-color;
      color: $white;
    }
  }
  
  .progress-line {
    flex: 1;
    height: 2px;
    background: rgba(255, 255, 255, 0.3);
    margin: 0 $spacing-md;
    align-self: flex-start;
    margin-top: 24px;
    transition: all $transition-base;
    
    &.active {
      background: $white;
    }
  }
}

// 注册卡片
.register-card {
  background: $white;
  border-radius: $radius-2xl;
  padding: $spacing-3xl;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  
  .card-header {
    text-align: center;
    margin-bottom: $spacing-3xl;
    
    h2 {
      font-size: 28px;
      font-weight: $font-bold;
      color: $text-primary;
      margin-bottom: $spacing-sm;
    }
    
    p {
      font-size: $font-base;
      color: $text-secondary;
    }
  }
  
  .register-form {
    .form-step {
      min-height: 400px;
      @include fade-in;
    }
    
    :deep(.el-form-item__label) {
      font-weight: $font-medium;
      color: $text-primary;
    }
    
    :deep(.el-input__wrapper) {
      padding: 14px 16px;
      background: $gray-50;
      border: 1px solid transparent;
      box-shadow: none;
      
      &:hover {
        background: $white;
        border-color: $gray-300;
      }
      
      &.is-focus {
        background: $white;
        border-color: $primary-color;
        box-shadow: 0 0 0 3px rgba(26, 86, 219, 0.1);
      }
    }
    
    .password-strength {
      margin-top: 8px;
      @include flex-vertical-center;
      gap: $spacing-sm;
      
      .strength-bar {
        flex: 1;
        height: 4px;
        border-radius: $radius-full;
        background: $gray-200;
        position: relative;
        overflow: hidden;
        
        &::after {
          content: '';
          position: absolute;
          left: 0;
          top: 0;
          bottom: 0;
          border-radius: $radius-full;
          transition: all $transition-base;
        }
        
        &.weak::after {
          width: 33%;
          background: $danger-color;
        }
        
        &.medium::after {
          width: 66%;
          background: $warning-color;
        }
        
        &.strong::after {
          width: 100%;
          background: $success-color;
        }
      }
      
      .strength-text {
        font-size: $font-xs;
        color: $text-tertiary;
        min-width: 20px;
      }
    }
    
    // 成功步骤
    .success-step {
      @include flex-center;
      flex-direction: column;
      text-align: center;
      
      .success-icon {
        width: 80px;
        height: 80px;
        @include flex-center;
        background: linear-gradient(135deg, rgba(16, 185, 129, 0.1), rgba(52, 211, 153, 0.2));
        border-radius: 50%;
        color: $success-color;
        font-size: 48px;
        margin-bottom: $spacing-lg;
      }
      
      h3 {
        font-size: 24px;
        font-weight: $font-bold;
        color: $text-primary;
        margin-bottom: $spacing-sm;
      }
      
      p {
        font-size: $font-base;
        color: $text-secondary;
        margin-bottom: $spacing-xl;
      }
      
      .account-info {
        width: 100%;
        max-width: 400px;
        background: $gray-50;
        border-radius: $radius-lg;
        padding: $spacing-lg;
        margin-top: $spacing-lg;
        
        .info-item {
          @include flex-between;
          padding: $spacing-sm 0;
          
          .label {
            font-size: $font-sm;
            color: $text-secondary;
          }
          
          .value {
            font-size: $font-sm;
            font-weight: $font-medium;
            color: $text-primary;
          }
        }
      }
    }
  }
  
  .form-actions {
    @include flex-between;
    gap: $spacing-md;
    margin-top: $spacing-xl;
    
    .action-btn {
      flex: 1;
      height: 48px;
      font-size: $font-base;
      font-weight: $font-semibold;
      
      &.primary-btn {
        @include gradient-primary;
        border: none;
        
        &:hover {
          box-shadow: 0 6px 20px rgba(26, 86, 219, 0.4);
          transform: translateY(-2px);
        }
      }
    }
  }
  
  .form-footer {
    text-align: center;
    margin-top: $spacing-lg;
    padding-top: $spacing-lg;
    border-top: 1px solid $gray-200;
    
    p {
      font-size: $font-sm;
      color: $text-secondary;
      
      .login-link {
        color: $primary-color;
        font-weight: $font-medium;
        
        &:hover {
          color: $primary-light;
        }
      }
    }
  }
}
</style>