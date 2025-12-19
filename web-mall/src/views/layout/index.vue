<template>
  <div class="mall-layout">
    <!-- 顶部导航 -->
    <header class="mall-header">
      <div class="header-container">
        <router-link to="/" class="logo">
          <span class="logo-icon">🌿</span>
          <span class="logo-text">社区团购</span>
        </router-link>
        
        <nav class="nav-menu">
          <router-link to="/" class="nav-item" :class="{ active: $route.path === '/' }">首页</router-link>
          <router-link to="/category" class="nav-item" :class="{ active: $route.path === '/category' }">产品分类</router-link>
          <router-link to="/group" class="nav-item" :class="{ active: $route.path.startsWith('/group') }">拼团活动</router-link>
          <router-link to="/seckill" class="nav-item" :class="{ active: $route.path === '/seckill' }">限时秒杀</router-link>
          <router-link to="/leader-apply" class="nav-item" :class="{ active: $route.path === '/leader-apply' }">团长入驻</router-link>
        </nav>
        
        <div class="header-search">
          <el-input 
            v-model="searchKeyword" 
            placeholder="搜索商品" 
            class="search-input"
            @keyup.enter="handleSearch"
          >
            <template #suffix>
              <el-icon class="search-icon" @click="handleSearch"><Search /></el-icon>
            </template>
          </el-input>
        </div>
        
        <div class="header-actions">
          <template v-if="userStore.isLoggedIn">
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" :src="userStore.avatar">
                  {{ userStore.nickname?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.nickname }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="user">个人中心</el-dropdown-item>
                  <el-dropdown-item command="orders">我的订单</el-dropdown-item>
                  <el-dropdown-item command="groups">我的拼团</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="action-btn login-btn">登录</router-link>
            <router-link to="/login?tab=register" class="action-btn register-btn">注册</router-link>
          </template>
        </div>
      </div>
    </header>
    
    <!-- 主内容区 -->
    <main class="mall-main">
      <router-view />
    </main>
    
    <!-- 底部 -->
    <footer class="mall-footer">
      <div class="footer-container">
        <div class="footer-links">
          <div class="link-group">
            <h4>关于我们</h4>
            <a href="#">平台介绍</a>
            <a href="#">联系我们</a>
            <a href="#">加入我们</a>
          </div>
          <div class="link-group">
            <h4>帮助中心</h4>
            <a href="#">新手指南</a>
            <a href="#">常见问题</a>
            <a href="#">售后服务</a>
          </div>
          <div class="link-group">
            <h4>商家服务</h4>
            <a href="#">团长入驻</a>
            <a href="#">供应商合作</a>
            <a href="#">商家后台</a>
          </div>
        </div>
        <div class="footer-bottom">
          <p>© 2025 社区团购平台 All Rights Reserved</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const searchKeyword = ref('')

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({ path: '/category', query: { keyword: searchKeyword.value } })
  }
}

const handleCommand = (command) => {
  switch (command) {
    case 'user':
      router.push('/user')
      break
    case 'orders':
      router.push('/user?tab=orders')
      break
    case 'groups':
      router.push('/user?tab=groups')
      break
    case 'logout':
      userStore.logout()
      ElMessage.success('已退出登录')
      router.push('/')
      break
  }
}
</script>

<style lang="scss" scoped>
$primary-color: #52c41a;
$primary-light: #73d13d;

.mall-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.mall-header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  position: sticky;
  top: 0;
  z-index: 100;
  
  .header-container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
    height: 64px;
    display: flex;
    align-items: center;
    gap: 40px;
  }
  
  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    text-decoration: none;
    
    .logo-icon {
      font-size: 28px;
    }
    
    .logo-text {
      font-size: 20px;
      font-weight: 700;
      color: $primary-color;
    }
  }
  
  .nav-menu {
    display: flex;
    gap: 32px;
    
    .nav-item {
      color: #666;
      text-decoration: none;
      font-size: 15px;
      padding: 8px 0;
      border-bottom: 2px solid transparent;
      transition: all 0.3s;
      
      &:hover, &.active {
        color: $primary-color;
        border-bottom-color: $primary-color;
      }
    }
  }
  
  .header-search {
    flex: 1;
    max-width: 300px;
    
    .search-input {
      :deep(.el-input__wrapper) {
        border-radius: 20px;
        background: #f5f5f5;
        box-shadow: none;
        
        &:hover, &.is-focus {
          background: #fff;
          box-shadow: 0 0 0 1px $primary-color;
        }
      }
    }
    
    .search-icon {
      cursor: pointer;
      color: #999;
      
      &:hover {
        color: $primary-color;
      }
    }
  }
  
  .header-actions {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      
      .username {
        color: #333;
        font-size: 14px;
      }
    }
    
    .action-btn {
      padding: 8px 20px;
      border-radius: 20px;
      font-size: 14px;
      text-decoration: none;
      transition: all 0.3s;
      
      &.login-btn {
        color: $primary-color;
        border: 1px solid $primary-color;
        
        &:hover {
          background: $primary-color;
          color: #fff;
        }
      }
      
      &.register-btn {
        background: $primary-color;
        color: #fff;
        
        &:hover {
          background: $primary-light;
        }
      }
    }
  }
}

.mall-main {
  flex: 1;
  background: #f5f5f5;
}

.mall-footer {
  background: #333;
  color: #fff;
  padding: 40px 0 20px;
  
  .footer-container {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
  }
  
  .footer-links {
    display: flex;
    gap: 80px;
    padding-bottom: 30px;
    border-bottom: 1px solid #444;
    
    .link-group {
      h4 {
        font-size: 16px;
        margin-bottom: 16px;
        color: #fff;
      }
      
      a {
        display: block;
        color: #999;
        font-size: 14px;
        margin-bottom: 10px;
        text-decoration: none;
        
        &:hover {
          color: $primary-color;
        }
      }
    }
  }
  
  .footer-bottom {
    padding-top: 20px;
    text-align: center;
    
    p {
      color: #666;
      font-size: 13px;
    }
  }
}
</style>
