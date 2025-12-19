<template>
  <div class="home-container">
    <!-- 顶部导航 -->
    <header class="home-header">
      <div class="header-content">
        <div class="logo">
          <span class="logo-icon">🛒</span>
          <span class="logo-text">社区团购</span>
        </div>
        <nav class="nav-menu">
          <a href="#" class="nav-item active">首页</a>
          <a href="#hot" class="nav-item">热门拼团</a>
          <a href="#seckill" class="nav-item">限时秒杀</a>
          <a href="#category" class="nav-item">商品分类</a>
        </nav>
        <div class="header-actions">
          <router-link to="/user-login" class="action-btn login-btn">登录</router-link>
          <router-link to="/user-login" class="action-btn register-btn">注册</router-link>
        </div>
      </div>
    </header>

    <!-- 轮播Banner -->
    <section class="banner-section">
      <el-carousel height="400px" :interval="5000">
        <el-carousel-item v-for="(banner, index) in banners" :key="index">
          <div class="banner-item" :style="{ background: banner.bg }">
            <div class="banner-content">
              <h2>{{ banner.title }}</h2>
              <p>{{ banner.desc }}</p>
              <el-button type="primary" size="large" round>{{ banner.btnText }}</el-button>
            </div>
            <div class="banner-image">
              <span class="banner-emoji">{{ banner.emoji }}</span>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>

    <!-- 功能入口 -->
    <section class="feature-section">
      <div class="feature-grid">
        <router-link to="/group/join" class="feature-card">
          <div class="feature-icon" style="background: linear-gradient(135deg, #ff6b6b, #ee5a5a);">
            <span>🔥</span>
          </div>
          <div class="feature-info">
            <h3>热门拼团</h3>
            <p>超值好物等你来拼</p>
          </div>
        </router-link>
        <router-link to="/leader-apply" class="feature-card">
          <div class="feature-icon" style="background: linear-gradient(135deg, #4ecdc4, #44a08d);">
            <span>👑</span>
          </div>
          <div class="feature-info">
            <h3>团长入驻</h3>
            <p>开启创业之旅</p>
          </div>
        </router-link>
        <div class="feature-card">
          <div class="feature-icon" style="background: linear-gradient(135deg, #667eea, #764ba2);">
            <span>⚡</span>
          </div>
          <div class="feature-info">
            <h3>限时秒杀</h3>
            <p>每日特惠抢购</p>
          </div>
        </div>
        <div class="feature-card">
          <div class="feature-icon" style="background: linear-gradient(135deg, #f093fb, #f5576c);">
            <span>🎁</span>
          </div>
          <div class="feature-info">
            <h3>新人专享</h3>
            <p>首单立减10元</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 热门拼团 -->
    <section id="hot" class="section hot-section">
      <div class="section-header">
        <h2 class="section-title">
          <span class="title-icon">🔥</span>
          热门拼团
        </h2>
        <router-link to="/group/join" class="view-more">查看更多 →</router-link>
      </div>
      <div class="product-grid">
        <div v-for="product in hotProducts" :key="product.id" class="product-card">
          <div class="product-image">
            <img :src="product.image" :alt="product.name" />
            <div class="product-tag">{{ product.tag }}</div>
          </div>
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-desc">{{ product.desc }}</p>
            <div class="product-price">
              <span class="current-price">¥{{ product.groupPrice }}</span>
              <span class="original-price">¥{{ product.originalPrice }}</span>
            </div>
            <div class="product-stats">
              <span class="group-count">{{ product.groupCount }}人已拼</span>
              <el-button type="primary" size="small" round @click="goToGroup(product.id)">
                去拼团
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 限时秒杀 -->
    <section id="seckill" class="section seckill-section">
      <div class="section-header">
        <h2 class="section-title">
          <span class="title-icon">⚡</span>
          限时秒杀
        </h2>
        <div class="countdown">
          <span class="countdown-label">距结束</span>
          <span class="countdown-time">{{ countdown.hours }}</span>
          <span class="countdown-sep">:</span>
          <span class="countdown-time">{{ countdown.minutes }}</span>
          <span class="countdown-sep">:</span>
          <span class="countdown-time">{{ countdown.seconds }}</span>
        </div>
      </div>
      <div class="seckill-grid">
        <div v-for="item in seckillProducts" :key="item.id" class="seckill-card">
          <div class="seckill-image">
            <img :src="item.image" :alt="item.name" />
          </div>
          <div class="seckill-info">
            <h4>{{ item.name }}</h4>
            <div class="seckill-price">
              <span class="seckill-current">¥{{ item.seckillPrice }}</span>
              <span class="seckill-original">¥{{ item.originalPrice }}</span>
            </div>
            <div class="seckill-progress">
              <el-progress :percentage="item.progress" :show-text="false" :stroke-width="8" color="#ff6b6b" />
              <span class="progress-text">已抢{{ item.progress }}%</span>
            </div>
            <el-button type="danger" size="small" round class="seckill-btn">
              立即抢购
            </el-button>
          </div>
        </div>
      </div>
    </section>

    <!-- 商品分类 -->
    <section id="category" class="section category-section">
      <div class="section-header">
        <h2 class="section-title">
          <span class="title-icon">📦</span>
          商品分类
        </h2>
      </div>
      <div class="category-grid">
        <div v-for="cat in categories" :key="cat.id" class="category-card">
          <div class="category-icon" :style="{ background: cat.color }">
            <span>{{ cat.icon }}</span>
          </div>
          <span class="category-name">{{ cat.name }}</span>
        </div>
      </div>
    </section>

    <!-- 底部 -->
    <footer class="home-footer">
      <div class="footer-content">
        <div class="footer-brand">
          <h3>🛒 社区团购平台</h3>
          <p>让生活更美好，让购物更实惠</p>
        </div>
        <div class="footer-links">
          <div class="link-group">
            <h4>关于我们</h4>
            <a href="#">平台介绍</a>
            <a href="#">联系我们</a>
            <a href="#">加入我们</a>
          </div>
          <div class="link-group">
            <h4>帮助中心</h4>
            <a href="#">常见问题</a>
            <a href="#">配送说明</a>
            <a href="#">售后服务</a>
          </div>
          <div class="link-group">
            <h4>团长服务</h4>
            <router-link to="/leader-apply">团长入驻</router-link>
            <a href="#">团长培训</a>
            <a href="#">佣金说明</a>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2025 社区团购平台 All Rights Reserved</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()

