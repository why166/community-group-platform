<template>
  <div class="product-detail">
    <div class="container">
      <!-- 面包屑 -->
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/category' }">产品分类</el-breadcrumb-item>
        <el-breadcrumb-item>{{ product.name }}</el-breadcrumb-item>
      </el-breadcrumb>
      
      <!-- 商品信息 -->
      <div class="product-main">
        <div class="product-gallery">
          <div class="main-image">
            <img :src="currentImage" :alt="product.name" />
          </div>
          <div class="thumb-list">
            <div 
              v-for="(img, index) in product.images" 
              :key="index"
              :class="['thumb-item', { active: currentImage === img }]"
              @click="currentImage = img"
            >
              <img :src="img" />
            </div>
          </div>
        </div>
        
        <div class="product-info">
          <h1 class="product-name">{{ product.name }}</h1>
          <p class="product-subtitle">{{ product.subtitle }}</p>
          
          <div class="price-box">
            <div class="price-row">
              <span class="label">团购价</span>
              <span class="price">¥{{ product.groupPrice }}</span>
              <span class="original-price">¥{{ product.originalPrice }}</span>
              <el-tag type="danger" size="small">省{{ (product.originalPrice - product.groupPrice).toFixed(2) }}元</el-tag>
            </div>
          </div>
          
          <div class="info-row">
            <span class="label">配送</span>
            <span class="value">社区自提点配送，预计1-2天送达</span>
          </div>
          
          <div class="info-row">
            <span class="label">销量</span>
            <span class="value">已售 {{ product.sales }} 件</span>
          </div>
          
          <div class="info-row">
            <span class="label">规格</span>
            <span class="value">{{ product.specification }}</span>
          </div>
          
          <div class="quantity-row">
            <span class="label">数量</span>
            <el-input-number v-model="quantity" :min="1" :max="99" />
            <span class="stock">库存 {{ product.stock }} 件</span>
          </div>
          
          <div class="action-row">
            <el-button type="primary" size="large" class="buy-btn" @click="handleBuy">
              立即购买
            </el-button>
            <el-button size="large" class="cart-btn" @click="handleAddCart">
              加入购物车
            </el-button>
            <el-button size="large" class="group-btn" @click="handleGroup">
              发起拼团
            </el-button>
          </div>
          
          <div class="service-row">
            <span class="service-item">✓ 正品保障</span>
            <span class="service-item">✓ 新鲜直达</span>
            <span class="service-item">✓ 售后无忧</span>
          </div>
        </div>
      </div>
      
      <!-- 可参与的拼团 -->
      <div class="group-section" v-if="availableGroups.length > 0">
        <h3>可参与的拼团</h3>
        <div class="group-list">
          <div v-for="group in availableGroups" :key="group.id" class="group-item">
            <div class="group-info">
              <el-avatar :size="40" :src="group.leaderAvatar">{{ group.leaderName?.charAt(0) }}</el-avatar>
              <div class="group-text">
                <span class="leader-name">{{ group.leaderName }}的团</span>
                <span class="remain">还差{{ group.remainCount }}人成团</span>
              </div>
            </div>
            <div class="group-time">
              剩余 {{ formatTime(group.remainSeconds) }}
            </div>
            <el-button type="primary" size="small" @click="joinGroup(group)">去参团</el-button>
          </div>
        </div>
      </div>
      
      <!-- 商品详情 -->
      <div class="detail-section">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="商品详情" name="detail">
            <div class="detail-content" v-html="product.detail"></div>
          </el-tab-pane>
          <el-tab-pane label="规格参数" name="spec">
            <div class="spec-table">
              <div class="spec-row" v-for="(spec, index) in product.specs" :key="index">
                <span class="spec-label">{{ spec.label }}</span>
                <span class="spec-value">{{ spec.value }}</span>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="用户评价" name="review">
            <div class="review-list">
              <div v-for="review in reviews" :key="review.id" class="review-item">
                <div class="review-header">
                  <el-avatar :size="36" :src="review.avatar">{{ review.nickname?.charAt(0) }}</el-avatar>
                  <div class="review-user">
                    <span class="nickname">{{ review.nickname }}</span>
                    <el-rate v-model="review.rating" disabled size="small" />
                  </div>
                  <span class="review-time">{{ review.time }}</span>
                </div>
                <div class="review-content">{{ review.content }}</div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProductDetail } from '@/api/product'
