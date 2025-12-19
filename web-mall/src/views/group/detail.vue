<template>
  <div class="group-detail-page">
    <div class="container">
      <div class="group-card">
        <!-- 拼团状态 -->
        <div class="group-status" :class="statusClass">
          <div class="status-icon">{{ statusIcon }}</div>
          <div class="status-info">
            <h3>{{ statusText }}</h3>
            <p v-if="group.status === 0">还差 {{ group.remainCount }} 人成团</p>
          </div>
          <div class="countdown" v-if="group.status === 0">
            <span class="label">剩余时间</span>
            <div class="time">
              <span class="num">{{ countdown.hours }}</span>:
              <span class="num">{{ countdown.minutes }}</span>:
              <span class="num">{{ countdown.seconds }}</span>
            </div>
          </div>
        </div>
        
        <!-- 拼团成员 -->
        <div class="group-members">
          <div class="member-list">
            <div 
              v-for="(member, index) in members" 
              :key="index" 
              class="member-item"
              :class="{ leader: member.isLeader }"
            >
              <el-avatar :size="56" :src="member.avatar">
                {{ member.nickname?.charAt(0) || '?' }}
              </el-avatar>
              <span class="name">{{ member.nickname || '等待加入' }}</span>
              <span class="tag" v-if="member.isLeader">团长</span>
            </div>
            <div 
              v-for="i in group.remainCount" 
              :key="'empty-' + i" 
              class="member-item empty"
            >
              <div class="empty-avatar">?</div>
              <span class="name">等待加入</span>
            </div>
          </div>
        </div>
        
        <!-- 商品信息 -->
        <div class="product-info">
          <img :src="product.image" class="product-image" />
          <div class="product-detail">
            <h4>{{ product.name }}</h4>
            <p>{{ product.desc }}</p>
            <div class="price">
              <span class="current">¥{{ product.groupPrice }}</span>
              <span class="original">¥{{ product.originalPrice }}</span>
            </div>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="action-section" v-if="group.status === 0">
          <el-button type="primary" size="large" class="join-btn" @click="handleJoin">
            立即参团 ¥{{ product.groupPrice }}
          </el-button>
          <el-button size="large" @click="handleShare">
            邀请好友参团
          </el-button>
        </div>
      </div>
      
      <!-- 拼团规则 -->
      <div class="rules-card">
        <h3>拼团规则</h3>
        <div class="rules-list">
          <div class="rule-item">
            <span class="step">1</span>
            <div class="rule-content">
              <h4>选择商品开团或参团</h4>
              <p>选择心仪商品，发起拼团或参与已有拼团</p>
            </div>
          </div>
          <div class="rule-item">
            <span class="step">2</span>
            <div class="rule-content">
              <h4>邀请好友参团</h4>
              <p>分享拼团链接，邀请好友一起拼单</p>
            </div>
          </div>
          <div class="rule-item">
            <span class="step">3</span>
            <div class="rule-content">
              <h4>人满成团发货</h4>
              <p>达到成团人数后，商家安排发货</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getGroupDetail, joinGroup as joinGroupApi } from '@/api/group'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)

const group = ref({
  id: 1,
  status: 0, // 0-进行中 1-已成团 2-已失败
  requiredCount: 3,
  currentCount: 2,
  remainCount: 1,
  remainSeconds: 7200
})

const members = ref([])

const product = ref({
  id: 1,
  name: '',
  desc: '',
  image: '',
  groupPrice: 0,
  originalPrice: 0
})

const countdown = reactive({
  hours: '00',
  minutes: '00',
  seconds: '00'
})

let timer = null

const statusClass = computed(() => {
  const map = { 0: 'ongoing', 1: 'success', 2: 'failed' }
  return map[group.value.status]
})

const statusIcon = computed(() => {
  const map = { 0: '⏳', 1: '✅', 2: '❌' }
  return map[group.value.status]
})

const statusText = computed(() => {
  const map = { 0: '拼团进行中', 1: '拼团成功', 2: '拼团失败' }
  return map[group.value.status]
})

const loadGroupDetail = async () => {
  const groupId = route.params.id
  if (!groupId) {
    ElMessage.error('拼团ID不存在')
    router.push('/group')
    return
  }
  
  loading.value = true
  try {
    const res = await getGroupDetail(groupId)
    console.log('拼团详情API返回:', res)
    const resData = res.data || res
    if (resData) {
      const data = resData
      console.log('拼团详情数据:', data)
      group.value = {
        id: data.id,
        status: data.status,
        requiredCount: data.requiredCount,
        currentCount: data.currentCount,
        remainCount: data.remainCount,
        remainSeconds: data.remainSeconds || 0
      }
      console.log('设置的group.value:', group.value)
      
      // 设置商品信息
      product.value = {
        id: data.productId,
        name: data.productName,
        desc: data.productName,
        image: data.productImage || 'https://picsum.photos/200/200?random=' + data.productId,
        groupPrice: data.groupPrice,
        originalPrice: data.originalPrice || data.groupPrice * 1.5
      }
      
      // 设置成员信息
      if (data.members && data.members.length > 0) {
        members.value = data.members.map((m, index) => ({
          id: m.id,
          nickname: m.nickname || '用户' + m.userId,
          avatar: m.avatar,
          isLeader: index === 0 || m.userId === data.leaderUserId
        }))
      } else {
        // 至少显示团长
        members.value = [{
          id: 1,
          nickname: data.leaderNickname || '团长',
          avatar: data.leaderAvatar,
          isLeader: true
        }]
      }
      
      // 初始化倒计时
      if (data.remainSeconds > 0) {
        updateCountdown()
      }
    } else {
      ElMessage.error(res.message || '获取拼团详情失败')
    }
  } catch (error) {
    console.error('获取拼团详情失败:', error)
    ElMessage.error('获取拼团详情失败')
  } finally {
    loading.value = false
  }
}

