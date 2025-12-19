<template>
  <div class="user-login-container">
    <!-- 动态背景 -->
    <div class="bg-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
    </div>
    
    <!-- 顶部导航 -->
    <header class="login-header">
      <router-link to="/home" class="logo">
        <span class="logo-icon">🛒</span>
        <span class="logo-text">社区团购</span>
      </router-link>
      <div class="header-actions">
        <router-link to="/login" class="admin-link">管理员入口</router-link>
      </div>
    </header>
    
    <!-- 主内容 -->
    <main class="login-main">
      <div class="login-card">
        <!-- 左侧欢迎区 -->
        <div class="welcome-section">
          <div class="welcome-content">
            <h1>欢迎来到<br/>社区团购平台</h1>
            <p>新鲜好物，拼团更优惠</p>
            <div class="features">
              <div class="feature">
                <span class="icon">🍎</span>
                <span>新鲜直达</span>
              </div>
              <div class="feature">
                <span class="icon">💰</span>
                <span>拼团省钱</span>
              </div>
              <div class="feature">
                <span class="icon">🚚</span>
                <span>社区自提</span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 右侧表单区 -->
        <div class="form-section">
          <div class="form-tabs">
            <button 
              :class="['tab-btn', { active: activeTab === 'login' }]"
              @click="activeTab = 'login'"
            >登录</button>
            <button 
              :class="['tab-btn', { active: activeTab === 'register' }]"
              @click="activeTab = 'register'"
            >注册</button>
          </div>
          
          <!-- 登录表单 -->
          <div v-show="activeTab === 'login'" class="form-content">
            <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef">
              <el-form-item prop="phone">
                <el-input 
                  v-model="loginForm.phone" 
                  placeholder="请输入手机号"
                  size="large"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon><Phone /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item prop="password">
                <el-input 
                  v-model="loginForm.password" 
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  show-password
                  class="custom-input"
                  @keyup.enter="handleLogin"
                >
                  <template #prefix>
                    <el-icon><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <div class="form-options">
                <el-checkbox v-model="rememberMe">记住登录</el-checkbox>
                <a href="javascript:;" class="forgot-link">忘记密码？</a>
              </div>
              <el-button 
                type="primary" 
                size="large" 
                class="submit-btn"
                :loading="loading"
                @click="handleLogin"
              >
                登录
              </el-button>
            </el-form>
            
            <div class="social-login">
              <div class="divider"><span>其他登录方式</span></div>
              <div class="social-icons">
                <button class="social-btn wechat">
                  <span>微信</span>
                </button>
                <button class="social-btn sms">
                  <span>短信验证码</span>
                </button>
              </div>
            </div>
          </div>
          
          <!-- 注册表单 -->
          <div v-show="activeTab === 'register'" class="form-content">
            <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef">
              <el-form-item prop="phone">
                <el-input 
                  v-model="registerForm.phone" 
                  placeholder="请输入手机号"
                  size="large"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon><Phone /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item prop="code">
                <div class="code-input">
                  <el-input 
                    v-model="registerForm.code" 
                    placeholder="请输入验证码"
                    size="large"
                    class="custom-input"
                  >
                    <template #prefix>
                      <el-icon><Message /></el-icon>
                    </template>
                  </el-input>
                  <el-button 
                    type="primary" 
                    size="large"
                    :disabled="countdown > 0"
                    @click="sendCode"
                  >
                    {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
                  </el-button>
                </div>
              </el-form-item>
              <el-form-item prop="password">
                <el-input 
                  v-model="registerForm.password" 
                  type="password"
                  placeholder="请设置密码（6-20位）"
                  size="large"
                  show-password
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item prop="nickname">
                <el-input 
                  v-model="registerForm.nickname" 
                  placeholder="请输入昵称（选填）"
                  size="large"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon><User /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <div class="agreement">
                <el-checkbox v-model="agreeTerms">
                  我已阅读并同意<a href="#">《用户协议》</a>和<a href="#">《隐私政策》</a>
                </el-checkbox>
              </div>
              <el-button 
                type="primary" 
                size="large" 
                class="submit-btn"
                :loading="registering"
                @click="handleRegister"
              >
                注册
              </el-button>
            </el-form>
          </div>
          
          <!-- 团长入驻入口 -->
          <div class="leader-entry">
            <router-link to="/leader-apply">
              <span class="icon">👑</span>
              <span>想成为团长？立即入驻</span>
              <span class="arrow">→</span>
            </router-link>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Phone, Lock, Message, User } from '@element-plus/icons-vue'