import { getAvailableGroups } from '@/api/group'

const route = useRoute()
const router = useRouter()

const quantity = ref(1)
const currentImage = ref('')
const activeTab = ref('detail')

const product = ref({
  id: null,
  name: '',
  subtitle: '',
  groupPrice: 0,
  originalPrice: 0,
  sales: 0,
  stock: 0,
  specification: '',
  images: [],
  detail: '',
  specs: []
})

const availableGroups = ref([])
const loading = ref(false)

const reviews = ref([
  { id: 1, nickname: '用户A', avatar: '', rating: 5, content: '非常好，颗粒饱满，煮出来很香！', time: '2024-01-10' },
  { id: 2, nickname: '用户B', avatar: '', rating: 4, content: '品质不错，物流也很快，下次还会购买。', time: '2024-01-08' }
])

const formatTime = (seconds) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  return `${hours}小时${minutes}分钟`
}

const handleBuy = () => {
  ElMessage.success('正在跳转到结算页面...')
}

const handleAddCart = () => {
  ElMessage.success(`已将 ${quantity.value} 件商品加入购物车`)
}

const handleGroup = () => {
  router.push(`/group?productId=${product.value.id}`)
}

const joinGroup = (group) => {
  router.push(`/group/${group.id}`)
}

// 加载商品详情
const loadProduct = async () => {
  const productId = route.params.id
  if (!productId) return
  
  loading.value = true
  try {
    const res = await getProductDetail(productId)
    const data = res.data || res
    if (data) {
      product.value = {
        id: data.id,
        name: data.name || '',
        subtitle: data.subtitle || data.description || '',
        groupPrice: data.groupPrice || 0,
        originalPrice: data.originalPrice || 0,
        sales: data.salesCount || 0,
        stock: data.totalStock || data.stock || 0,
        specification: data.specification || '',
        images: data.images || (data.mainImage ? [data.mainImage] : ['https://picsum.photos/600/600?random=1']),
        detail: data.detail || data.description || '',
        specs: data.specs || [
          { label: '规格', value: data.specification || '-' },
          { label: '单位', value: data.unit || '-' }
        ]
      }
      currentImage.value = product.value.images[0]
    }
  } catch (error) {
    console.error('加载商品详情失败:', error)
    ElMessage.error('加载商品详情失败')
  } finally {
    loading.value = false
  }
}

// 加载可参与的拼团
const loadAvailableGroups = async () => {
  const productId = route.params.id
  if (!productId) return
  
  try {
    const res = await getAvailableGroups(productId, null, 5)
    const data = res.data || res
    if (data && Array.isArray(data)) {
      availableGroups.value = data.map(group => ({
        id: group.id,
        leaderName: group.leaderNickname || '用户',
        leaderAvatar: group.leaderAvatar || '',
        remainCount: (group.requiredCount || 2) - (group.currentCount || 1),
        remainSeconds: group.remainSeconds || 0
      }))
    }
  } catch (error) {
    console.error('加载可参与拼团失败:', error)
  }
}

onMounted(() => {
  loadProduct()
  loadAvailableGroups()
})
</script>

<style lang="scss" scoped>
$primary-color: #52c41a;