const updateCountdown = () => {
  let totalSeconds = group.value.remainSeconds
  if (totalSeconds > 0) {
    totalSeconds--
    group.value.remainSeconds = totalSeconds
    countdown.hours = String(Math.floor(totalSeconds / 3600)).padStart(2, '0')
    countdown.minutes = String(Math.floor((totalSeconds % 3600) / 60)).padStart(2, '0')
    countdown.seconds = String(totalSeconds % 60).padStart(2, '0')
  }
}

const handleJoin = async () => {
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
  
  try {
    loading.value = true
    // 直接使用字符串类型的ID，避免JavaScript精度丢失
    const groupId = group.value.id
    console.log('参团请求参数:', { groupId, userId })
    const res = await joinGroupApi({
      groupId: groupId,
      userId: userId,
      nickname: userStore.nickname || '用户' + userId,
      avatar: userStore.avatar || '',
      quantity: 1
    })
    
    if (res.code === 200) {
      ElMessage.success('参团成功！')
      loadGroupDetail() // 刷新数据
    } else {
      ElMessage.error(res.message || '参团失败')
    }
  } catch (error) {
    console.error('参团失败:', error)
    ElMessage.error('参团失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleShare = () => {
  const url = window.location.href
  navigator.clipboard.writeText(url).then(() => {
    ElMessage.success('分享链接已复制到剪贴板')
  }).catch(() => {
    ElMessage.info('请手动复制链接分享')
  })
}

onMounted(() => {
  loadGroupDetail()
  timer = setInterval(updateCountdown, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
$primary-color: #52c41a;

.group-detail-page {
  background: #f5f5f5;
  min-height: calc(100vh - 64px);
  padding: 20px 0 40px;
}

.container {
  max-width: 800px;
  margin: 0 auto;
  padding: 0 20px;
}

.group-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  margin-bottom: 20px;
}

.group-status {
  display: flex;
  align-items: center;
  padding: 24px;
  gap: 16px;
  
  &.ongoing {
    background: linear-gradient(135deg, #fff7e6, #fffbe6);
  }
  
  &.success {
    background: linear-gradient(135deg, #f6ffed, #d9f7be);
  }
  
  &.failed {
    background: linear-gradient(135deg, #fff1f0, #ffccc7);
  }
  
  .status-icon {
    font-size: 40px;
  }
  
  .status-info {
    flex: 1;
    
    h3 {
      font-size: 20px;
      color: #333;
      margin-bottom: 4px;
    }
    
    p {
      font-size: 14px;
      color: #ff4d4f;
    }
  }
  
  .countdown {
    text-align: center;
    
    .label {
      font-size: 12px;
      color: #999;
      display: block;
      margin-bottom: 8px;
    }
    
    .time {
      display: flex;
      align-items: center;
      gap: 4px;
      
      .num {
        background: #333;
        color: #fff;
        padding: 6px 10px;
        border-radius: 6px;
        font-size: 18px;
        font-weight: 600;
      }
    }
  }
}

.group-members {
  padding: 30px;
  border-bottom: 1px solid #f0f0f0;
  
  .member-list {
    display: flex;
    justify-content: center;
    gap: 40px;
  }
  
  .member-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8px;
    position: relative;
    
    .name {
      font-size: 14px;
      color: #333;
    }
    
    .tag {
      position: absolute;
      top: -8px;
      right: -8px;
      background: #ff4d4f;
      color: #fff;
      font-size: 10px;
      padding: 2px 6px;
      border-radius: 8px;
    }
    
    &.empty {
      .empty-avatar {
        width: 56px;
        height: 56px;
        border-radius: 50%;
        background: #f0f0f0;
        border: 2px dashed #d9d9d9;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 24px;
        color: #999;
      }
      
      .name {
        color: #999;
      }
    }
  }
}

.product-info {
  display: flex;
  gap: 16px;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  
  .product-image {
    width: 100px;
    height: 100px;
    border-radius: 8px;
    object-fit: cover;
  }
  
  .product-detail {
    flex: 1;
    
    h4 {
      font-size: 16px;
      color: #333;
      margin-bottom: 8px;
    }
    
    p {
      font-size: 13px;
      color: #999;
      margin-bottom: 12px;
    }
    
    .price {
      .current {
        font-size: 20px;
        font-weight: 700;
        color: #ff4d4f;
      }
      
      .original {
        font-size: 14px;
        color: #999;
        text-decoration: line-through;
        margin-left: 8px;
      }
    }
  }
}

.action-section {
  padding: 20px;
  display: flex;
  gap: 16px;
  
  .join-btn {
    flex: 2;
    height: 50px;
    font-size: 16px;
  }
  
  .el-button:not(.join-btn) {
    flex: 1;
    height: 50px;
  }
}

.rules-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  
  h3 {
    font-size: 18px;
    color: #333;
    margin-bottom: 20px;
  }
  
  .rules-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  
  .rule-item {
    display: flex;
    gap: 16px;
    
    .step {
      width: 32px;
      height: 32px;
      background: $primary-color;
      color: #fff;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: 600;
      flex-shrink: 0;
    }
    
    .rule-content {
      h4 {
        font-size: 15px;
        color: #333;
        margin-bottom: 4px;
      }
      
      p {
        font-size: 13px;
        color: #999;
      }
    }
  }
}
</style>
