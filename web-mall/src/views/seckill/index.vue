<template>
  <div class="seckill-page">
    <div class="page-header">
      <div class="container">
        <div class="header-content">
          <div class="header-left">
            <h2><span class="icon">⚡</span> 限时秒杀</h2>
            <p>每日精选好物，限时抢购，手慢无</p>
          </div>
          <div class="header-countdown">
            <span class="label">距本场结束</span>
            <div class="countdown">
              <span class="num">{{ countdown.hours }}</span>
              <span class="sep">:</span>
              <span class="num">{{ countdown.minutes }}</span>
              <span class="sep">:</span>
              <span class="num">{{ countdown.seconds }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="container">
      <!-- 时间段选择 -->
      <div class="time-tabs">
        <div 
          v-for="time in timeTabs" 
          :key="time.id"
          :class="['time-tab', { active: activeTime === time.id, disabled: time.status === 'upcoming' }]"
          @click="selectTime(time)"
        >
          <span class="time-label">{{ time.label }}</span>
          <span class="time-status">{{ time.statusText }}</span>
        </div>
      </div>
      
      <!-- 秒杀商品列表 -->
      <div class="seckill-list" v-loading="loading">
        <div v-for="item in seckillProducts" :key="item.id" class="seckill-card">
          <div class="card-image">
            <img :src="item.image" :alt="item.name" />
            <div class="discount-tag">{{ item.discount }}折</div>
          </div>
          <div class="card-content">
            <h4 class="product-name">{{ item.name }}</h4>
            <div class="price-row">
              <span class="seckill-price">¥{{ item.seckillPrice }}</span>
              <span class="original-price">¥{{ item.originalPrice }}</span>
            </div>
            <div class="progress-row">
              <el-progress 
                :percentage="item.progress" 
                :show-text="false" 
                :stroke-width="8"
                color="#ff4d4f"
              />
              <span class="progress-text">已抢{{ item.progress }}%</span>
            </div>
            <el-button 
              type="danger" 
              size="large" 
              class="seckill-btn"
              :disabled="item.progress >= 100"
              @click="handleSeckill(item)"
            >
              {{ item.progress >= 100 ? '已抢光' : '立即抢购' }}
            </el-button>
          </div>
        </div>
      </div>
      
      <el-empty v-if="!loading && seckillProducts.length === 0" description="暂无秒杀活动" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRouter } from 'vue-router'
import { getOngoingSeckill, doSeckill } from '@/api/product'

const router = useRouter()
const loading = ref(false)
const activeTime = ref(1)

const countdown = reactive({
  hours: '01',
  minutes: '30',
  seconds: '00'
})

const timeTabs = ref([
  { id: 1, label: '10:00', status: 'ongoing', statusText: '抢购中' },
  { id: 2, label: '14:00', status: 'upcoming', statusText: '即将开始' },
  { id: 3, label: '18:00', status: 'upcoming', statusText: '即将开始' },
  { id: 4, label: '22:00', status: 'upcoming', statusText: '即将开始' }
])

const seckillProducts = ref([])

let timer = null

const updateCountdown = () => {
  let totalSeconds = parseInt(countdown.hours) * 3600 + parseInt(countdown.minutes) * 60 + parseInt(countdown.seconds)
  if (totalSeconds > 0) {
    totalSeconds--
    countdown.hours = String(Math.floor(totalSeconds / 3600)).padStart(2, '0')
    countdown.minutes = String(Math.floor((totalSeconds % 3600) / 60)).padStart(2, '0')
    countdown.seconds = String(totalSeconds % 60).padStart(2, '0')
  }
}

const selectTime = (time) => {
  if (time.status === 'upcoming') return
  activeTime.value = time.id
  loadData()
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getOngoingSeckill()
    console.log('秒杀页面API返回:', res)
    const data = res.data || res
    if (data && Array.isArray(data) && data.length > 0) {
      seckillProducts.value = data.map(item => ({
        id: item.id,
        name: item.productName || item.title,
        image: item.productImage || 'https://picsum.photos/300/300?random=' + item.id,
        seckillPrice: item.seckillPrice,
        originalPrice: item.originalPrice,
        discount: item.discountRate || Math.round((item.seckillPrice / item.originalPrice) * 10),
        progress: item.seckillStock > 0 ? Math.round((item.soldCount || 0) / ((item.soldCount || 0) + (item.remainStock || item.seckillStock)) * 100) : 100,
        remainStock: item.remainStock,
        soldCount: item.soldCount
      }))
      
      // 计算倒计时（基于第一个商品的结束时间）
      if (data[0].endTime) {
        const endTime = new Date(data[0].endTime).getTime()
        const now = Date.now()
        const diff = Math.max(0, Math.floor((endTime - now) / 1000))
        countdown.hours = String(Math.floor(diff / 3600)).padStart(2, '0')
        countdown.minutes = String(Math.floor((diff % 3600) / 60)).padStart(2, '0')
        countdown.seconds = String(diff % 60).padStart(2, '0')
      }
    } else {
      // 没有数据时显示默认数据
      seckillProducts.value = [
        { id: 1, name: '有机红富士苹果5斤装', image: 'https://picsum.photos/300/300?random=61', seckillPrice: 19.9, originalPrice: 49.9, discount: 4, progress: 75 },
        { id: 2, name: '新鲜草莓1盒300g', image: 'https://picsum.photos/300/300?random=62', seckillPrice: 29.9, originalPrice: 59.9, discount: 5, progress: 60 },
        { id: 3, name: '农家土鸡蛋30枚', image: 'https://picsum.photos/300/300?random=63', seckillPrice: 25.0, originalPrice: 55.0, discount: 4.5, progress: 88 }
      ]
    }
  } catch (error) {
    console.error('加载秒杀商品失败:', error)
    // 使用默认数据
    seckillProducts.value = [
      { id: 1, name: '有机红富士苹果5斤装', image: 'https://picsum.photos/300/300?random=61', seckillPrice: 19.9, originalPrice: 49.9, discount: 4, progress: 75 },
      { id: 2, name: '新鲜草莓1盒300g', image: 'https://picsum.photos/300/300?random=62', seckillPrice: 29.9, originalPrice: 59.9, discount: 5, progress: 60 },
      { id: 3, name: '农家土鸡蛋30枚', image: 'https://picsum.photos/300/300?random=63', seckillPrice: 25.0, originalPrice: 55.0, discount: 4.5, progress: 88 }
    ]
  } finally {
    loading.value = false
  }
}

