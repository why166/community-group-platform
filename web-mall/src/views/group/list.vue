<template>
  <div class="group-list-page">
    <div class="page-header">
      <div class="container">
        <h2><span class="icon">🔥</span> 拼团活动</h2>
        <p>邀请好友一起拼，价格更优惠</p>
      </div>
    </div>
    
    <div class="container">
      <!-- 筛选 -->
      <div class="filter-bar">
        <div class="filter-tabs">
          <button 
            v-for="tab in tabs" 
            :key="tab.value"
            :class="['tab-btn', { active: activeTab === tab.value }]"
            @click="activeTab = tab.value"
          >{{ tab.label }}</button>
        </div>
      </div>
      
      <!-- 拼团商品列表 -->
      <div class="group-grid" v-loading="loading">
        <div v-for="item in groupProducts" :key="item.id" class="group-card">
          <div class="card-image">
            <img :src="item.image" :alt="item.name" />
            <div class="group-tag">{{ item.groupCount }}人团</div>
          </div>
          <div class="card-content">
            <h4 class="product-name">{{ item.name }}</h4>
            <p class="product-desc">{{ item.desc }}</p>
            <div class="price-row">
              <div class="price-info">
                <span class="label">拼团价</span>
                <span class="price">¥{{ item.groupPrice }}</span>
                <span class="original">¥{{ item.originalPrice }}</span>
              </div>
              <span class="sales">已拼{{ item.groupSales }}件</span>
            </div>
            <div class="action-row">
              <el-button type="primary" round @click="goGroup(item)">去拼团</el-button>
              <el-button round @click="createGroup(item)">自己开团</el-button>
            </div>
          </div>
          
          <!-- 进行中的拼团 -->
          <div class="ongoing-groups" v-if="item.ongoingGroups && item.ongoingGroups.length > 0">
            <div class="ongoing-header">
              <span>正在拼团</span>
            </div>
            <div v-for="group in item.ongoingGroups.slice(0, 2)" :key="group.id" class="ongoing-item">
              <el-avatar :size="28" :src="group.leaderAvatar">{{ group.leaderName?.charAt(0) }}</el-avatar>
              <span class="leader-name">{{ group.leaderName }}</span>
              <span class="remain">还差{{ group.remainCount }}人</span>
              <el-button type="primary" size="small" text @click="joinGroup(group)">去参团</el-button>
            </div>
          </div>
        </div>
      </div>
      
      <el-empty v-if="!loading && groupProducts.length === 0" description="暂无拼团活动" />
      
      <!-- 分页 -->
      <div class="pagination-wrapper" v-if="total > 12">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="12"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getGroupList, getAvailableGroups, createGroup as createGroupApi, joinGroup as joinGroupApi, autoMatchGroup } from '@/api/group'
import { getProductList } from '@/api/product'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const activeTab = ref('all')
const currentPage = ref(1)
const total = ref(0)

const tabs = [
  { label: '全部', value: 'all' },
  { label: '2人团', value: '2' },
  { label: '3人团', value: '3' },
  { label: '5人团', value: '5' }
]

const groupProducts = ref([])

const loadData = async () => {
  loading.value = true
  try {
    // 构建查询参数，根据开团人数筛选
    const params = { current: currentPage.value, size: 12, status: 1 }
    // 如果选择了具体的开团人数，添加筛选条件
    if (activeTab.value !== 'all') {
      params.groupSize = parseInt(activeTab.value)
    }
    // 获取商品列表
    const productRes = await getProductList(params)
    if (productRes.code === 200 && productRes.data) {
      const products = productRes.data.records || productRes.data
      total.value = productRes.data.total || products.length
      
      // 为每个商品获取进行中的拼团
      const productsWithGroups = await Promise.all(products.map(async (product) => {
        try {
          const groupRes = await getAvailableGroups(product.id, null, 3)
          const ongoingGroups = groupRes.code === 200 && groupRes.data ? groupRes.data.map(g => ({
            id: g.id,
            leaderName: g.leaderNickname || '用户' + g.leaderUserId,
            leaderAvatar: g.leaderAvatar,
            remainCount: g.remainCount
          })) : []
          
          return {
            id: product.id,
            name: product.name,
            desc: product.description || product.name,
            image: product.mainImage || 'https://picsum.photos/400/300?random=' + product.id,
            groupPrice: product.groupPrice,
            originalPrice: product.originalPrice,
            groupCount: product.groupSize || 2, // 使用商品配置的开团人数
            groupSales: product.salesCount || 0,
            ongoingGroups
          }
        } catch (e) {
          return {
            id: product.id,
            name: product.name,
            desc: product.description || product.name,
            image: product.mainImage || 'https://picsum.photos/400/300?random=' + product.id,
            groupPrice: product.groupPrice,
            originalPrice: product.originalPrice,
            groupCount: product.groupSize || 2, // 使用商品配置的开团人数
            groupSales: product.salesCount || 0,
            ongoingGroups: []
          }
        }
      }))
      
      groupProducts.value = productsWithGroups
    }
  } catch (error) {
    console.error('加载拼团商品失败:', error)
    ElMessage.error('加载拼团商品失败')
  } finally {
    loading.value = false
  }
}

