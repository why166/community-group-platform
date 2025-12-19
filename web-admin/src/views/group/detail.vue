<template>
  <div class="group-detail">
    <div class="page-card">
      <div class="page-title">
        <el-button type="primary" link @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>返回
        </el-button>
        拼团详情
      </div>
      
      <!-- 拼团信息 -->
      <div class="group-info" v-loading="loading">
        <el-row :gutter="30">
          <el-col :span="8">
            <el-image 
              :src="groupInfo.productImage || 'https://via.placeholder.com/300'" 
              style="width: 100%; border-radius: 8px;"
              fit="cover"
            />
          </el-col>
          <el-col :span="16">
            <h2 class="product-name">{{ groupInfo.productName }}</h2>
            <div class="price-row">
              <span class="group-price">¥{{ groupInfo.groupPrice }}</span>
              <span class="original-price">¥{{ groupInfo.originalPrice }}</span>
            </div>
            
            <el-descriptions :column="2" class="mt-20">
              <el-descriptions-item label="拼团编号">{{ groupInfo.groupNo }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="getStatusType(groupInfo.status)">{{ groupInfo.statusDesc }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="拼团进度">
                <el-progress 
                  :percentage="(groupInfo.currentCount / groupInfo.requiredCount) * 100" 
                  :format="() => `${groupInfo.currentCount}/${groupInfo.requiredCount}人`"
                  :status="groupInfo.status === 1 ? 'success' : ''"
                  style="width: 200px;"
                />
              </el-descriptions-item>
              <el-descriptions-item label="剩余时间">
                <span v-if="groupInfo.status === 0" class="remain-time">
                  {{ formatRemainTime(groupInfo.remainSeconds) }}
                </span>
                <span v-else>-</span>
              </el-descriptions-item>
              <el-descriptions-item label="过期时间">{{ groupInfo.expireTime }}</el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ groupInfo.createTime }}</el-descriptions-item>
            </el-descriptions>
            
            <!-- 操作按钮 -->
            <div class="action-buttons mt-20" v-if="groupInfo.status === 0">
              <el-button type="primary" size="large" @click="handleJoin">
                立即参团
              </el-button>
              <el-button size="large" @click="handleShare">
                分享拼团
              </el-button>
            </div>
          </el-col>
        </el-row>
      </div>
      
      <!-- 拼团成员 -->
      <div class="member-section mt-30">
        <h3>拼团成员</h3>
        <div class="member-list">
          <div 
            v-for="(member, index) in groupInfo.members || []" 
            :key="member.id" 
            class="member-item"
          >
            <el-avatar :size="50" :src="member.avatar" />
            <div class="member-info">
              <span class="nickname">{{ member.nickname }}</span>
              <el-tag v-if="member.isLeader === 1" size="small" type="warning">团长</el-tag>
              <span class="join-time">{{ member.createTime }}</span>
            </div>
            <div class="member-status">
              <el-tag :type="getMemberStatusType(member.status)" size="small">
                {{ member.statusDesc }}
              </el-tag>
            </div>
          </div>
          
          <!-- 空位 -->
          <div 
            v-for="i in (groupInfo.requiredCount - (groupInfo.members?.length || 0))" 
            :key="'empty-' + i" 
            class="member-item empty"
          >
            <div class="empty-avatar">
              <el-icon><Plus /></el-icon>
            </div>
            <span class="empty-text">等待加入</span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 参团弹窗 -->
    <el-dialog v-model="joinVisible" title="参与拼团" width="400px">
      <el-form :model="joinForm" label-width="80px">
        <el-form-item label="购买数量">
          <el-input-number v-model="joinForm.quantity" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="支付金额">
          <span class="pay-amount">¥{{ (groupInfo.groupPrice * joinForm.quantity).toFixed(2) }}</span>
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
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getGroupById, joinGroup } from '@/api/group'

/**
 * 拼团详情页面
 * 展示拼团详细信息，支持参与拼团
 */

const route = useRoute()
const loading = ref(false)
const joining = ref(false)
const joinVisible = ref(false)
const groupInfo = ref({})

const joinForm = reactive({
  quantity: 1
})

/**
 * 获取状态标签类型
 */
const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return types[status] || 'info'
}

/**
 * 获取成员状态标签类型
 */
const getMemberStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'danger' }
  return types[status] || 'info'
}

/**
 * 格式化剩余时间
 */
const formatRemainTime = (seconds) => {
  if (!seconds || seconds <= 0) return '已过期'
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60
  if (hours > 0) {
    return `${hours}小时${minutes}分钟`
  }
  return `${minutes}分${secs}秒`
}

/**
 * 加载拼团详情
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getGroupById(route.params.id)
    groupInfo.value = res.data
  } catch (error) {
    console.error('加载拼团详情失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 参与拼团
 */
const handleJoin = () => {
  joinVisible.value = true
}

/**
 * 确认参团
 */
const confirmJoin = async () => {
  joining.value = true
  try {
    // 模拟用户ID，实际应从登录状态获取
    const userId = localStorage.getItem('userId') || 1
    await joinGroup({
      groupId: groupInfo.value.id,
      userId: userId,
      nickname: '用户' + userId,
      quantity: joinForm.quantity
    })
    ElMessage.success('参团成功！')
    joinVisible.value = false
    loadData()
  } catch (error) {
    console.error('参团失败:', error)
  } finally {
    joining.value = false
  }
}

/**
 * 分享拼团
 */
const handleShare = () => {
  // 复制链接到剪贴板
  const url = window.location.href
  navigator.clipboard.writeText(url)
  ElMessage.success('链接已复制，快去分享给好友吧！')
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.group-detail {
  .group-info {
    .product-name {
      font-size: 20px;
      color: #303133;
      margin-bottom: 16px;
    }
    
    .price-row {
      .group-price {
        font-size: 28px;
        font-weight: bold;
        color: #f56c6c;
      }
      
      .original-price {
        font-size: 14px;
        color: #999;
        text-decoration: line-through;
        margin-left: 12px;
      }
    }
    
    .remain-time {
      color: #e6a23c;
      font-weight: bold;
    }
    
    .action-buttons {
      display: flex;
      gap: 16px;
    }
  }
  
  .member-section {
    h3 {
      font-size: 16px;
      color: #303133;
      margin-bottom: 20px;
    }
    
    .member-list {
      display: flex;
      flex-wrap: wrap;
      gap: 20px;
    }
    
    .member-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 16px;
      background: #f5f7fa;
      border-radius: 8px;
      min-width: 280px;
      
      .member-info {
        flex: 1;
        
        .nickname {
          font-weight: 500;
          margin-right: 8px;
        }
        
        .join-time {
          display: block;
          font-size: 12px;
          color: #999;
          margin-top: 4px;
        }
      }
      
      &.empty {
        justify-content: center;
        border: 2px dashed #dcdfe6;
        background: transparent;
        
        .empty-avatar {
          width: 50px;
          height: 50px;
          border-radius: 50%;
          background: #f5f7fa;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 20px;
          color: #c0c4cc;
        }
        
        .empty-text {
          color: #c0c4cc;
        }
      }
    }
  }
  
  .pay-amount {
    font-size: 24px;
    font-weight: bold;
    color: #f56c6c;
  }
}
</style>
