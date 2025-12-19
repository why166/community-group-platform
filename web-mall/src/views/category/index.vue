<template>
  <div class="category-page">
    <!-- 分类头部 -->
    <div class="category-header">
      <div class="container">
        <h2><span class="icon">📦</span> 产品分类</h2>
      </div>
    </div>
    
    <!-- 分类标签 -->
    <div class="category-tabs">
      <div class="container">
        <div class="tabs-wrapper">
          <button 
            :class="['tab-btn', { active: activeCategory === null }]"
            @click="selectCategory(null)"
          >全部商品</button>
          <button 
            v-for="cat in categories" 
            :key="cat.id"
            :class="['tab-btn', { active: activeCategory === cat.id }]"
            @click="selectCategory(cat.id)"
          >
            {{ cat.name }}
            <span class="count">{{ cat.count }}</span>
          </button>
        </div>
      </div>
    </div>
    
    <!-- 筛选排序 -->
    <div class="filter-bar">
      <div class="container">
        <div class="filter-wrapper">
          <div class="sort-options">
            <span class="label">排序方式：</span>
            <button 
              v-for="opt in sortOptions" 
              :key="opt.value"
              :class="['sort-btn', { active: sortBy === opt.value }]"
              @click="sortBy = opt.value"
            >
              <span class="icon" v-if="opt.icon">{{ opt.icon }}</span>
              {{ opt.label }}
            </button>
          </div>
          <div class="search-box">
            <el-input 
              v-model="keyword" 
              placeholder="搜索产品名称..." 
              clearable
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button @click="handleSearch">搜索</el-button>
              </template>
            </el-input>
          </div>
        </div>
        <div class="result-info">
          共找到 <span class="count">{{ total }}</span> 件商品
        </div>
      </div>
    </div>
    
    <!-- 商品列表 -->
    <div class="product-list">
      <div class="container">
        <div class="product-grid" v-loading="loading">
          <div 
            v-for="product in products" 
            :key="product.id" 
            class="product-card"
            @click="goDetail(product.id)"
          >
            <div class="product-image">
              <img :src="product.image" :alt="product.name" />
              <div class="product-tag" v-if="product.tag">{{ product.tag }}</div>
            </div>
            <div class="product-info">
              <h4 class="product-name">{{ product.name }}</h4>
              <p class="product-desc">{{ product.desc }}</p>
              <div class="product-price">
                <span class="current-price">¥{{ product.price }}</span>
                <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
              </div>
              <div class="product-meta">
                <span class="sales">已售{{ product.sales }}件</span>
                <el-button type="primary" size="small" round @click.stop="addToCart(product)">加入购物车</el-button>
              </div>
            </div>
          </div>
        </div>
        
        <el-empty v-if="!loading && products.length === 0" description="暂无商品" />
        
        <!-- 分页 -->
        <div class="pagination-wrapper" v-if="total > pageSize">
          <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="prev, pager, next"
            @current-change="loadProducts"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const activeCategory = ref(null)
const sortBy = ref('default')
const keyword = ref('')
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const products = ref([])

const categories = ref([
  { id: 1, name: '新鲜蔬菜', count: 45 },
  { id: 2, name: '时令水果', count: 38 },
  { id: 3, name: '五谷杂粮', count: 26 },
  { id: 4, name: '禽蛋肉类', count: 32 },
  { id: 5, name: '干货特产', count: 28 },
  { id: 6, name: '茶叶饮品', count: 19 }
])

const sortOptions = [
  { label: '综合', value: 'default', icon: '🔥' },
  { label: '销量', value: 'sales', icon: '📊' },
  { label: '价格低到高', value: 'price_asc', icon: '↑' },
  { label: '价格高到低', value: 'price_desc', icon: '↓' }
]

const selectCategory = (id) => {
  activeCategory.value = id
  currentPage.value = 1
  loadProducts()
}

const handleSearch = () => {
  currentPage.value = 1
  loadProducts()
}