// 轮播数据
const banners = ref([
  {
    title: '新人专享福利',
    desc: '首单立减10元，更有超值好物等你来拼',
    btnText: '立即参与',
    bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    emoji: '🎉'
  },
  {
    title: '团长招募中',
    desc: '零门槛入驻，轻松赚取佣金收益',
    btnText: '立即入驻',
    bg: 'linear-gradient(135deg, #4ecdc4 0%, #44a08d 100%)',
    emoji: '👑'
  },
  {
    title: '限时秒杀',
    desc: '每日10点准时开抢，超低价格不容错过',
    btnText: '去抢购',
    bg: 'linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%)',
    emoji: '⚡'
  }
])

// 热门商品
const hotProducts = ref([
  {
    id: 1,
    name: '新鲜红富士苹果',
    desc: '山东烟台红富士，脆甜多汁',
    image: 'https://img.freepik.com/free-photo/red-apples_74190-2257.jpg?w=400',
    groupPrice: '12.90',
    originalPrice: '25.00',
    groupCount: 1234,
    tag: '爆款'
  },
  {
    id: 2,
    name: '有机蔬菜礼盒',
    desc: '精选8种时令蔬菜，新鲜直达',
    image: 'https://img.freepik.com/free-photo/vegetables-set-left-black-slate_1220-685.jpg?w=400',
    groupPrice: '29.90',
    originalPrice: '58.00',
    groupCount: 856,
    tag: '热卖'
  },
  {
    id: 3,
    name: '进口车厘子',
    desc: '智利进口，果大肉厚',
    image: 'https://img.freepik.com/free-photo/fresh-cherries-bowl_144627-30251.jpg?w=400',
    groupPrice: '59.90',
    originalPrice: '99.00',
    groupCount: 567,
    tag: '新品'
  },
  {
    id: 4,
    name: '农家土鸡蛋',
    desc: '散养土鸡蛋，营养更丰富',
    image: 'https://img.freepik.com/free-photo/eggs-basket_1203-7616.jpg?w=400',
    groupPrice: '19.90',
    originalPrice: '35.00',
    groupCount: 2341,
    tag: '必买'
  }
])

