<template>
  <div class="home-page">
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
          </div>
        </el-carousel-item>
      </el-carousel>
    </section>
    
    <!-- 功能入口 -->
    <section class="entry-section">
      <div class="container">
        <div class="entry-grid">
          <router-link to="/group" class="entry-item">
            <div class="entry-icon" style="background: linear-gradient(135deg, #52c41a, #73d13d);">🔥</div>
            <span>热门拼团</span>
          </router-link>
          <router-link to="/seckill" class="entry-item">
            <div class="entry-icon" style="background: linear-gradient(135deg, #ff4d4f, #ff7875);">⚡</div>
            <span>限时秒杀</span>
          </router-link>
          <router-link to="/category" class="entry-item">
            <div class="entry-icon" style="background: linear-gradient(135deg, #1890ff, #40a9ff);">📦</div>
            <span>全部商品</span>
          </router-link>
          <router-link to="/leader-apply" class="entry-item">
            <div class="entry-icon" style="background: linear-gradient(135deg, #faad14, #ffc53d);">👑</div>
            <span>团长入驻</span>
          </router-link>
        </div>
      </div>
    </section>
    
    <!-- 热门拼团 -->
    <section class="hot-group-section">
      <div class="container">
        <div class="section-header">
          <h3><span class="icon">🔥</span> 热门拼团</h3>
          <router-link to="/group" class="more-link">查看更多 →</router-link>
        </div>
        <div class="product-grid">
          <div v-for="product in hotProducts" :key="product.id" class="product-card">
            <div class="product-image">
              <img :src="product.image" :alt="product.name" />
              <div class="product-tag">{{ product.groupCount }}人团</div>
            </div>
            <div class="product-info">
              <h4 class="product-name">{{ product.name }}</h4>
              <p class="product-desc">{{ product.desc }}</p>
              <div class="product-price">
                <span class="current-price">¥{{ product.groupPrice }}</span>
                <span class="original-price">¥{{ product.originalPrice }}</span>
              </div>
              <div class="product-action">
                <span class="sales">已售{{ product.sales }}件</span>
                <el-button type="primary" size="small" round @click="goGroup(product)">去拼团</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 限时秒杀 -->
    <section class="seckill-section">
      <div class="container">
        <div class="section-header">
          <h3><span class="icon">⚡</span> 限时秒杀</h3>
          <div class="countdown">
            <span class="countdown-label">距结束</span>
            <span class="countdown-time">{{ countdown.hours }}</span>:
            <span class="countdown-time">{{ countdown.minutes }}</span>:
            <span class="countdown-time">{{ countdown.seconds }}</span>
          </div>
          <router-link to="/seckill" class="more-link">查看更多 →</router-link>
        </div>
        <div class="seckill-grid">
          <div v-for="item in seckillProducts" :key="item.id" class="seckill-card">
            <img :src="item.image" :alt="item.name" class="seckill-image" />
            <div class="seckill-info">
              <h4>{{ item.name }}</h4>
              <div class="seckill-price">
                <span class="price">¥{{ item.seckillPrice }}</span>
                <span class="original">¥{{ item.originalPrice }}</span>
              </div>
              <div class="seckill-progress">
                <el-progress :percentage="item.progress" :show-text="false" color="#ff4d4f" />
                <span class="progress-text">已抢{{ item.progress }}%</span>
              </div>
              <el-button type="danger" size="small" round class="seckill-btn" @click="handleSeckill(item)">立即抢购</el-button>
            </div>
          </div>
        </div>
      </div>
    </section>
    
    <!-- 商品分类 -->
    <section class="category-section">
      <div class="container">
        <div class="section-header">
          <h3><span class="icon">📦</span> 商品分类</h3>
        </div>
        <div class="category-grid">
          <router-link 
            v-for="cat in categories" 
            :key="cat.id" 
            :to="`/category?id=${cat.id}`" 
            class="category-item"
          >
            <div class="category-icon">{{ cat.icon }}</div>
            <span>{{ cat.name }}</span>
            <span class="count">{{ cat.count }}件</span>
          </router-link>
        </div>
      </div>
    </section>
    
    <!-- 推荐商品 -->
    <section class="recommend-section">
      <div class="container">
        <div class="section-header">
          <h3><span class="icon">💎</span> 为你推荐</h3>
        </div>
        <div class="product-grid four-cols">
          <div v-for="product in recommendProducts" :key="product.id" class="product-card">
            <div class="product-image">
              <img :src="product.image" :alt="product.name" />
            </div>
            <div class="product-info">
              <h4 class="product-name">{{ product.name }}</h4>
              <p class="product-desc">{{ product.desc }}</p>
              <div class="product-price">
                <span class="current-price">¥{{ product.price }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getHotProducts, getOngoingSeckill, doSeckill } from '@/api/product'
