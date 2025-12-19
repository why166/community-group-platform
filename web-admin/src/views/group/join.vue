<template>
  <div class="group-join">
    <div class="page-card">
      <div class="page-title">发起/参与拼团</div>
      
      <!-- 商品选择 -->
      <div class="product-section">
        <h3>选择商品</h3>
        <el-row :gutter="20">
          <el-col :span="6" v-for="product in productList" :key="product.id">
            <div 
              class="product-card" 
              :class="{ active: selectedProduct?.id === product.id }"
              @click="selectProduct(product)"
            >
              <el-image 
                :src="product.mainImage || 'https://via.placeholder.com/200'" 
                style="width: 100%; height: 150px;"
                fit="cover"
              />
              <div class="product-info">
                <h4>{{ product.name }}</h4>
                <div class="price">
                  <span class="group-price">¥{{ product.groupPrice }}</span>
                  <span class="original-price">¥{{ product.originalPrice }}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
      
      <!-- 可参与的拼团 -->
      <div class="available-section mt-30" v-if="selectedProduct">
        <h3>可参与的拼团</h3>
        <div v-if="availableGroups.length > 0" class="group-list">
          <div 
            v-for="group in availableGroups" 
            :key="group.id" 
            class="group-card"
          >
            <div class="group-header">
              <span class="group-no">{{ group.groupNo }}</span>
              <el-tag type="warning" size="small">还差{{ group.remainCount }}人</el-tag>
            </div>
            <div class="group-members">
              <el-avatar 
                v-for="member in group.members" 
                :key="member.id" 
                :size="32" 
                :src="member.avatar"
              />
              <div 
                v-for="i in group.remainCount" 
                :key="'empty-' + i" 
                class="empty-slot"
              >?</div>
            </div>
            <div class="group-footer">
              <span class="remain-time">剩余 {{ formatRemainTime(group.remainSeconds) }}</span>
              <el-button type="primary" size="small" @click="handleJoinGroup(group)">
                参与拼团
              </el-button>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无可参与的拼团" />
        
        <div class="create-section mt-20">
          <el-button type="success" size="large" @click="handleCreateGroup">
            <el-icon><Plus /></el-icon>
            自己开团
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 创建拼团弹窗 -->
    <el-dialog v-model="createVisible" title="发起拼团" width="500px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="100px">
        <el-form-item label="商品">
          <span>{{ selectedProduct?.name }}</span>
        </el-form-item>
        <el-form-item label="团购价">
          <span class="price-text">¥{{ selectedProduct?.groupPrice }}</span>
        </el-form-item>
        <el-form-item label="成团人数" prop="requiredCount">
          <el-radio-group v-model="createForm.requiredCount">
            <el-radio-button :label="2">2人团</el-radio-button>
            <el-radio-button :label="3">3人团</el-radio-button>
            <el-radio-button :label="5">5人团</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="购买数量" prop="quantity">
          <el-input-number v-model="createForm.quantity" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="有效时长">
          <el-radio-group v-model="createForm.validHours">
            <el-radio-button :label="12">12小时</el-radio-button>
            <el-radio-button :label="24">24小时</el-radio-button>
            <el-radio-button :label="48">48小时</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="选择社区" prop="communityId">
          <el-select v-model="createForm.communityId" placeholder="请选择社区" style="width: 100%;">
            <el-option 
              v-for="item in communityList" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id" 
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="confirmCreate">确认开团</el-button>
      </template>
    </el-dialog>
    
    <!-- 参与拼团弹窗 -->
    <el-dialog v-model="joinVisible" title="参与拼团" width="400px">
      <el-form :model="joinForm" label-width="80px">
        <el-form-item label="购买数量">
          <el-input-number v-model="joinForm.quantity" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="支付金额">
          <span class="price-text">¥{{ (selectedProduct?.groupPrice * joinForm.quantity).toFixed(2) }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="joinVisible = false">取消</el-button>
        <el-button type="primary" :loading="joining" @click="confirmJoin">确认参团</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getAvailableGroups, createGroup, joinGroup } from '@/api/group'
import { getHotProducts } from '@/api/product'

/**
 * 发起/参与拼团页面
 * 支持选择商品、查看可参与拼团、发起新拼团
 */

const selectedProduct = ref(null)
const availableGroups = ref([])
const createVisible = ref(false)
const joinVisible = ref(false)
const creating = ref(false)
const joining = ref(false)
const createFormRef = ref(null)
const selectedGroup = ref(null)

// 商品列表（模拟数据）
const productList = ref([
  { id: 1, name: '新鲜红富士苹果', mainImage: '', originalPrice: 15.00, groupPrice: 12.00 },
  { id: 2, name: '有机西红柿', mainImage: '', originalPrice: 8.00, groupPrice: 6.00 },
  { id: 3, name: '土鸡蛋30枚装', mainImage: '', originalPrice: 25.00, groupPrice: 20.00 },
  { id: 4, name: '五常大米10斤', mainImage: '', originalPrice: 60.00, groupPrice: 50.00 }
])

