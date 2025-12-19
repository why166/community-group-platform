<template>
  <div class="user-center">
    <div class="container">
      <div class="user-layout">
        <!-- 左侧菜单 -->
        <div class="user-sidebar">
          <div class="user-card">
            <el-avatar :size="64" :src="userStore.avatar">
              {{ userStore.nickname?.charAt(0) }}
            </el-avatar>
            <h3>{{ userStore.nickname }}</h3>
            <p>{{ userStore.phone }}</p>
          </div>
          <el-menu :default-active="activeMenu" @select="handleMenuSelect">
            <el-menu-item index="profile">
              <span>👤</span>
              <span>个人信息</span>
            </el-menu-item>
            <el-menu-item index="orders">
              <span>📦</span>
              <span>我的订单</span>
            </el-menu-item>
            <el-menu-item index="groups">
              <span>🔥</span>
              <span>我的拼团</span>
            </el-menu-item>
            <el-menu-item index="address">
              <span>📍</span>
              <span>收货地址</span>
            </el-menu-item>
            <el-menu-item index="settings">
              <span>⚙️</span>
              <span>账号设置</span>
            </el-menu-item>
          </el-menu>
        </div>
        
        <!-- 右侧内容 -->
        <div class="user-content">
          <!-- 个人信息 -->
          <div v-if="activeMenu === 'profile'" class="content-section">
            <h3>个人信息</h3>
            <el-form :model="profileForm" label-width="100px" class="profile-form">
              <el-form-item label="头像">
                <el-upload
                  class="avatar-uploader"
                  action="/api/file/upload"
                  :show-file-list="false"
                  :on-success="handleAvatarSuccess"
                >
                  <el-avatar :size="80" :src="profileForm.avatar">
                    {{ profileForm.nickname?.charAt(0) }}
                  </el-avatar>
                  <span class="upload-tip">点击更换</span>
                </el-upload>
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="profileForm.phone" disabled />
              </el-form-item>
              <el-form-item label="性别">
                <el-radio-group v-model="profileForm.gender">
                  <el-radio :label="1">男</el-radio>
                  <el-radio :label="2">女</el-radio>
                  <el-radio :label="0">保密</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveProfile">保存修改</el-button>
              </el-form-item>
            </el-form>
          </div>
          
          <!-- 我的订单 -->
          <div v-if="activeMenu === 'orders'" class="content-section">
            <h3>我的订单</h3>
            <el-tabs v-model="orderTab">
              <el-tab-pane label="全部" name="all" />
              <el-tab-pane label="待付款" name="unpaid" />
              <el-tab-pane label="待发货" name="unshipped" />
              <el-tab-pane label="待收货" name="shipped" />
              <el-tab-pane label="已完成" name="completed" />
            </el-tabs>
            <div class="order-list">
              <div v-for="order in orders" :key="order.id" class="order-item">
                <div class="order-header">
                  <span class="order-no">订单号：{{ order.orderNo }}</span>
                  <span class="order-status">{{ order.statusText }}</span>
                </div>
                <div class="order-content">
                  <img :src="order.productImage" class="product-image" />
                  <div class="product-info">
                    <h4>{{ order.productName }}</h4>
                    <p>数量：{{ order.quantity }}</p>
                  </div>
                  <div class="order-price">
                    <span class="price">¥{{ order.totalAmount }}</span>
                  </div>
                </div>
                <div class="order-footer">
                  <el-button v-if="order.status === 0" type="primary" size="small">去付款</el-button>
                  <el-button v-if="order.status === 2" type="primary" size="small">确认收货</el-button>
                  <el-button size="small">查看详情</el-button>
                </div>
              </div>
            </div>
            <el-empty v-if="orders.length === 0" description="暂无订单" />
          </div>
          
          <!-- 我的拼团 -->
          <div v-if="activeMenu === 'groups'" class="content-section">
            <h3>我的拼团</h3>
            <div class="group-list">
              <div v-for="group in myGroups" :key="group.id" class="group-item">
                <img :src="group.productImage" class="product-image" />
                <div class="group-info">
                  <h4>{{ group.productName }}</h4>
                  <p>{{ group.requiredCount }}人团 · {{ group.statusText }}</p>
                </div>
                <div class="group-action">
                  <el-button v-if="group.status === 0" type="primary" size="small">邀请好友</el-button>
                  <el-button size="small">查看详情</el-button>
                </div>
              </div>
            </div>
            <el-empty v-if="myGroups.length === 0" description="暂无拼团记录" />
          </div>
          
          <!-- 收货地址 -->
          <div v-if="activeMenu === 'address'" class="content-section">
            <div class="section-header">
              <h3>收货地址</h3>
              <el-button type="primary" size="small" @click="showAddressDialog = true">新增地址</el-button>
            </div>
            <div class="address-list">
              <div v-for="addr in addresses" :key="addr.id" class="address-item">
                <div class="address-info">
                  <div class="address-header">
                    <span class="name">{{ addr.name }}</span>
                    <span class="phone">{{ addr.phone }}</span>
                    <el-tag v-if="addr.isDefault" type="success" size="small">默认</el-tag>
                  </div>
                  <p class="address-detail">{{ addr.province }}{{ addr.city }}{{ addr.district }}{{ addr.detail }}</p>
                </div>
                <div class="address-actions">
                  <el-button type="primary" text size="small">编辑</el-button>
                  <el-button type="danger" text size="small">删除</el-button>
                </div>
              </div>
            </div>
            <el-empty v-if="addresses.length === 0" description="暂无收货地址" />
          </div>
          
          <!-- 账号设置 -->
          <div v-if="activeMenu === 'settings'" class="content-section">
            <h3>账号设置</h3>
            <div class="settings-list">
              <div class="setting-item">
                <span class="label">修改密码</span>
                <el-button type="primary" text>修改</el-button>
              </div>
              <div class="setting-item">
                <span class="label">绑定手机</span>
                <span class="value">{{ userStore.phone }}</span>
                <el-button type="primary" text>更换</el-button>
              </div>
              <div class="setting-item">
                <span class="label">绑定微信</span>
                <span class="value">未绑定</span>
                <el-button type="primary" text>绑定</el-button>
              </div>
              <div class="setting-item danger">
                <span class="label">退出登录</span>
                <el-button type="danger" @click="handleLogout">退出</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = ref('profile')
