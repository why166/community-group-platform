<template>
  <div class="login-container">
    <!-- 动态背景 -->
    <div class="bg-animation">
      <div class="bg-circle circle-1"></div>
      <div class="bg-circle circle-2"></div>
      <div class="bg-circle circle-3"></div>
      <div class="bg-circle circle-4"></div>
    </div>
    
    <!-- 左侧品牌区域 -->
    <div class="login-brand">
      <div class="brand-content">
        <div class="brand-icon">
          <svg viewBox="0 0 100 100" class="brand-svg">
            <circle cx="50" cy="50" r="45" fill="none" stroke="rgba(255,255,255,0.3)" stroke-width="2"/>
            <circle cx="50" cy="50" r="35" fill="none" stroke="rgba(255,255,255,0.5)" stroke-width="2"/>
            <circle cx="50" cy="50" r="25" fill="rgba(255,255,255,0.8)"/>
            <path d="M35 50 L45 60 L65 40" stroke="#667eea" stroke-width="4" fill="none" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <h1 class="brand-title">社区团购平台</h1>
        <p class="brand-subtitle">管理后台 · Admin Console</p>
        <div class="brand-features">
          <div class="feature-item">
            <span class="feature-icon">📊</span>
            <span>数据分析</span>
          </div>
          <div class="feature-item">
            <span class="feature-icon">🛒</span>
            <span>商品管理</span>
          </div>
          <div class="feature-item">
            <span class="feature-icon">👥</span>
            <span>团长管理</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 右侧登录区域 -->
    <div class="login-panel">
      <div class="login-box">
        <div class="login-header">
          <h2>欢迎回来</h2>
          <p>请登录您的管理员账户</p>
        </div>
        
        <el-form :model="form" :rules="rules" ref="formRef" class="login-form">
          <el-form-item prop="username">
            <el-input 
              v-model="form.username" 
              placeholder="请输入用户名"
              size="large"
              :prefix-icon="User"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input 
              v-model="form.password" 
              type="password" 
              placeholder="请输入密码"
              size="large"
              show-password
              :prefix-icon="Lock"
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          
          <div class="login-options">
            <el-checkbox v-model="rememberMe">记住我</el-checkbox>
            <a href="javascript:;" class="forgot-link">忘记密码？</a>
          </div>
          
          <el-form-item>
            <el-button 
              type="primary" 
              size="large" 
              :loading="loading"
              class="login-btn"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="login-divider">
          <span>或</span>
        </div>
        
        <div class="login-actions">
          <router-link to="/register" class="action-link">
            <el-button size="large" class="register-btn">
              注册新账户
            </el-button>
          </router-link>
        </div>
        
        <div class="login-footer">
          <p>普通用户？<router-link to="/user-login" class="user-link">前往用户登录</router-link></p>
          <p class="demo-account">演示账号：admin / admin123</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { login } from '@/api/user'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)
const rememberMe = ref(false)

// 表单数据
const form = reactive({
  username: '',
  password: ''
})

// 表单验证规则
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

/**
 * 登录
 */