// 秒杀商品
const seckillProducts = ref([
  { id: 1, name: '精选牛排套餐', image: 'https://img.freepik.com/free-photo/grilled-beef-steak_1203-8293.jpg?w=300', seckillPrice: '99', originalPrice: '199', progress: 78 },
  { id: 2, name: '进口牛奶12盒', image: 'https://img.freepik.com/free-photo/milk-glass_144627-16254.jpg?w=300', seckillPrice: '49', originalPrice: '89', progress: 45 },
  { id: 3, name: '有机大米5kg', image: 'https://img.freepik.com/free-photo/rice-white-bowl_1203-2286.jpg?w=300', seckillPrice: '39', originalPrice: '69', progress: 92 },
  { id: 4, name: '坚果礼盒装', image: 'https://img.freepik.com/free-photo/mixed-nuts_1203-7934.jpg?w=300', seckillPrice: '79', originalPrice: '158', progress: 33 }
])

// 商品分类
const categories = ref([
  { id: 1, name: '新鲜水果', icon: '🍎', color: 'linear-gradient(135deg, #ff6b6b, #ee5a5a)' },
  { id: 2, name: '时令蔬菜', icon: '🥬', color: 'linear-gradient(135deg, #4ecdc4, #44a08d)' },
  { id: 3, name: '肉禽蛋品', icon: '🥩', color: 'linear-gradient(135deg, #f093fb, #f5576c)' },
  { id: 4, name: '海鲜水产', icon: '🦐', color: 'linear-gradient(135deg, #4facfe, #00f2fe)' },
  { id: 5, name: '乳品烘焙', icon: '🥛', color: 'linear-gradient(135deg, #43e97b, #38f9d7)' },
  { id: 6, name: '粮油调味', icon: '🍚', color: 'linear-gradient(135deg, #fa709a, #fee140)' },
  { id: 7, name: '休闲零食', icon: '🍪', color: 'linear-gradient(135deg, #a18cd1, #fbc2eb)' },
  { id: 8, name: '酒水饮料', icon: '🍺', color: 'linear-gradient(135deg, #667eea, #764ba2)' }
])

// 倒计时
const countdown = reactive({
  hours: '02',
  minutes: '30',
  seconds: '45'
})

let timer = null

const startCountdown = () => {
  let totalSeconds = 2 * 3600 + 30 * 60 + 45
  timer = setInterval(() => {
    if (totalSeconds <= 0) {
      clearInterval(timer)
      return
    }
    totalSeconds--
    const hours = Math.floor(totalSeconds / 3600)
    const minutes = Math.floor((totalSeconds % 3600) / 60)
    const seconds = totalSeconds % 60
    countdown.hours = String(hours).padStart(2, '0')
    countdown.minutes = String(minutes).padStart(2, '0')
    countdown.seconds = String(seconds).padStart(2, '0')
  }, 1000)
}

const goToGroup = (productId) => {
  router.push(`/group/join?productId=${productId}`)
}