import { getAvailableGroups, autoMatchGroup } from '@/api/group'

const router = useRouter()

// 轮播数据
const banners = ref([
  {
    title: '新鲜水果 产地直供',
    desc: '精选优质水果，从田间到餐桌，新鲜看得见',
    btnText: '立即选购',
    bg: 'linear-gradient(135deg, #52c41a 0%, #73d13d 100%)'
  },
  {
    title: '限时秒杀 超值特惠',
    desc: '每日精选好物，限时抢购，手慢无',
    btnText: '马上抢购',
    bg: 'linear-gradient(135deg, #ff4d4f 0%, #ff7875 100%)'
  },
  {
    title: '拼团更优惠',
    desc: '邀请好友一起拼，价格更实惠',
    btnText: '发起拼团',
    bg: 'linear-gradient(135deg, #1890ff 0%, #40a9ff 100%)'
  }
])

// 热门商品
const hotProducts = ref([])

// 秒杀商品
const seckillProducts = ref([])

// 分类
const categories = ref([
  { id: 1, name: '新鲜蔬菜', icon: '🥬', count: 120 },
  { id: 2, name: '时令水果', icon: '🍎', count: 85 },
  { id: 3, name: '五谷杂粮', icon: '🌾', count: 56 },
  { id: 4, name: '禽蛋肉类', icon: '🥚', count: 43 },
  { id: 5, name: '干货特产', icon: '🥜', count: 67 },
  { id: 6, name: '茶叶饮品', icon: '🍵', count: 38 },
  { id: 7, name: '粮油调味', icon: '🍶', count: 52 },
  { id: 8, name: '休闲零食', icon: '🍪', count: 94 }
])

// 推荐商品
const recommendProducts = ref([])

// 倒计时
const countdown = reactive({
  hours: '00',
  minutes: '00',
  seconds: '00'
})

let timer = null
let remainSeconds = 0

// 加载热门拼团商品
const loadHotProducts = async () => {
  try {
    const res = await getHotProducts(4)
    console.log('热门商品API返回:', res)
    // 响应拦截器返回 { code: 200, data: [...], message: '' }
    // 所以 res.data 是实际数据数组
    let data = res.data
    // 如果 res 本身就是数组（兼容不同情况）
    if (Array.isArray(res)) {
      data = res
    }
    console.log('热门商品数据:', data)
    if (data && Array.isArray(data) && data.length > 0) {
      hotProducts.value = data.map(item => ({
        id: item.id,
        name: item.name,
        desc: item.description || item.name,
        image: item.mainImage || 'https://picsum.photos/300/300?random=' + item.id,
        groupPrice: item.groupPrice || item.price,
        originalPrice: item.originalPrice || item.price,
        groupCount: 2,
        sales: item.salesCount || 0
      }))
      console.log('热门商品渲染数据:', hotProducts.value)
      return
    }
    // 如果没有数据，使用默认数据
    console.log('热门商品无数据，使用默认数据')
    setDefaultHotProducts()
  } catch (error) {
    console.error('加载热门商品失败:', error)
    setDefaultHotProducts()
  }
}

const setDefaultHotProducts = () => {
  hotProducts.value = [
    { id: 1, name: '红豆薏米', desc: '云南红豆薏米组合，祛湿养颜', image: 'https://picsum.photos/300/300?random=1', groupPrice: 29.9, originalPrice: 49.9, groupCount: 3, sales: 1234 },
    { id: 2, name: '蜂蜜', desc: '四川农家土蜂蜜，纯天然无添加', image: 'https://picsum.photos/300/300?random=2', groupPrice: 39.9, originalPrice: 68.0, groupCount: 2, sales: 856 },
    { id: 3, name: '龙井茶', desc: '杭州龙井茶，色绿香郁，味甘形美', image: 'https://picsum.photos/300/300?random=3', groupPrice: 88.0, originalPrice: 128.0, groupCount: 5, sales: 567 },
    { id: 4, name: '普洱茶', desc: '云南普洱茶，陈香浓郁，口感醇厚', image: 'https://picsum.photos/300/300?random=4', groupPrice: 68.0, originalPrice: 98.0, groupCount: 3, sales: 432 }
  ]
}

