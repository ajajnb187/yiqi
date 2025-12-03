<template>
  <div class="login-page">
    <!-- 左侧品牌展示区 -->
    <div class="brand-section">
      <div class="brand-overlay"></div>
      <div class="brand-shapes">
        <div class="shape shape-1"></div>
        <div class="shape shape-2"></div>
        <div class="shape shape-3"></div>
      </div>
      
      <div class="brand-content">
        <div class="brand-logo">
          <div class="logo-icon">
            <el-icon><Platform /></el-icon>
          </div>
          <h1>梧州学院</h1>
          <p>大型仪器设备共享平台</p>
        </div>
        
        <div class="brand-features">
          <div class="feature-item" v-for="(feature, index) in features" :key="index">
            <div class="feature-icon">
              <el-icon :size="24" :component="feature.icon" />
            </div>
            <div class="feature-text">
              <h4>{{ feature.title }}</h4>
              <p>{{ feature.desc }}</p>
            </div>
          </div>
        </div>
        
        <div class="brand-footer">
          <p>连接高端科研设备 · 助力学术创新发展</p>
        </div>
      </div>
    </div>
    
    <!-- 右侧登录表单区 -->
    <div class="form-section">
      <div class="form-container">
        <div class="form-header">
          <h2>欢迎回来</h2>
          <p>登录您的账号，开启科研之旅</p>
        </div>
        
        <el-form
          ref="loginFormRef"
          :model="loginForm"
          :rules="rules"
          class="login-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <div class="form-item-wrapper">
              <label class="form-label">用户名</label>
              <el-input
                v-model="loginForm.username"
                placeholder="请输入您的用户名"
                size="large"
                clearable
              >
                <template #prefix>
                  <el-icon class="input-icon"><User /></el-icon>
                </template>
              </el-input>
            </div>
          </el-form-item>
          
          <el-form-item prop="password">
            <div class="form-item-wrapper">
              <label class="form-label">密码</label>
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入您的密码"
                size="large"
                show-password
              >
                <template #prefix>
                  <el-icon class="input-icon"><Lock /></el-icon>
                </template>
              </el-input>
            </div>
          </el-form-item>
          
          <div class="form-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
            <a href="#" class="forgot-link">忘记密码？</a>
          </div>
          
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            @click="handleLogin"
            class="submit-button"
          >
            <span v-if="!loading">立即登录</span>
            <span v-else>登录中...</span>
          </el-button>
        </el-form>
        
        <div class="form-footer">
          <p>还没有账号？<router-link to="/register" class="register-link">立即注册</router-link></p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Platform, User, Lock, Clock, CircleCheck, Cpu } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginFormRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = ref({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const features = [
  {
    icon: Clock,
    title: '在线预约',
    desc: '7×24小时随时预约设备'
  },
  {
    icon: CircleCheck,
    title: '安全可靠',
    desc: '专业团队保障数据安全'
  },
  {
    icon: Cpu,
    title: '智能管理',
    desc: '高效的设备资源调度'
  }
]

const handleLogin = () => {
  loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const userData = await userStore.userLogin(loginForm.value.username, loginForm.value.password)
        ElMessage.success('登录成功')
        console.log("完整用户数据:", userData)
        console.log("用户角色:", userData.role)
        
        // 根据用户角色跳转到不同页面
        if (userData.role === 'admin') {
          // 管理员跳转到后台管理系统
          router.push('/admin/dashboard')
        } else {
          // 普通用户跳转到前台首页
          const redirect = route.query.redirect || '/home'
          router.push(redirect)
        }
      } catch (error) {
        ElMessage.error(error.message || '登录失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped lang="scss">
@use '@/styles/variables' as *;
@use '@/styles/mixins' as *;

.login-page {
  display: flex;
  min-height: 100vh;
  background: $bg-secondary;
}

// 左侧品牌区
.brand-section {
  position: relative;
  flex: 1;
  @include gradient-primary;
  padding: $spacing-3xl;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  
  .brand-overlay {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: radial-gradient(circle at 30% 50%, rgba(255, 255, 255, 0.1) 0%, transparent 60%);
  }
  
  .brand-shapes {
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
        width: 500px;
        height: 500px;
        top: -250px;
        left: -200px;
        animation: float 25s infinite ease-in-out;
      }
      
      &.shape-2 {
        width: 350px;
        height: 350px;
        bottom: -150px;
        right: -100px;
        animation: float 20s infinite ease-in-out reverse;
      }
      
      &.shape-3 {
        width: 200px;
        height: 200px;
        top: 40%;
        right: 15%;
        animation: float 15s infinite ease-in-out;
      }
    }
  }
  
  .brand-content {
    position: relative;
    z-index: 2;
    max-width: 500px;
    color: $white;
    
    .brand-logo {
      text-align: center;
      margin-bottom: $spacing-3xl;
      @include fade-in;
      
      .logo-icon {
        width: 80px;
        height: 80px;
        @include flex-center;
        background: rgba(255, 255, 255, 0.2);
        border-radius: $radius-2xl;
        margin: 0 auto $spacing-lg;
        font-size: 40px;
        backdrop-filter: blur(10px);
      }
      
      h1 {
        font-size: 36px;
        font-weight: $font-bold;
        margin-bottom: $spacing-sm;
      }
      
      p {
        font-size: $font-lg;
        opacity: 0.9;
      }
    }
    
    .brand-features {
      margin-bottom: $spacing-3xl;
      
      .feature-item {
        @include flex-vertical-center;
        gap: $spacing-lg;
        padding: $spacing-lg;
        margin-bottom: $spacing-md;
        background: rgba(255, 255, 255, 0.1);
        border-radius: $radius-lg;
        backdrop-filter: blur(10px);
        @include fade-in;
        
        &:nth-child(1) { animation-delay: 0.2s; }
        &:nth-child(2) { animation-delay: 0.3s; }
        &:nth-child(3) { animation-delay: 0.4s; }
        
        .feature-icon {
          width: 48px;
          height: 48px;
          @include flex-center;
          background: rgba(255, 255, 255, 0.2);
          border-radius: $radius-md;
          flex-shrink: 0;
        }
        
        .feature-text {
          h4 {
            font-size: $font-base;
            font-weight: $font-semibold;
            margin-bottom: 4px;
          }
          
          p {
            font-size: $font-sm;
            opacity: 0.8;
          }
        }
      }
    }
    
    .brand-footer {
      text-align: center;
      padding-top: $spacing-lg;
      border-top: 1px solid rgba(255, 255, 255, 0.2);
      
      p {
        font-size: $font-sm;
        opacity: 0.7;
      }
    }
  }
  
  @include responsive(md) {
    display: none;
  }
}

// 右侧表单区
.form-section {
  width: 520px;
  background: $white;
  @include flex-center;
  padding: $spacing-2xl;
  
  @include responsive(md) {
    width: 100%;
  }
  
  .form-container {
    width: 100%;
    max-width: 400px;
  }
  
  .form-header {
    text-align: center;
    margin-bottom: $spacing-3xl;
    
    h2 {
      font-size: 32px;
      font-weight: $font-bold;
      color: $text-primary;
      margin-bottom: $spacing-sm;
    }
    
    p {
      font-size: $font-base;
      color: $text-secondary;
    }
  }
  
  .login-form {
    .form-item-wrapper {
      .form-label {
        display: block;
        font-size: $font-sm;
        font-weight: $font-medium;
        color: $text-primary;
        margin-bottom: 8px;
      }
      
      .input-icon {
        color: $text-tertiary;
      }
    }
    
    :deep(.el-input__wrapper) {
      padding: 14px 16px;
      background: $gray-50;
      border: 1px solid transparent;
      box-shadow: none;
      transition: all $transition-base;
      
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
    
    .form-options {
      @include flex-between;
      margin-bottom: $spacing-lg;
      
      .forgot-link {
        font-size: $font-sm;
        color: $primary-color;
        
        &:hover {
          color: $primary-light;
        }
      }
    }
    
    .submit-button {
      width: 100%;
      height: 48px;
      font-size: $font-base;
      font-weight: $font-semibold;
      @include gradient-primary;
      border: none;
      
      &:hover {
        box-shadow: 0 6px 20px rgba(26, 86, 219, 0.4);
        transform: translateY(-2px);
      }
      
      &:active {
        transform: translateY(0);
      }
    }
  }
  
  .form-footer {
    text-align: center;
    margin-top: $spacing-xl;
    padding-top: $spacing-xl;
    border-top: 1px solid $gray-200;
    
    p {
      font-size: $font-sm;
      color: $text-secondary;
      
      .register-link {
        color: $primary-color;
        font-weight: $font-medium;
        
        &:hover {
          color: $primary-light;
          text-decoration: underline;
        }
      }
    }
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-30px) rotate(180deg);
  }
}
</style>