const goGroup = (item) => {
  router.push(`/product/${item.id}`)
}

const createGroup = async (item) => {
  // 从userStore获取用户ID
  const userId = userStore.userId
  if (!userId) {
    ElMessageBox.confirm('请先登录后再开团', '提示', {
      confirmButtonText: '去登录',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      router.push('/login')
    }).catch(() => {})
    return
  }
  
  try {
    // 获取用户所在社区ID，默认为1
    const communityId = localStorage.getItem('communityId') || '1'
    // 直接使用字符串类型的ID，避免JavaScript精度丢失
    const res = await createGroupApi({
      productId: item.id,
      productName: item.name,
      productImage: item.image,
      groupPrice: item.groupPrice,
      requiredCount: item.groupCount || 2,
      leaderUserId: userId,
      leaderNickname: userStore.nickname || '用户' + userId,
      communityId: communityId,
      quantity: 1,
      validHours: 24,
      type: 0
    })
    
    if (res.code === 200 && res.data) {
      ElMessage.success('开团成功！')
      router.push(`/group/${res.data}`)
    } else {
      ElMessage.error(res.message || '开团失败')
    }
  } catch (error) {
    console.error('开团失败:', error)
    ElMessage.error('开团失败，请稍后重试')
  }
}

const joinGroup = async (group) => {
  // 从userStore获取用户ID
  const userId = userStore.userId
  if (!userId) {
    ElMessageBox.confirm('请先登录后再参团', '提示', {
      confirmButtonText: '去登录',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      router.push('/login')
    }).catch(() => {})
    return
  }
  
  router.push(`/group/${group.id}`)
}

watch(activeTab, () => {
  currentPage.value = 1
  loadData()
})

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
$primary-color: #52c41a;

.group-list-page {
  background: #f5f5f5;
  min-height: calc(100vh - 64px);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-header {
  background: linear-gradient(135deg, $primary-color, #73d13d);
  padding: 40px 0;
  
  h2 {
    color: #fff;
    font-size: 28px;
    margin-bottom: 10px;
    display: flex;
    align-items: center;
    gap: 10px;
  }
  
  p {
    color: rgba(255, 255, 255, 0.9);
    font-size: 16px;
  }
}

.filter-bar {
  background: #fff;
  padding: 16px 20px;
  border-radius: 12px;
  margin: 20px 0;
  
  .filter-tabs {
    display: flex;
    gap: 12px;
    
    .tab-btn {
      padding: 8px 24px;
      border: 1px solid #e4e7ed;
      background: #fff;
      border-radius: 20px;
      font-size: 14px;
      color: #666;
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover, &.active {
        border-color: $primary-color;
        color: $primary-color;
        background: #f6ffed;
      }
    }
  }
}

.group-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
  min-height: 300px;
}

.group-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
  
  .card-image {
    position: relative;
    height: 200px;
    
    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
    
    .group-tag {
      position: absolute;
      top: 12px;
      left: 12px;
      background: #ff4d4f;
      color: #fff;
      padding: 4px 12px;
      border-radius: 12px;
      font-size: 13px;
      font-weight: 500;
    }
  }
  
  .card-content {
    padding: 20px;
    
    .product-name {
      font-size: 18px;
      font-weight: 600;
      color: #333;
      margin-bottom: 8px;
    }
    
    .product-desc {
      font-size: 14px;
      color: #999;
      margin-bottom: 16px;
    }
    
    .price-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      
      .price-info {
        display: flex;
        align-items: baseline;
        gap: 8px;
        
        .label {
          font-size: 13px;
          color: #999;
        }
        
        .price {
          font-size: 24px;
          font-weight: 700;
          color: #ff4d4f;
        }
        
        .original {
          font-size: 14px;
          color: #999;
          text-decoration: line-through;
        }
      }
      
      .sales {
        font-size: 13px;
        color: #999;
      }
    }
    
    .action-row {
      display: flex;
      gap: 12px;
      
      .el-button {
        flex: 1;
      }
    }
  }
  
  .ongoing-groups {
    border-top: 1px solid #f0f0f0;
    padding: 16px 20px;
    background: #fafafa;
    
    .ongoing-header {
      font-size: 13px;
      color: #999;
      margin-bottom: 12px;
    }
    
    .ongoing-item {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 8px 0;
      
      .leader-name {
        font-size: 14px;
        color: #333;
      }
      
      .remain {
        flex: 1;
        font-size: 13px;
        color: #ff4d4f;
      }
    }
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  padding: 30px 0;
}
</style>