// 加载秒杀商品
const loadSeckillProducts = async () => {
  try {
    const res = await getOngoingSeckill()
    console.log('秒杀商品API返回:', res)
    let data = res.data
    if (Array.isArray(res)) {
      data = res
    }
    console.log('秒杀商品数据:', data)
    if (data && Array.isArray(data) && data.length > 0) {
      seckillProducts.value = data.slice(0, 3).map(item => ({
        id: item.id,
        name: item.productName || item.title,
        image: item.productImage || 'https://picsum.photos/200/200?random=' + item.id,
        seckillPrice: item.seckillPrice,
        originalPrice: item.originalPrice,
        progress: item.seckillStock > 0 ? Math.round((item.soldCount || 0) / ((item.soldCount || 0) + (item.remainStock || item.seckillStock)) * 100) : 100
      }))
      console.log('秒杀商品渲染数据:', seckillProducts.value)
      
      // 设置倒计时
      if (data[0].endTime) {
        const endTime = new Date(data[0].endTime).getTime()
        const now = Date.now()
        remainSeconds = Math.max(0, Math.floor((endTime - now) / 1000))
        updateCountdown()
      }
      return
    }
    console.log('秒杀商品无数据，使用默认数据')
    setDefaultSeckillProducts()
  } catch (error) {
    console.error('加载秒杀商品失败:', error)
    setDefaultSeckillProducts()
  }
}

const setDefaultSeckillProducts = () => {
  seckillProducts.value = [
    { id: 1, name: '有机苹果5斤装', image: 'https://picsum.photos/200/200?random=5', seckillPrice: 19.9, originalPrice: 39.9, progress: 75 },
    { id: 2, name: '新鲜草莓1盒', image: 'https://picsum.photos/200/200?random=6', seckillPrice: 29.9, originalPrice: 49.9, progress: 60 },
    { id: 3, name: '土鸡蛋30枚', image: 'https://picsum.photos/200/200?random=7', seckillPrice: 25.0, originalPrice: 45.0, progress: 88 }
  ]
  remainSeconds = 9000
  updateCountdown()
}

// 加载推荐商品
const loadRecommendProducts = async () => {
  try {
    const res = await getHotProducts(4)
    const data = res.data || res
    if (data && Array.isArray(data) && data.length > 0) {
      recommendProducts.value = data.map(item => ({
        id: item.id,
        name: item.name,
        desc: item.description || item.name,
        image: item.mainImage || 'https://picsum.photos/300/300?random=' + (item.id + 10),
        price: item.groupPrice || item.price || 0
      }))
      return
    }
    setDefaultRecommendProducts()
  } catch (error) {
    console.error('加载推荐商品失败:', error)
    setDefaultRecommendProducts()
  }
}

const setDefaultRecommendProducts = () => {
  recommendProducts.value = [
    { id: 1, name: '云南红心火龙果', desc: '甜度高，果肉细腻', image: 'https://picsum.photos/300/300?random=10', price: 35.9 },
    { id: 2, name: '东北五常大米', desc: '颗粒饱满，香糯可口', image: 'https://picsum.photos/300/300?random=11', price: 59.9 },
    { id: 3, name: '新疆若羌红枣', desc: '皮薄肉厚，甘甜如蜜', image: 'https://picsum.photos/300/300?random=12', price: 28.8 },
    { id: 4, name: '福建安溪铁观音', desc: '兰花香，观音韵', image: 'https://picsum.photos/300/300?random=13', price: 78.0 }
  ]
}

const updateCountdown = () => {
  if (remainSeconds > 0) {
    remainSeconds--
    countdown.hours = String(Math.floor(remainSeconds / 3600)).padStart(2, '0')
    countdown.minutes = String(Math.floor((remainSeconds % 3600) / 60)).padStart(2, '0')
    countdown.seconds = String(remainSeconds % 60).padStart(2, '0')
  }
}

// 去拼团
const goGroup = (product) => {
  router.push(`/product/${product.id}`)
}

// 立即抢购
const handleSeckill = async (item) => {
  const userId = localStorage.getItem('userId')
  if (!userId) {
    ElMessageBox.confirm('请先登录后再参与秒杀', '提示', {
      confirmButtonText: '去登录',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      router.push('/login')
    }).catch(() => {})
    return
  }
  
  if (item.progress >= 100) {
    ElMessage.warning('商品已抢光')
    return
  }
  
  try {
    const res = await doSeckill(item.id, userId, 1)
    if (res.code === 200 && res.data) {
      ElMessage.success('秒杀成功！')
      loadSeckillProducts()
    } else {
      ElMessage.error(res.message || '秒杀失败，请稍后重试')
    }
  } catch (error) {
    console.error('秒杀失败:', error)
    ElMessage.error('秒杀失败，请稍后重试')
  }
}