const router = useRouter()
const activeTab = ref('login')
const loading = ref(false)
const registering = ref(false)
const rememberMe = ref(false)
const agreeTerms = ref(false)
const countdown = ref(0)
const loginFormRef = ref(null)
const registerFormRef = ref(null)

// 登录表单
const loginForm = reactive({
  phone: '',
  password: ''
})

const loginRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 注册表单
const registerForm = reactive({
  phone: '',
  code: '',
  password: '',
  nickname: ''
})

const registerRules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ]
}

// 发送验证码
const sendCode = () => {
  if (!registerForm.phone || !/^1[3-9]\d{9}$/.test(registerForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)
  ElMessage.success('验证码已发送')
}

// 登录
const handleLogin = async () => {
  await loginFormRef.value.validate()
  loading.value = true
  try {
    // 模拟登录
    const userInfo = {
      id: 100,
      phone: loginForm.phone,
      nickname: '用户' + loginForm.phone.slice(-4),
      userType: 0,
      avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
    }
    localStorage.setItem('token', 'user-token-' + Date.now())
    localStorage.setItem('userInfo', JSON.stringify(userInfo))
    localStorage.setItem('userId', String(userInfo.id))
    ElMessage.success('登录成功')
    router.push('/home')
  } finally {
    loading.value = false
  }
}

// 注册
const handleRegister = async () => {
  await registerFormRef.value.validate()
  if (!agreeTerms.value) {
    ElMessage.warning('请先同意用户协议')
    return
  }
  registering.value = true
  try {
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    loginForm.phone = registerForm.phone
  } finally {
    registering.value = false
  }
}
</script>

<style lang="scss" scoped>
.user-login-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #ff6b6b 0%, #feca57 50%, #48dbfb 100%);
  position: relative;
  overflow: hidden;
}

// 动态背景
.bg-shapes {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  z-index: 0;
  
  .shape {
    position: absolute;
    border-radius: 50%;
    opacity: 0.3;
    
    &.shape-1 {
      width: 500px;
      height: 500px;
      background: rgba(255, 255, 255, 0.2);
      top: -200px;
      right: -100px;
      animation: float1 20s infinite ease-in-out;
    }
    
    &.shape-2 {
      width: 300px;
      height: 300px;
      background: rgba(255, 255, 255, 0.15);
      bottom: -100px;
      left: -50px;
      animation: float2 15s infinite ease-in-out;
    }
    
    &.shape-3 {
      width: 200px;
      height: 200px;
      background: rgba(255, 255, 255, 0.1);
      top: 50%;
      left: 30%;
      animation: float3 18s infinite ease-in-out;
    }
  }
}

@keyframes float1 {
  0%, 100% { transform: translate(0, 0) rotate(0deg); }
  50% { transform: translate(-50px, 50px) rotate(180deg); }
}

@keyframes float2 {
  0%, 100% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(30px, -30px) scale(1.1); }
}

@keyframes float3 {
  0%, 100% { transform: translate(0, 0); }
  50% { transform: translate(-20px, 20px); }
}

// 顶部导航
.login-header {
  position: relative;
  z-index: 10;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 40px;
  
  .logo {
    display: flex;
    align-items: center;
    gap: 10px;
    text-decoration: none;
    
    .logo-icon {
      font-size: 32px;
    }
    
    .logo-text {
      font-size: 24px;
      font-weight: 700;
      color: #fff;
    }
  }
  
  .admin-link {
    color: rgba(255, 255, 255, 0.8);
    text-decoration: none;
    font-size: 14px;
    padding: 8px 16px;
    border: 1px solid rgba(255, 255, 255, 0.5);
    border-radius: 20px;
    transition: all 0.3s;
    
    &:hover {
      background: rgba(255, 255, 255, 0.2);
      color: #fff;
    }
  }
}

// 主内容
.login-main {
  position: relative;
  z-index: 10;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: calc(100vh - 80px);
  padding: 20px;
}

.login-card {
  display: flex;
  background: #fff;
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.15);
  max-width: 900px;
  width: 100%;
}