onMounted(() => {
  startCountdown()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.home-container {
  min-height: 100vh;
  background: #f5f7fa;
}

// 顶部导航
.home-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 70px;
  background: #fff;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.08);
  z-index: 100;
  
  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 0 20px;
  }
  
  .logo {
    display: flex;
    align-items: center;
    gap: 10px;
    
    .logo-icon {
      font-size: 28px;
    }
    
    .logo-text {
      font-size: 22px;
      font-weight: 700;
      background: linear-gradient(135deg, #667eea, #764ba2);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }
  }
  
  .nav-menu {
    display: flex;
    gap: 40px;
    
    .nav-item {
      color: #606266;
      text-decoration: none;
      font-size: 15px;
      font-weight: 500;
      transition: color 0.3s;
      
      &:hover, &.active {
        color: #667eea;
      }
    }
  }
  
  .header-actions {
    display: flex;
    gap: 12px;
    
    .action-btn {
      padding: 8px 24px;
      border-radius: 20px;
      font-size: 14px;
      font-weight: 500;
      text-decoration: none;
      transition: all 0.3s;
    }
    
    .login-btn {
      color: #667eea;
      border: 2px solid #667eea;
      
      &:hover {
        background: rgba(102, 126, 234, 0.1);
      }
    }
    
    .register-btn {
      color: #fff;
      background: linear-gradient(135deg, #667eea, #764ba2);
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
      }
    }
  }
}

// 轮播Banner
.banner-section {
  padding-top: 70px;
  
  .banner-item {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 0 100px;
    
    .banner-content {
      flex: 1;
      color: #fff;
      
      h2 {
        font-size: 48px;
        font-weight: 700;
        margin-bottom: 16px;
      }
      
      p {
        font-size: 18px;
        opacity: 0.9;
        margin-bottom: 30px;
      }
    }
    
    .banner-image {
      .banner-emoji {
        font-size: 150px;
        animation: bounce 2s infinite;
      }
    }
  }
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-20px); }
}

// 功能入口
.feature-section {
  max-width: 1200px;
  margin: -50px auto 0;
  padding: 0 20px;
  position: relative;
  z-index: 10;
  
  .feature-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
  }
  
  .feature-card {
    background: #fff;
    border-radius: 16px;
    padding: 24px;
    display: flex;
    align-items: center;
    gap: 16px;
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
    cursor: pointer;
    transition: all 0.3s;
    text-decoration: none;
    
    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 20px 50px rgba(0, 0, 0, 0.12);
    }
    
    .feature-icon {
      width: 60px;
      height: 60px;
      border-radius: 16px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
    }
    
    .feature-info {
      h3 {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
        margin-bottom: 4px;
      }
      
      p {
        font-size: 13px;
        color: #909399;
      }
    }
  }
}

// 通用Section样式
.section {
  max-width: 1200px;
  margin: 0 auto;
  padding: 60px 20px;
  
  .section-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 30px;
  }
  
  .section-title {
    font-size: 24px;
    font-weight: 700;
    color: #303133;
    display: flex;
    align-items: center;
    gap: 10px;
    
    .title-icon {
      font-size: 28px;
    }
  }
  
  .view-more {
    color: #667eea;
    text-decoration: none;
    font-size: 14px;
    
    &:hover {
      text-decoration: underline;
    }
  }
}