onMounted(() => {
  loadHotProducts()
  loadSeckillProducts()
  loadRecommendProducts()
  timer = setInterval(updateCountdown, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
$primary-color: #52c41a;
$primary-light: #73d13d;
$danger-color: #ff4d4f;

.home-page {
  background: #f5f5f5;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

// Banner
.banner-section {
  .banner-item {
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    
    .banner-content {
      text-align: center;
      color: #fff;
      
      h2 {
        font-size: 42px;
        font-weight: 700;
        margin-bottom: 16px;
        text-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
      }
      
      p {
        font-size: 18px;
        margin-bottom: 30px;
        opacity: 0.9;
      }
      
      .el-button {
        padding: 12px 40px;
        font-size: 16px;
      }
    }
  }
}

// 入口
.entry-section {
  padding: 30px 0;
  background: #fff;
  
  .entry-grid {
    display: flex;
    justify-content: center;
    gap: 60px;
    
    .entry-item {
      display: flex;
      flex-direction: column;
      align-items: center;
      gap: 12px;
      text-decoration: none;
      color: #333;
      transition: transform 0.3s;
      
      &:hover {
        transform: translateY(-5px);
      }
      
      .entry-icon {
        width: 64px;
        height: 64px;
        border-radius: 16px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 28px;
      }
      
      span {
        font-size: 14px;
        font-weight: 500;
      }
    }
  }
}

// 通用section header
.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
  
  h3 {
    font-size: 22px;
    font-weight: 600;
    color: #333;
    display: flex;
    align-items: center;
    gap: 8px;
    
    .icon {
      font-size: 24px;
    }
  }
  
  .more-link {
    margin-left: auto;
    color: #999;
    text-decoration: none;
    font-size: 14px;
    
    &:hover {
      color: $primary-color;
    }
  }
  
  .countdown {
    margin-left: 20px;
    display: flex;
    align-items: center;
    gap: 4px;
    
    .countdown-label {
      color: #666;
      font-size: 14px;
      margin-right: 8px;
    }
    
    .countdown-time {
      background: #333;
      color: #fff;
      padding: 4px 8px;
      border-radius: 4px;
      font-size: 14px;
      font-weight: 600;
    }
  }
}

// 热门拼团
.hot-group-section {
  padding: 40px 0;
  background: #fff;
  margin-top: 20px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  
  &.four-cols {
    grid-template-columns: repeat(4, 1fr);
  }
}

.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }
  
  .product-image {
    position: relative;
    height: 200px;
    overflow: hidden;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .product-tag {
      position: absolute;
      top: 10px;
      left: 10px;
      background: $primary-color;
      color: #fff;
      padding: 4px 10px;
      border-radius: 12px;
      font-size: 12px;
    }
  }
  
  .product-info {
    padding: 16px;
    
    .product-name {
      font-size: 16px;
      font-weight: 600;
      color: #333;
      margin-bottom: 8px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .product-desc {
      font-size: 13px;
      color: #999;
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
        color: $danger-color;
      }
      
      .original-price {
        font-size: 13px;
        color: #999;
        text-decoration: line-through;
        margin-left: 8px;
      }
    }
    
    .product-action {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .sales {
        font-size: 12px;
        color: #999;
      }
    }
  }
}

// 秒杀
.seckill-section {
  padding: 40px 0;
  background: linear-gradient(135deg, #fff5f5, #fff);
  margin-top: 20px;
}

.seckill-grid {
  display: flex;
  gap: 20px;
  
  .seckill-card {
    flex: 1;
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    display: flex;
    gap: 16px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
    
    .seckill-image {
      width: 100px;
      height: 100px;
      border-radius: 8px;
      object-fit: cover;
    }
    
    .seckill-info {
      flex: 1;
      
      h4 {
        font-size: 15px;
        color: #333;
        margin-bottom: 8px;
      }
      
      .seckill-price {
        margin-bottom: 10px;
        
        .price {
          font-size: 20px;
          font-weight: 700;
          color: $danger-color;
        }
        
        .original {
          font-size: 12px;
          color: #999;
          text-decoration: line-through;
          margin-left: 8px;
        }
      }
      
      .seckill-progress {
        margin-bottom: 12px;
        
        .progress-text {
          font-size: 12px;
          color: #999;
          margin-top: 4px;
          display: block;
        }
      }
      
      .seckill-btn {
        width: 100%;
      }
    }
  }
}

// 分类
.category-section {
  padding: 40px 0;
  background: #fff;
  margin-top: 20px;
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 16px;
  
  .category-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    padding: 20px 10px;
    background: #f9f9f9;
    border-radius: 12px;
    text-decoration: none;
    transition: all 0.3s;
    
    &:hover {
      background: #f0fff0;
      transform: translateY(-3px);
    }
    
    .category-icon {
      font-size: 32px;
    }
    
    span {
      font-size: 14px;
      color: #333;
      
      &.count {
        font-size: 12px;
        color: #999;
      }
    }
  }
}

// 推荐
.recommend-section {
  padding: 40px 0;
  background: #fff;
  margin-top: 20px;
}
</style>