// 社区列表
const communityList = ref([
  { id: 1, name: '阳光花园小区' },
  { id: 2, name: '翠苑小区' },
  { id: 3, name: '金色家园' }
])

// 创建拼团表单
const createForm = reactive({
  requiredCount: 3,
  quantity: 1,
  validHours: 24,
  communityId: null
})

const createRules = {
  requiredCount: [{ required: true, message: '请选择成团人数', trigger: 'change' }],
  quantity: [{ required: true, message: '请输入购买数量', trigger: 'blur' }],
  communityId: [{ required: true, message: '请选择社区', trigger: 'change' }]
}

// 参与拼团表单
const joinForm = reactive({
  quantity: 1
})

/**
 * 格式化剩余时间
 */
const formatRemainTime = (seconds) => {
  if (!seconds || seconds <= 0) return '已过期'
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  if (hours > 0) {
    return `${hours}小时${minutes}分钟`
  }
  return `${minutes}分钟`
}

/**
 * 选择商品
 */
const selectProduct = async (product) => {
  selectedProduct.value = product
  // 加载可参与的拼团
  try {
    const res = await getAvailableGroups(product.id, null, 5)
    availableGroups.value = res.data || []
  } catch (error) {
    // 使用模拟数据
    availableGroups.value = [
      {
        id: 1,
        groupNo: 'GB20231215001',
        remainCount: 1,
        remainSeconds: 3600,
        members: [
          { id: 1, avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' },
          { id: 2, avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png' }
        ]
      }
    ]
  }
}

/**
 * 发起拼团
 */
const handleCreateGroup = () => {
  createForm.communityId = null
  createVisible.value = true
}

/**
 * 确认创建拼团
 */
const confirmCreate = async () => {
  await createFormRef.value.validate()
  creating.value = true
  try {
    const userId = localStorage.getItem('userId') || 1
    await createGroup({
      productId: selectedProduct.value.id,
      leaderUserId: userId,
      communityId: createForm.communityId,
      requiredCount: createForm.requiredCount,
      quantity: createForm.quantity,
      type: 0,
      validHours: createForm.validHours
    })
    ElMessage.success('拼团创建成功！')
    createVisible.value = false
    selectProduct(selectedProduct.value)
  } catch (error) {
    console.error('创建拼团失败:', error)
  } finally {
    creating.value = false
  }
}

/**
 * 参与拼团
 */
const handleJoinGroup = (group) => {
  selectedGroup.value = group
  joinForm.quantity = 1
  joinVisible.value = true
}

/**
 * 确认参团
 */
const confirmJoin = async () => {
  joining.value = true
  try {
    const userId = localStorage.getItem('userId') || 1
    await joinGroup({
      groupId: selectedGroup.value.id,
      userId: userId,
      nickname: '用户' + userId,
      quantity: joinForm.quantity
    })
    ElMessage.success('参团成功！')
    joinVisible.value = false
    selectProduct(selectedProduct.value)
  } catch (error) {
    console.error('参团失败:', error)
  } finally {
    joining.value = false
  }
}
</script>

<style lang="scss" scoped>
.group-join {
  .product-section, .available-section {
    h3 {
      font-size: 16px;
      color: #303133;
      margin-bottom: 16px;
    }
  }
  
  .product-card {
    border: 2px solid #ebeef5;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s;
    
    &:hover {
      border-color: #409eff;
    }
    
    &.active {
      border-color: #409eff;
      box-shadow: 0 0 10px rgba(64, 158, 255, 0.3);
    }
    
    .product-info {
      padding: 12px;
      
      h4 {
        font-size: 14px;
        color: #303133;
        margin-bottom: 8px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      
      .price {
        .group-price {
          font-size: 18px;
          font-weight: bold;
          color: #f56c6c;
        }
        
        .original-price {
          font-size: 12px;
          color: #999;
          text-decoration: line-through;
          margin-left: 8px;
        }
      }
    }
  }
  
  .group-list {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
  }
  
  .group-card {
    width: 280px;
    padding: 16px;
    background: #f5f7fa;
    border-radius: 8px;
    
    .group-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      
      .group-no {
        font-size: 12px;
        color: #909399;
      }
    }
    
    .group-members {
      display: flex;
      gap: 8px;
      margin-bottom: 12px;
      
      .empty-slot {
        width: 32px;
        height: 32px;
        border-radius: 50%;
        background: #dcdfe6;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 14px;
      }
    }
    
    .group-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      .remain-time {
        font-size: 12px;
        color: #e6a23c;
      }
    }
  }
  
  .create-section {
    text-align: center;
    padding: 20px;
    border-top: 1px solid #ebeef5;
  }
  
  .price-text {
    font-size: 20px;
    font-weight: bold;
    color: #f56c6c;
  }
}
</style>
