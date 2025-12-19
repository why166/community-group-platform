<template>
  <div class="login-page">
    <!-- 动态背景 -->
    <div class="bg-shapes">
      <div class="shape shape-1"></div>
      <div class="shape shape-2"></div>
      <div class="shape shape-3"></div>
    </div>
    
    <div class="login-container">
      <!-- 左侧欢迎区 -->
      <div class="welcome-section">
        <div class="welcome-content">
          <div class="logo">
            <span class="logo-icon">🌿</span>
            <span class="logo-text">社区团购</span>
          </div>
          <h1>欢迎来到<br/>社区团购平台</h1>
          <p>优质农产品 · 产地直供 · 助力乡村振兴</p>
          <div class="features">
            <div class="feature">
              <span class="icon">🍎</span>
              <span>新鲜直达</span>
            </div>
            <div class="feature">
              <span class="icon">💰</span>
              <span>品质保障</span>
            </div>
            <div class="feature">
              <span class="icon">🤝</span>
              <span>助农惠农</span>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 右侧表单区 -->
      <div class="form-section">
        <div class="form-card">
          <div class="form-header">
            <div class="form-logo">
              <div class="logo-circle">🌿</div>
            </div>
            <h2>用户登录</h2>
            <p>登录您的账户，开启购物之旅</p>
          </div>
          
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
              <el-form-item prop="username">
                <el-input 
                  v-model="loginForm.username" 
                  placeholder="请输入用户名"
                  size="large"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon><User /></el-icon>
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
                登 录
              </el-button>
            </el-form>
            
            <div class="form-footer">
              <p>还没有账号？<a href="javascript:;" @click="activeTab = 'register'">立即注册</a></p>
            </div>
          </div>
          
          <!-- 注册表单 -->
          <div v-show="activeTab === 'register'" class="form-content">
            <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef">
              <el-form-item prop="username">
                <el-input 
                  v-model="registerForm.username" 
                  placeholder="请输入用户名（4-20位）"
                  size="large"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon><User /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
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
              <el-form-item prop="confirmPassword">
                <el-input 
                  v-model="registerForm.confirmPassword" 
                  type="password"
                  placeholder="请确认密码"
                  size="large"
                  show-password
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item prop="captcha">
                <div class="captcha-input">
                  <el-input 
                    v-model="registerForm.captcha" 
                    placeholder="请输入图形验证码"
                    size="large"
                    class="custom-input"
                  >
                    <template #prefix>
                      <el-icon><Picture /></el-icon>
                    </template>
                  </el-input>
                  <div class="captcha-img" @click="refreshCaptcha">
                    <img :src="captchaUrl" alt="验证码" />
                  </div>
                </div>
              </el-form-item>
              <el-form-item prop="nickname">
                <el-input 
                  v-model="registerForm.nickname" 
                  placeholder="请输入昵称（选填）"
                  size="large"
                  class="custom-input"
                >
                  <template #prefix>
                    <el-icon><UserFilled /></el-icon>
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
                注 册
              </el-button>
            </el-form>
            
            <div class="form-footer">
              <p>已有账号？<a href="javascript:;" @click="activeTab = 'login'">立即登录</a></p>
            </div>
          </div>
          
          <div class="copyright">
            © 2025 社区团购平台 All Rights Reserved
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Phone, Picture, UserFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { login, register } from '@/api/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeTab = ref('login')
const loading = ref(false)
const registering = ref(false)
const rememberMe = ref(false)
const agreeTerms = ref(false)
const loginFormRef = ref(null)
const registerFormRef = ref(null)

// 图形验证码URL
const captchaUrl = ref('')