const handleLogin = async () => {
  await formRef.value.validate()
  
  loading.value = true
  try {
    const res = await login(form)
    if (res.code === 200) {
      const token = res.data.accessToken || res.data.token
      const userInfo = res.data.userInfo
      
      // 检查是否为管理员
      if (userInfo.userType !== 2) {
        ElMessage.warning('您不是管理员，请前往用户登录页面')
        return
      }
      
      // 存储登录信息
      localStorage.setItem('token', token)
      localStorage.setItem('userInfo', JSON.stringify(userInfo))
      localStorage.setItem('userId', String(userInfo.id))
      
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.response?.data?.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  position: relative;
  overflow: hidden;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

// 动态背景动画
.bg-animation {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 0;
  
  .bg-circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
    animation: float 15s infinite ease-in-out;
    
    &.circle-1 {
      width: 300px;
      height: 300px;
      top: -100px;
      left: -100px;
      animation-delay: 0s;
    }
    
    &.circle-2 {
      width: 200px;
      height: 200px;
      top: 50%;
      left: 20%;
      animation-delay: -5s;
    }
    
    &.circle-3 {
      width: 400px;
      height: 400px;
      bottom: -150px;
      right: -100px;
      animation-delay: -10s;
    }
    
    &.circle-4 {
      width: 150px;
      height: 150px;
      top: 30%;
      right: 30%;
      animation-delay: -7s;
    }
  }
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
    opacity: 0.1;
  }
  50% {
    transform: translateY(-30px) rotate(180deg);
    opacity: 0.2;
  }
}

// 左侧品牌区域
.login-brand {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
  padding: 40px;
  
  .brand-content {
    text-align: center;
    color: #fff;
    
    .brand-icon {
      margin-bottom: 30px;
      
      .brand-svg {
        width: 120px;
        height: 120px;
        animation: pulse 2s infinite ease-in-out;
      }
    }
    
    .brand-title {
      font-size: 42px;
      font-weight: 700;
      margin-bottom: 12px;
      text-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
    }
    
    .brand-subtitle {
      font-size: 16px;
      opacity: 0.8;
      margin-bottom: 50px;
      letter-spacing: 2px;
    }
    
    .brand-features {
      display: flex;
      gap: 40px;
      justify-content: center;
      
      .feature-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 10px;
        padding: 20px;
        background: rgba(255, 255, 255, 0.1);
        border-radius: 16px;
        backdrop-filter: blur(10px);
        transition: all 0.3s ease;
        
        &:hover {
          transform: translateY(-5px);
          background: rgba(255, 255, 255, 0.2);
        }
        
        .feature-icon {
          font-size: 32px;
        }
        
        span:last-child {
          font-size: 14px;
          font-weight: 500;
        }
      }
    }
  }
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

// 右侧登录区域
.login-panel {
  width: 480px;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
  position: relative;
  z-index: 1;
  box-shadow: -20px 0 60px rgba(0, 0, 0, 0.1);
  
  .login-box {
    width: 100%;
    max-width: 360px;
    padding: 40px;
    
    .login-header {
      margin-bottom: 40px;
      
      h2 {
        font-size: 28px;
        font-weight: 700;
        color: #1a1a2e;
        margin-bottom: 8px;
      }
      
      p {
        font-size: 14px;
        color: #909399;
      }
    }
    
    .login-form {
      .el-form-item {
        margin-bottom: 24px;
      }
      
      :deep(.el-input__wrapper) {
        height: 50px;
        border-radius: 12px;
        box-shadow: none;
        border: 2px solid #e4e7ed;
        transition: all 0.3s ease;
        
        &:hover {
          border-color: #c0c4cc;
        }
        
        &.is-focus {
          border-color: #667eea;
          box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
        }
      }
      
      :deep(.el-input__inner) {
        font-size: 15px;
      }
      
      .login-options {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 24px;
        
        .forgot-link {
          color: #667eea;
          font-size: 14px;
          text-decoration: none;
          
          &:hover {
            text-decoration: underline;
          }
        }
      }
      
      .login-btn {
        width: 100%;
        height: 50px;
        border-radius: 12px;
        font-size: 16px;
        font-weight: 600;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border: none;
        transition: all 0.3s ease;
        
        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
        }
        
        &:active {
          transform: translateY(0);
        }
      }
    }
    
    .login-divider {
      display: flex;
      align-items: center;
      margin: 24px 0;
      
      &::before,
      &::after {
        content: '';
        flex: 1;
        height: 1px;
        background: #e4e7ed;
      }
      
      span {
        padding: 0 16px;
        color: #909399;
        font-size: 14px;
      }
    }
    
    .login-actions {
      .action-link {
        text-decoration: none;
      }
      
      .register-btn {
        width: 100%;
        height: 50px;
        border-radius: 12px;
        font-size: 16px;
        font-weight: 600;
        border: 2px solid #667eea;
        color: #667eea;
        background: transparent;
        transition: all 0.3s ease;
        
        &:hover {
          background: rgba(102, 126, 234, 0.1);
          transform: translateY(-2px);
        }
      }
    }
    
    .login-footer {
      margin-top: 30px;
      text-align: center;
      
      p {
        font-size: 14px;
        color: #909399;
        margin-bottom: 8px;
      }
      
      .user-link {
        color: #667eea;
        text-decoration: none;
        font-weight: 500;
        
        &:hover {
          text-decoration: underline;
        }
      }
      
      .demo-account {
        font-size: 12px;
        color: #c0c4cc;
        margin-top: 16px;
      }
    }
  }
}

// 响应式设计
@media (max-width: 1024px) {
  .login-brand {
    display: none;
  }
  
  .login-panel {
    width: 100%;
  }
}
</style>