// 左侧欢迎区
.welcome-section {
  flex: 1;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 60px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .welcome-content {
    color: #fff;
    text-align: center;
    
    h1 {
      font-size: 32px;
      font-weight: 700;
      line-height: 1.4;
      margin-bottom: 16px;
    }
    
    p {
      font-size: 16px;
      opacity: 0.9;
      margin-bottom: 40px;
    }
    
    .features {
      display: flex;
      gap: 20px;
      justify-content: center;
      
      .feature {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 8px;
        padding: 16px;
        background: rgba(255, 255, 255, 0.1);
        border-radius: 12px;
        
        .icon {
          font-size: 28px;
        }
        
        span:last-child {
          font-size: 13px;
        }
      }
    }
  }
}

// 右侧表单区
.form-section {
  flex: 1;
  padding: 40px;
  
  .form-tabs {
    display: flex;
    gap: 20px;
    margin-bottom: 30px;
    
    .tab-btn {
      flex: 1;
      padding: 12px;
      border: none;
      background: #f5f7fa;
      border-radius: 12px;
      font-size: 16px;
      font-weight: 600;
      color: #909399;
      cursor: pointer;
      transition: all 0.3s;
      
      &.active {
        background: linear-gradient(135deg, #ff6b6b, #feca57);
        color: #fff;
      }
    }
  }
  
  .form-content {
    .custom-input {
      :deep(.el-input__wrapper) {
        border-radius: 12px;
        padding: 4px 16px;
        box-shadow: none;
        border: 2px solid #e4e7ed;
        
        &:hover {
          border-color: #c0c4cc;
        }
        
        &.is-focus {
          border-color: #ff6b6b;
        }
      }
    }
    
    .code-input {
      display: flex;
      gap: 12px;
      
      .el-input {
        flex: 1;
      }
      
      .el-button {
        white-space: nowrap;
        border-radius: 12px;
      }
    }
    
    .form-options {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      
      .forgot-link {
        color: #ff6b6b;
        text-decoration: none;
        font-size: 14px;
      }
    }
    
    .agreement {
      margin-bottom: 20px;
      
      a {
        color: #ff6b6b;
        text-decoration: none;
      }
    }
    
    .submit-btn {
      width: 100%;
      height: 50px;
      border-radius: 12px;
      font-size: 16px;
      font-weight: 600;
      background: linear-gradient(135deg, #ff6b6b, #feca57);
      border: none;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 25px rgba(255, 107, 107, 0.4);
      }
    }
  }
  
  .social-login {
    margin-top: 30px;
    
    .divider {
      display: flex;
      align-items: center;
      margin-bottom: 20px;
      
      &::before, &::after {
        content: '';
        flex: 1;
        height: 1px;
        background: #e4e7ed;
      }
      
      span {
        padding: 0 16px;
        color: #909399;
        font-size: 13px;
      }
    }
    
    .social-icons {
      display: flex;
      gap: 16px;
      
      .social-btn {
        flex: 1;
        padding: 12px;
        border: 2px solid #e4e7ed;
        border-radius: 12px;
        background: #fff;
        cursor: pointer;
        transition: all 0.3s;
        
        &:hover {
          border-color: #ff6b6b;
          color: #ff6b6b;
        }
        
        &.wechat:hover {
          border-color: #07c160;
          color: #07c160;
        }
      }
    }
  }
  
  .leader-entry {
    margin-top: 30px;
    padding-top: 20px;
    border-top: 1px solid #e4e7ed;
    
    a {
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      padding: 16px;
      background: linear-gradient(135deg, #ffecd2, #fcb69f);
      border-radius: 12px;
      text-decoration: none;
      color: #8b4513;
      font-weight: 500;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 8px 20px rgba(252, 182, 159, 0.4);
      }
      
      .icon {
        font-size: 20px;
      }
      
      .arrow {
        margin-left: auto;
      }
    }
  }
}

// 响应式
@media (max-width: 768px) {
  .login-card {
    flex-direction: column;
  }
  
  .welcome-section {
    padding: 40px 20px;
    
    .welcome-content h1 {
      font-size: 24px;
    }
    
    .features {
      flex-wrap: wrap;
    }
  }
  
  .form-section {
    padding: 30px 20px;
  }
}
</style>