const orderTab = ref('all')
const showAddressDialog = ref(false)

const profileForm = reactive({
  nickname: '',
  phone: '',
  avatar: '',
  gender: 0
})

const orders = ref([
  { id: 1, orderNo: 'OD20240115001', productName: '云南红豆薏米组合', productImage: 'https://picsum.photos/100/100?random=71', quantity: 2, totalAmount: 59.8, status: 0, statusText: '待付款' },
  { id: 2, orderNo: 'OD20240114002', productName: '四川农家土蜂蜜', productImage: 'https://picsum.photos/100/100?random=72', quantity: 1, totalAmount: 39.9, status: 2, statusText: '待收货' }
])

const myGroups = ref([
  { id: 1, productName: '东北五常大米10斤', productImage: 'https://picsum.photos/100/100?random=73', requiredCount: 3, status: 0, statusText: '拼团中' },
  { id: 2, productName: '杭州龙井茶', productImage: 'https://picsum.photos/100/100?random=74', requiredCount: 5, status: 1, statusText: '已成团' }
])

const addresses = ref([
  { id: 1, name: '张三', phone: '138****8000', province: '浙江省', city: '杭州市', district: '西湖区', detail: '文三路100号', isDefault: true },
  { id: 2, name: '李四', phone: '139****9000', province: '浙江省', city: '杭州市', district: '滨江区', detail: '江南大道200号', isDefault: false }
])

const handleMenuSelect = (index) => {
  activeMenu.value = index
}

const handleAvatarSuccess = (response) => {
  if (response.code === 200) {
    profileForm.avatar = response.data
    ElMessage.success('头像上传成功')
  }
}

const saveProfile = () => {
  ElMessage.success('保存成功')
}