// 刷新验证码
const refreshCaptcha = () => {
  // 生成简单的前端验证码（实际项目应从后端获取）
  const canvas = document.createElement('canvas')
  canvas.width = 120
  canvas.height = 40
  const ctx = canvas.getContext('2d')
  
  // 背景
  ctx.fillStyle = '#f0f0f0'
  ctx.fillRect(0, 0, 120, 40)
  
  // 生成随机验证码
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789'
  let code = ''
  for (let i = 0; i < 4; i++) {
    code += chars[Math.floor(Math.random() * chars.length)]
  }
  window._captchaCode = code
  
  // 绘制文字
  ctx.font = 'bold 24px Arial'
  ctx.fillStyle = '#52c41a'
  for (let i = 0; i < 4; i++) {
    ctx.save()
    ctx.translate(15 + i * 25, 28)
    ctx.rotate((Math.random() - 0.5) * 0.4)
    ctx.fillText(code[i], 0, 0)
    ctx.restore()
  }
  
  // 干扰线
  for (let i = 0; i < 4; i++) {
    ctx.strokeStyle = `rgba(${Math.random()*255},${Math.random()*255},${Math.random()*255},0.5)`
    ctx.beginPath()
    ctx.moveTo(Math.random() * 120, Math.random() * 40)
    ctx.lineTo(Math.random() * 120, Math.random() * 40)
    ctx.stroke()
  }
  
  captchaUrl.value = canvas.toDataURL()
}

// 登录表单
const loginForm = reactive({
  username: '',
  password: ''
})

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

// 确认密码验证
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

// 验证码验证
const validateCaptcha = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入验证码'))
  } else if (value.toUpperCase() !== window._captchaCode) {
    callback(new Error('验证码错误'))
  } else {
    callback()
  }
}

// 注册表单
const registerForm = reactive({
  username: '',
  phone: '',
  password: '',
  confirmPassword: '',
  captcha: '',
  nickname: ''
})

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度4-20位', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { validator: validateCaptcha, trigger: 'blur' }
  ]
}

// 登录
const handleLogin = async () => {
  await loginFormRef.value.validate()
  loading.value = true
  try {
    const res = await login(loginForm)
    // 后端返回的是 accessToken 和 userInfo
    const token = res.data.accessToken || res.data.token
    const userInfo = res.data.userInfo
    userStore.login(token, userInfo)
    ElMessage.success('登录成功')
    const redirect = route.query.redirect || '/'
    router.push(redirect)
  } catch (error) {
    console.error('登录失败:', error)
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
    const submitData = {
      username: registerForm.username,
      phone: registerForm.phone,
      password: registerForm.password,
      confirmPassword: registerForm.confirmPassword,
      nickname: registerForm.nickname || registerForm.username
    }
    await register(submitData)
    ElMessage.success('注册成功，请登录')
    activeTab.value = 'login'
    loginForm.username = registerForm.username
    // 重置注册表单
    Object.assign(registerForm, {
      username: '',
      phone: '',
      password: '',
      confirmPassword: '',
      captcha: '',
      nickname: ''
    })
    refreshCaptcha()
  } catch (error) {
    console.error('注册失败:', error)
    refreshCaptcha()
  } finally {
    registering.value = false
  }
}

onMounted(() => {
  if (route.query.tab === 'register') {
    activeTab.value = 'register'
  }
  refreshCaptcha()
})
</script>

<style lang="scss" scoped>
$primary-color: #52c41a;
$primary-light: #73d13d;
$primary-dark: #389e0d;

.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #52c41a 0%, #73d13d 50%, #95de64 100%);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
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
    opacity: 0.2;
    
    &.shape-1 {
      width: 500px;
      height: 500px;
      background: rgba(255, 255, 255, 0.3);
      top: -200px;
      right: -100px;
      animation: float1 20s infinite ease-in-out;
    }
    
    &.shape-2 {
      width: 300px;
      height: 300px;
      background: rgba(255, 255, 255, 0.2);
      bottom: -100px;
      left: -50px;
      animation: float2 15s infinite ease-in-out;
    }
    
    &.shape-3 {
      width: 200px;
      height: 200px;
      background: rgba(255, 255, 255, 0.15);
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

.login-container {
  position: relative;
  z-index: 10;
  display: flex;
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.15);
  max-width: 900px;
  width: 90%;
}

