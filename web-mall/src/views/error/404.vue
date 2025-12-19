<template>
  <div class="error-page">
    <div class="error-content">
      <div class="error-icon">🔍</div>
      <h1>404</h1>
      <p>抱歉，您访问的页面不存在</p>
      <div class="error-actions">
        <el-button type="primary" @click="goHome">返回首页</el-button>
        <el-button @click="goBack">返回上页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}

const goBack = () => {
  router.go(-1)
}
</script>

<style lang="scss" scoped>
.error-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f5f5, #e8e8e8);
}

.error-content {
  text-align: center;
  
  .error-icon {
    font-size: 80px;
    margin-bottom: 20px;
  }
  
  h1 {
    font-size: 120px;
    font-weight: 700;
    color: #52c41a;
    margin: 0;
    line-height: 1;
  }
  
  p {
    font-size: 18px;
    color: #666;
    margin: 20px 0 40px;
  }
  
  .error-actions {
    display: flex;
    gap: 16px;
    justify-content: center;
  }
}
</style>