const handleLogout = () => {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

onMounted(() => {
  if (route.query.tab) {
    activeMenu.value = route.query.tab
  }
  profileForm.nickname = userStore.nickname
  profileForm.phone = userStore.phone
  profileForm.avatar = userStore.avatar
})
</script>

<style lang="scss" scoped>
$primary-color: #52c41a;

.user-center {
  background: #f5f5f5;
  min-height: calc(100vh - 64px);
  padding: 20px 0;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.user-layout {
  display: flex;
  gap: 20px;
}

.user-sidebar {
  width: 240px;
  flex-shrink: 0;
  
  .user-card {
    background: #fff;
    border-radius: 12px;
    padding: 30px 20px;
    text-align: center;
    margin-bottom: 16px;
    
    h3 {
      font-size: 18px;
      color: #333;
      margin: 16px 0 8px;
    }
    
    p {
      font-size: 14px;
      color: #999;
    }
  }
  
  .el-menu {
    border-radius: 12px;
    border: none;
    
    .el-menu-item {
      height: 50px;
      line-height: 50px;
      
      span:first-child {
        margin-right: 10px;
      }
      
      &.is-active {
        background: #f6ffed;
        color: $primary-color;
      }
    }
  }
}

.user-content {
  flex: 1;
  background: #fff;
  border-radius: 12px;
  padding: 24px;
}

.content-section {
  h3 {
    font-size: 18px;
    color: #333;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #f0f0f0;
  }
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
    padding-bottom: 16px;
    border-bottom: 1px solid #f0f0f0;
    
    h3 {
      margin: 0;
      padding: 0;
      border: none;
    }
  }
}

.profile-form {
  max-width: 500px;
  
  .avatar-uploader {
    cursor: pointer;
    position: relative;
    
    .upload-tip {
      display: block;
      font-size: 12px;
      color: #999;
      margin-top: 8px;
    }
  }
}

.order-list {
  .order-item {
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    margin-bottom: 16px;
    
    .order-header {
      display: flex;
      justify-content: space-between;
      padding: 12px 16px;
      background: #fafafa;
      border-radius: 8px 8px 0 0;
      
      .order-no {
        font-size: 13px;
        color: #666;
      }
      
      .order-status {
        font-size: 13px;
        color: $primary-color;
      }
    }
    
    .order-content {
      display: flex;
      align-items: center;
      padding: 16px;
      gap: 16px;
      
      .product-image {
        width: 80px;
        height: 80px;
        border-radius: 8px;
        object-fit: cover;
      }
      
      .product-info {
        flex: 1;
        
        h4 {
          font-size: 15px;
          color: #333;
          margin-bottom: 8px;
        }
        
        p {
          font-size: 13px;
          color: #999;
        }
      }
      
      .order-price {
        .price {
          font-size: 18px;
          font-weight: 600;
          color: #ff4d4f;
        }
      }
    }
    
    .order-footer {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
      padding: 12px 16px;
      border-top: 1px solid #f0f0f0;
    }
  }
}

.group-list {
  .group-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px;
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    margin-bottom: 12px;
    
    .product-image {
      width: 80px;
      height: 80px;
      border-radius: 8px;
      object-fit: cover;
    }
    
    .group-info {
      flex: 1;
      
      h4 {
        font-size: 15px;
        color: #333;
        margin-bottom: 8px;
      }
      
      p {
        font-size: 13px;
        color: #999;
      }
    }
    
    .group-action {
      display: flex;
      gap: 8px;
    }
  }
}

.address-list {
  .address-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px;
    border: 1px solid #f0f0f0;
    border-radius: 8px;
    margin-bottom: 12px;
    
    .address-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 8px;
      
      .name {
        font-size: 15px;
        font-weight: 500;
        color: #333;
      }
      
      .phone {
        font-size: 14px;
        color: #666;
      }
    }
    
    .address-detail {
      font-size: 14px;
      color: #666;
    }
  }
}

.settings-list {
  .setting-item {
    display: flex;
    align-items: center;
    padding: 16px 0;
    border-bottom: 1px solid #f0f0f0;
    
    .label {
      width: 120px;
      font-size: 15px;
      color: #333;
    }
    
    .value {
      flex: 1;
      font-size: 14px;
      color: #666;
    }
    
    &.danger {
      border-bottom: none;
      margin-top: 20px;
    }
  }
}
</style>