// 热门商品
.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.product-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  }
  
  .product-image {
    position: relative;
    height: 180px;
    overflow: hidden;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .product-tag {
      position: absolute;
      top: 12px;
      left: 12px;
      background: linear-gradient(135deg, #ff6b6b, #ee5a5a);
      color: #fff;
      padding: 4px 12px;
      border-radius: 12px;
      font-size: 12px;
      font-weight: 500;
    }
  }
  
  .product-info {
    padding: 16px;
    
    .product-name {
      font-size: 15px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 6px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .product-desc {
      font-size: 12px;
      color: #909399;
      margin-bottom: 12px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .product-price {
      margin-bottom: 12px;
      
      .current-price {
        font-size: 20px;
        font-weight: 700;
        color: #ff6b6b;
      }
      
      .original-price {
        font-size: 13px;
        color: #c0c4cc;
        text-decoration: line-through;
        margin-left: 8px;
      }
    }
    
    .product-stats {
      display: flex;
      align-items: center;
      justify-content: space-between;
      
      .group-count {
        font-size: 12px;
        color: #909399;
      }
    }
  }
}

// 秒杀区域
.seckill-section {
  .countdown {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .countdown-label {
      font-size: 14px;
      color: #909399;
    }
    
    .countdown-time {
      background: #ff6b6b;
      color: #fff;
      padding: 4px 8px;
      border-radius: 6px;
      font-size: 16px;
      font-weight: 600;
      min-width: 32px;
      text-align: center;
    }
    
    .countdown-sep {
      color: #ff6b6b;
      font-weight: 600;
    }
  }
}

.seckill-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.seckill-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  }
  
  .seckill-image {
    width: 120px;
    height: 120px;
    margin: 0 auto 16px;
    border-radius: 12px;
    overflow: hidden;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }
  
  .seckill-info {
    h4 {
      font-size: 14px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 10px;
    }
    
    .seckill-price {
      margin-bottom: 12px;
      
      .seckill-current {
        font-size: 22px;
        font-weight: 700;
        color: #ff6b6b;
      }
      
      .seckill-original {
        font-size: 12px;
        color: #c0c4cc;
        text-decoration: line-through;
        margin-left: 6px;
      }
    }
    
    .seckill-progress {
      margin-bottom: 12px;
      
      .progress-text {
        font-size: 11px;
        color: #909399;
        display: block;
        margin-top: 4px;
      }
    }
    
    .seckill-btn {
      width: 100%;
    }
  }
}

// 商品分类
.category-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 20px;
}

.category-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  }
  
  .category-icon {
    width: 60px;
    height: 60px;
    border-radius: 16px;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 12px;
    font-size: 28px;
  }
  
  .category-name {
    font-size: 13px;
    font-weight: 500;
    color: #303133;
  }
}

// 底部
.home-footer {
  background: #1a1a2e;
  color: #fff;
  padding: 60px 0 0;
  
  .footer-content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 20px;
    display: flex;
    justify-content: space-between;
    padding-bottom: 40px;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  }
  
  .footer-brand {
    h3 {
      font-size: 24px;
      margin-bottom: 12px;
    }
    
    p {
      color: rgba(255, 255, 255, 0.6);
      font-size: 14px;
    }
  }
  
  .footer-links {
    display: flex;
    gap: 80px;
    
    .link-group {
      h4 {
        font-size: 16px;
        margin-bottom: 20px;
      }
      
      a {
        display: block;
        color: rgba(255, 255, 255, 0.6);
        text-decoration: none;
        font-size: 14px;
        margin-bottom: 12px;
        transition: color 0.3s;
        
        &:hover {
          color: #fff;
        }
      }
    }
  }
  
  .footer-bottom {
    text-align: center;
    padding: 20px;
    
    p {
      color: rgba(255, 255, 255, 0.4);
      font-size: 13px;
    }
  }
}

// 响应式
@media (max-width: 1024px) {
  .feature-grid {
    grid-template-columns: repeat(2, 1fr) !important;
  }
  
  .product-grid, .seckill-grid {
    grid-template-columns: repeat(2, 1fr) !important;
  }
  
  .category-grid {
    grid-template-columns: repeat(4, 1fr) !important;
  }
}

@media (max-width: 768px) {
  .nav-menu {
    display: none !important;
  }
  
  .banner-item {
    flex-direction: column;
    text-align: center;
    padding: 40px 20px !important;
    
    .banner-content h2 {
      font-size: 28px !important;
    }
    
    .banner-image .banner-emoji {
      font-size: 80px !important;
    }
  }
  
  .feature-grid, .product-grid, .seckill-grid {
    grid-template-columns: 1fr !important;
  }
  
  .category-grid {
    grid-template-columns: repeat(4, 1fr) !important;
  }
}
</style>