// 左侧欢迎区
.welcome-section {
  flex: 1;
  background: linear-gradient(135deg, rgba(82, 196, 26, 0.9), rgba(56, 158, 13, 0.95));
  padding: 60px 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  
  .welcome-content {
    color: #fff;
    
    .logo {
      display: flex;
      align-items: center;
      gap: 10px;
      margin-bottom: 30px;
      
      .logo-icon {
        font-size: 36px;
      }
      
      .logo-text {
        font-size: 24px;
        font-weight: 700;
      }
    }
    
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
      
      .feature {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 8px;
        padding: 16px;
        background: rgba(255, 255, 255, 0.15);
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
  display: flex;
  flex-direction: column;
  
  .form-card {
    flex: 1;
    display: flex;
    flex-direction: column;
  }
  
  .form-header {
    text-align: center;
    margin-bottom: 30px;
    
    .form-logo {
      margin-bottom: 16px;
      
      .logo-circle {
        width: 60px;
        height: 60px;
        background: linear-gradient(135deg, $primary-color, $primary-light);
        border-radius: 16px;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        font-size: 28px;
      }
    }
    
    h2 {
      font-size: 24px;
      color: #333;
      margin-bottom: 8px;
    }
    
    p {
      font-size: 14px;
      color: #999;
    }
  }
  
  .form-tabs {
    display: flex;
    gap: 0;
    margin-bottom: 30px;
    background: #f5f5f5;
    border-radius: 8px;
    padding: 4px;
    
    .tab-btn {
      flex: 1;
      padding: 10px;
      border: none;
      background: transparent;
      border-radius: 6px;
      font-size: 15px;
      font-weight: 500;
      color: #666;
      cursor: pointer;
      transition: all 0.3s;
      
      &.active {
        background: $primary-color;
        color: #fff;
      }
    }
  }
  
  .form-content {
    flex: 1;
    
    .custom-input {
      :deep(.el-input__wrapper) {
        border-radius: 8px;
        padding: 4px 16px;
        box-shadow: none;
        border: 2px solid #e4e7ed;
        
        &:hover {
          border-color: #c0c4cc;
        }
        
        &.is-focus {
          border-color: $primary-color;
        }
      }
    }
    
    .captcha-input {
      display: flex;
      gap: 12px;
      
      .el-input {
        flex: 1;
      }
      
      .captcha-img {
        width: 120px;
        height: 40px;
        border-radius: 8px;
        overflow: hidden;
        cursor: pointer;
        border: 2px solid #e4e7ed;
        flex-shrink: 0;
        
        img {
          width: 100%;
          height: 100%;
          object-fit: cover;
        }
        
        &:hover {
          border-color: $primary-color;
        }
      }
    }
    
    .form-options {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      
      .forgot-link {
        color: $primary-color;
        text-decoration: none;
        font-size: 14px;
      }
    }
    
    .agreement {
      margin-bottom: 20px;
      
      a {
        color: $primary-color;
        text-decoration: none;
      }
    }
    
    .submit-btn {
      width: 100%;
      height: 48px;
      border-radius: 8px;
      font-size: 16px;
      font-weight: 600;
      background: $primary-color;
      border-color: $primary-color;
      
      &:hover {
        background: $primary-light;
        border-color: $primary-light;
      }
    }
  }
  
  .form-footer {
    text-align: center;
    margin-top: 20px;
    
    p {
      color: #999;
      font-size: 14px;
      
      a {
        color: $primary-color;
        text-decoration: none;
        font-weight: 500;
      }
    }
  }
  
  .copyright {
    text-align: center;
    margin-top: auto;
    padding-top: 20px;
    font-size: 12px;
    color: #999;
  }
}

// 响应式
@media (max-width: 768px) {
  .login-container {
    flex-direction: column;
    max-width: 400px;
  }
  
  .welcome-section {
    padding: 40px 20px;
    
    .welcome-content {
      h1 {
        font-size: 24px;
      }
      
      .features {
        flex-wrap: wrap;
        justify-content: center;
      }
    }
  }
  
  .form-section {
    padding: 30px 20px;
  }
}
</style>