const handleSeckill = async (item) => {
  // 检查是否登录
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
    loading.value = true
    const res = await doSeckill(item.id, userId, 1)
    if (res.code === 200 && res.data) {
      ElMessage.success('秒杀成功！')
      loadData() // 刷新数据
    } else {
      ElMessage.error(res.message || '秒杀失败，请稍后重试')
    }
  } catch (error) {
    console.error('秒杀失败:', error)
    ElMessage.error('秒杀失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
  timer = setInterval(updateCountdown, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
$primary-color: #52c41a;
$danger-color: #ff4d4f;

.seckill-page {
  background: #f5f5f5;
  min-height: calc(100vh - 64px);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-header {
  background: linear-gradient(135deg, $danger-color, #ff7875);
  padding: 30px 0;
  
  .header-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  
  .header-left {
    h2 {
      color: #fff;
      font-size: 28px;
      margin-bottom: 8px;
      display: flex;
      align-items: center;
      gap: 10px;
    }
    
    p {
      color: rgba(255, 255, 255, 0.9);
      font-size: 15px;
    }
  }
  
  .header-countdown {
    text-align: center;
    
    .label {
      color: rgba(255, 255, 255, 0.9);
      font-size: 14px;
      display: block;
      margin-bottom: 10px;
    }
    
    .countdown {
      display: flex;
      align-items: center;
      gap: 4px;
      
      .num {
        background: #fff;
        color: $danger-color;
        padding: 8px 12px;
        border-radius: 6px;
        font-size: 24px;
        font-weight: 700;
      }
      
      .sep {
        color: #fff;
        font-size: 24px;
        font-weight: 700;
      }
    }
  }
}

.time-tabs {
  display: flex;
  background: #fff;
  border-radius: 12px;
  padding: 8px;
  margin: 20px 0;
  gap: 8px;
  
  .time-tab {
    flex: 1;
    padding: 16px;
    text-align: center;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.3s;
    
    .time-label {
      display: block;
      font-size: 18px;
      font-weight: 600;
      color: #333;
      margin-bottom: 4px;
    }
    
    .time-status {
      font-size: 13px;
      color: #999;
    }
    
    &:hover:not(.disabled) {
      background: #fff5f5;
    }
    
    &.active {
      background: $danger-color;
      
      .time-label, .time-status {
        color: #fff;
      }
    }
    
    &.disabled {
      cursor: not-allowed;
      opacity: 0.6;
    }
  }
}

.seckill-list {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
  padding-bottom: 40px;
  min-height: 300px;
}

.seckill-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  }
  
  .card-image {
    position: relative;
    height: 200px;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .discount-tag {
      position: absolute;
      top: 0;
      right: 0;
      background: $danger-color;
      color: #fff;
      padding: 6px 12px;
      font-size: 14px;
      font-weight: 600;
      border-radius: 0 0 0 12px;
    }
  }
  
  .card-content {
    padding: 16px;
    
    .product-name {
      font-size: 16px;
      font-weight: 600;
      color: #333;
      margin-bottom: 12px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
    
    .price-row {
      margin-bottom: 12px;
      
      .seckill-price {
        font-size: 24px;
        font-weight: 700;
        color: $danger-color;
      }
      
      .original-price {
        font-size: 14px;
        color: #999;
        text-decoration: line-through;
        margin-left: 8px;
      }
    }
    
    .progress-row {
      margin-bottom: 16px;
      
      .progress-text {
        font-size: 12px;
        color: #999;
        display: block;
        margin-top: 6px;
      }
    }
    
    .seckill-btn {
      width: 100%;
      height: 44px;
      font-size: 15px;
      font-weight: 600;
    }
  }
}
</style>