.product-detail {
  background: #f5f5f5;
  padding: 20px 0 40px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.el-breadcrumb {
  margin-bottom: 20px;
}

.product-main {
  display: flex;
  gap: 40px;
  background: #fff;
  padding: 30px;
  border-radius: 12px;
  margin-bottom: 20px;
}

.product-gallery {
  width: 450px;
  flex-shrink: 0;
  
  .main-image {
    width: 100%;
    height: 450px;
    border-radius: 8px;
    overflow: hidden;
    margin-bottom: 16px;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }
  
  .thumb-list {
    display: flex;
    gap: 10px;
    
    .thumb-item {
      width: 80px;
      height: 80px;
      border-radius: 6px;
      overflow: hidden;
      cursor: pointer;
      border: 2px solid transparent;
      transition: all 0.3s;
      
      &:hover, &.active {
        border-color: $primary-color;
      }
      
      img {
        width: 100%;
        height: 100%;
        object-fit: cover;
      }
    }
  }
}

.product-info {
  flex: 1;
  
  .product-name {
    font-size: 24px;
    font-weight: 600;
    color: #333;
    margin-bottom: 10px;
  }
  
  .product-subtitle {
    font-size: 14px;
    color: #999;
    margin-bottom: 20px;
  }
  
  .price-box {
    background: #fff9f0;
    padding: 20px;
    border-radius: 8px;
    margin-bottom: 20px;
    
    .price-row {
      display: flex;
      align-items: baseline;
      gap: 12px;
      
      .label {
        color: #999;
        font-size: 14px;
      }
      
      .price {
        font-size: 32px;
        font-weight: 700;
        color: #ff4d4f;
      }
      
      .original-price {
        font-size: 16px;
        color: #999;
        text-decoration: line-through;
      }
    }
  }
  
  .info-row {
    display: flex;
    padding: 12px 0;
    border-bottom: 1px solid #f0f0f0;
    
    .label {
      width: 60px;
      color: #999;
      font-size: 14px;
    }
    
    .value {
      flex: 1;
      color: #333;
      font-size: 14px;
    }
  }
  
  .quantity-row {
    display: flex;
    align-items: center;
    padding: 20px 0;
    gap: 16px;
    
    .label {
      width: 60px;
      color: #999;
      font-size: 14px;
    }
    
    .stock {
      color: #999;
      font-size: 13px;
    }
  }
  
  .action-row {
    display: flex;
    gap: 16px;
    margin-bottom: 20px;
    
    .buy-btn {
      width: 160px;
      height: 48px;
      font-size: 16px;
    }
    
    .cart-btn, .group-btn {
      width: 140px;
      height: 48px;
    }
    
    .group-btn {
      color: $primary-color;
      border-color: $primary-color;
    }
  }
  
  .service-row {
    display: flex;
    gap: 24px;
    
    .service-item {
      font-size: 13px;
      color: #52c41a;
    }
  }
}

.group-section {
  background: #fff;
  padding: 24px;
  border-radius: 12px;
  margin-bottom: 20px;
  
  h3 {
    font-size: 18px;
    margin-bottom: 16px;
  }
  
  .group-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  
  .group-item {
    display: flex;
    align-items: center;
    padding: 16px;
    background: #f9f9f9;
    border-radius: 8px;
    
    .group-info {
      display: flex;
      align-items: center;
      gap: 12px;
      flex: 1;
      
      .group-text {
        display: flex;
        flex-direction: column;
        
        .leader-name {
          font-size: 14px;
          color: #333;
        }
        
        .remain {
          font-size: 12px;
          color: #ff4d4f;
        }
      }
    }
    
    .group-time {
      font-size: 13px;
      color: #999;
      margin-right: 20px;
    }
  }
}

.detail-section {
  background: #fff;
  padding: 24px;
  border-radius: 12px;
  
  .detail-content {
    padding: 20px 0;
    line-height: 1.8;
    color: #666;
  }
  
  .spec-table {
    .spec-row {
      display: flex;
      padding: 12px 0;
      border-bottom: 1px solid #f0f0f0;
      
      .spec-label {
        width: 120px;
        color: #999;
      }
      
      .spec-value {
        flex: 1;
        color: #333;
      }
    }
  }
  
  .review-list {
    .review-item {
      padding: 20px 0;
      border-bottom: 1px solid #f0f0f0;
      
      .review-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;
        
        .review-user {
          flex: 1;
          
          .nickname {
            display: block;
            font-size: 14px;
            color: #333;
            margin-bottom: 4px;
          }
        }
        
        .review-time {
          font-size: 12px;
          color: #999;
        }
      }
      
      .review-content {
        font-size: 14px;
        color: #666;
        line-height: 1.6;
      }
    }
  }
}
</style>