const loadProducts = async () => {
  loading.value = true
  // 模拟API请求
  await new Promise(resolve => setTimeout(resolve, 500))
  
  // 模拟数据
  const mockProducts = [
    { id: 1, name: '红豆薏米', desc: '云南红豆薏米组合，祛湿养颜，适合煮粥或煲汤', image: 'https://picsum.photos/300/300?random=21', price: 29.9, originalPrice: 49.9, sales: 1234, tag: '推荐' },
    { id: 2, name: '蜂蜜', desc: '四川农家土蜂蜜，纯天然无添加，口感香甜', image: 'https://picsum.photos/300/300?random=22', price: 39.9, originalPrice: 68.0, sales: 856, tag: '' },
    { id: 3, name: '龙井茶', desc: '杭州龙井茶，色绿香郁，味甘形美，清香扑鼻', image: 'https://picsum.photos/300/300?random=23', price: 88.0, originalPrice: 128.0, sales: 567, tag: '' },
    { id: 4, name: '普洱茶', desc: '云南普洱茶，陈香浓郁，口感醇厚，越陈越香', image: 'https://picsum.photos/300/300?random=24', price: 68.0, originalPrice: 98.0, sales: 432, tag: '' },
    { id: 5, name: '有机苹果', desc: '山东烟台红富士，脆甜多汁，新鲜采摘', image: 'https://picsum.photos/300/300?random=25', price: 35.9, originalPrice: 55.0, sales: 2341, tag: '热销' },
    { id: 6, name: '土鸡蛋', desc: '农家散养土鸡蛋，蛋黄饱满，营养丰富', image: 'https://picsum.photos/300/300?random=26', price: 28.0, originalPrice: 38.0, sales: 1876, tag: '' },
    { id: 7, name: '五常大米', desc: '东北五常大米，颗粒饱满，香糯可口', image: 'https://picsum.photos/300/300?random=27', price: 59.9, originalPrice: 79.9, sales: 3421, tag: '爆款' },
    { id: 8, name: '新疆红枣', desc: '新疆若羌红枣，皮薄肉厚，甘甜如蜜', image: 'https://picsum.photos/300/300?random=28', price: 32.0, originalPrice: 48.0, sales: 1543, tag: '' }
  ]
  
  products.value = mockProducts
  total.value = 20
  loading.value = false
}

const goDetail = (id) => {
  router.push(`/product/${id}`)
}

const addToCart = (product) => {
  ElMessage.success(`已将 ${product.name} 加入购物车`)
}

onMounted(() => {
  if (route.query.id) {
    activeCategory.value = parseInt(route.query.id)
  }
  if (route.query.keyword) {
    keyword.value = route.query.keyword
  }
  loadProducts()
})
</script>

<style lang="scss" scoped>
$primary-color: #52c41a;
$primary-light: #73d13d;

.category-page {
  background: #f5f5f5;
  min-height: calc(100vh - 64px);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.category-header {
  background: linear-gradient(135deg, $primary-color, $primary-light);
  padding: 30px 0;
  
  h2 {
    color: #fff;
    font-size: 24px;
    display: flex;
    align-items: center;
    gap: 10px;
    
    .icon {
      font-size: 28px;
    }
  }
}

.category-tabs {
  background: #fff;
  padding: 16px 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  
  .tabs-wrapper {
    display: flex;
    gap: 12px;
    flex-wrap: wrap;
    
    .tab-btn {
      padding: 8px 20px;
      border: 1px solid #e4e7ed;
      background: #fff;
      border-radius: 20px;
      font-size: 14px;
      color: #666;
      cursor: pointer;
      transition: all 0.3s;
      display: flex;
      align-items: center;
      gap: 6px;
      
      &:hover {
        border-color: $primary-color;
        color: $primary-color;
      }
      
      &.active {
        background: $primary-color;
        border-color: $primary-color;
        color: #fff;
        
        .count {
          background: rgba(255, 255, 255, 0.3);
          color: #fff;
        }
      }
      
      .count {
        background: #f0f0f0;
        padding: 2px 8px;
        border-radius: 10px;
        font-size: 12px;
      }
    }
  }
}

.filter-bar {
  background: #fff;
  padding: 16px 0;
  margin-top: 1px;
  
  .filter-wrapper {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
  }
  
  .sort-options {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .label {
      color: #666;
      font-size: 14px;
    }
    
    .sort-btn {
      padding: 6px 16px;
      border: 1px solid #e4e7ed;
      background: #fff;
      border-radius: 4px;
      font-size: 13px;
      color: #666;
      cursor: pointer;
      transition: all 0.3s;
      display: flex;
      align-items: center;
      gap: 4px;
      
      &:hover, &.active {
        border-color: $primary-color;
        color: $primary-color;
      }
      
      &.active {
        background: #f6ffed;
      }
    }
  }
  
  .search-box {
    width: 300px;
  }
  
  .result-info {
    font-size: 14px;
    color: #999;
    
    .count {
      color: $primary-color;
      font-weight: 600;
    }
  }
}

.product-list {
  padding: 20px 0 40px;
}

.product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  min-height: 300px;
}

.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  cursor: pointer;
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
      transition: transform 0.3s;
    }
    
    &:hover img {
      transform: scale(1.05);
    }
    
    .product-tag {
      position: absolute;
      top: 10px;
      left: 10px;
      background: $primary-color;
      color: #fff;
      padding: 4px 10px;
      border-radius: 4px;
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
        color: #ff4d4f;
      }
      
      .original-price {
        font-size: 13px;
        color: #999;
        text-decoration: line-through;
        margin-left: 8px;
      }
    }
    
    .product-meta {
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

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>
