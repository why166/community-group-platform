<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-title">团长总数</div>
          <div class="stat-value">{{ stats.leaderCount }}</div>
          <div class="stat-desc">较昨日 +12%</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-title">商品总数</div>
          <div class="stat-value">{{ stats.productCount }}</div>
          <div class="stat-desc">在售商品 {{ stats.onSaleCount }} 个</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-title">进行中拼团</div>
          <div class="stat-value">{{ stats.groupCount }}</div>
          <div class="stat-desc">今日新增 {{ stats.todayGroupCount }} 个</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-title">社区数量</div>
          <div class="stat-value">{{ stats.communityCount }}</div>
          <div class="stat-desc">覆盖用户 {{ stats.userCount }} 人</div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="20" class="mt-20">
      <el-col :span="16">
        <div class="page-card">
          <div class="card-header">
            <span class="card-title">拼团趋势</span>
            <el-radio-group v-model="chartType" size="small">
              <el-radio-button label="week">近7天</el-radio-button>
              <el-radio-button label="month">近30天</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="chartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="page-card">
          <div class="card-header">
            <span class="card-title">热门商品</span>
          </div>
          <div class="hot-products">
            <div 
              v-for="(item, index) in hotProducts" 
              :key="item.id" 
              class="product-item"
            >
              <span class="rank" :class="{ top: index < 3 }">{{ index + 1 }}</span>
              <span class="name">{{ item.name }}</span>
              <span class="sales">{{ item.salesCount }}件</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 最新拼团 -->
    <div class="page-card mt-20">
      <div class="card-header">
        <span class="card-title">最新拼团</span>
        <el-button type="primary" link @click="$router.push('/group/list')">
          查看更多 <el-icon><ArrowRight /></el-icon>
        </el-button>
      </div>
      <el-table :data="recentGroups" stripe>
        <el-table-column prop="groupNo" label="拼团编号" width="180" />
        <el-table-column prop="productName" label="商品名称" />
        <el-table-column prop="groupPrice" label="团购价" width="100">
          <template #default="{ row }">
            ¥{{ row.groupPrice }}
          </template>
        </el-table-column>
        <el-table-column label="拼团进度" width="150">
          <template #default="{ row }">
            <el-progress 
              :percentage="(row.currentCount / row.requiredCount) * 100" 
              :format="() => `${row.currentCount}/${row.requiredCount}`"
            />
          </template>
        </el-table-column>
        <el-table-column prop="statusDesc" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import * as echarts from 'echarts'

/**
 * 首页仪表盘
 * 展示平台核心数据统计和图表
 */

const chartRef = ref(null)
const chartType = ref('week')
let chartInstance = null

// 统计数据
const stats = ref({
  leaderCount: 128,
  productCount: 356,
  onSaleCount: 289,
  groupCount: 45,
  todayGroupCount: 12,
  communityCount: 86,
  userCount: 15680
})

// 热门商品
const hotProducts = ref([
  { id: 1, name: '新鲜红富士苹果', salesCount: 1256 },
  { id: 2, name: '有机西红柿', salesCount: 986 },
  { id: 3, name: '土鸡蛋30枚装', salesCount: 856 },
  { id: 4, name: '五常大米10斤', salesCount: 723 },
  { id: 5, name: '进口车厘子', salesCount: 654 }
])

// 最新拼团
const recentGroups = ref([
  { 
    groupNo: 'GB20231215001', 
    productName: '新鲜红富士苹果', 
    groupPrice: 12.00,
    currentCount: 2,
    requiredCount: 3,
    status: 0,
    statusDesc: '拼团中',
    createTime: '2023-12-15 10:30:00'
  },
  { 
    groupNo: 'GB20231215002', 
    productName: '有机西红柿', 
    groupPrice: 6.00,
    currentCount: 3,
    requiredCount: 3,
    status: 1,
    statusDesc: '拼团成功',
    createTime: '2023-12-15 09:20:00'
  },
  { 
    groupNo: 'GB20231215003', 
    productName: '土鸡蛋30枚装', 
    groupPrice: 20.00,
    currentCount: 1,
    requiredCount: 5,
    status: 0,
    statusDesc: '拼团中',
    createTime: '2023-12-15 08:15:00'
  }
])

/**
 * 获取状态标签类型
 */
const getStatusType = (status) => {
  const types = {
    0: 'warning',
    1: 'success',
    2: 'danger',
    3: 'info'
  }
  return types[status] || 'info'
}

/**
 * 初始化图表
 */
const initChart = () => {
  if (!chartRef.value) return
  
  chartInstance = echarts.init(chartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['新增拼团', '成功拼团']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '新增拼团',
        type: 'line',
        smooth: true,
        areaStyle: {
          opacity: 0.3
        },
        data: [120, 132, 101, 134, 90, 230, 210]
      },
      {
        name: '成功拼团',
        type: 'line',
        smooth: true,
        areaStyle: {
          opacity: 0.3
        },
        data: [80, 92, 71, 94, 60, 180, 160]
      }
    ]
  }
  
  chartInstance.setOption(option)
}

onMounted(() => {
  initChart()
  
  // 监听窗口大小变化
  window.addEventListener('resize', () => {
    chartInstance?.resize()
  })
})

watch(chartType, () => {
  // 切换图表数据
  initChart()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-row {
    .stat-card {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 12px;
      padding: 24px;
      color: #fff;
      
      .stat-title {
        font-size: 14px;
        opacity: 0.8;
        margin-bottom: 8px;
      }
      
      .stat-value {
        font-size: 32px;
        font-weight: 600;
      }
      
      .stat-desc {
        font-size: 12px;
        opacity: 0.7;
        margin-top: 8px;
      }
      
      &.green {
        background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
      }
      
      &.orange {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      
      &.blue {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
    }
  }
  
  .page-card {
    background: #fff;
    border-radius: 8px;
    padding: 20px;
    box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;
      
      .card-title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
      }
    }
    
    .chart-container {
      height: 300px;
    }
    
    .hot-products {
      .product-item {
        display: flex;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid #f0f0f0;
        
        &:last-child {
          border-bottom: none;
        }
        
        .rank {
          width: 24px;
          height: 24px;
          border-radius: 50%;
          background: #f0f0f0;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          color: #666;
          margin-right: 12px;
          
          &.top {
            background: linear-gradient(135deg, #f5af19 0%, #f12711 100%);
            color: #fff;
          }
        }
        
        .name {
          flex: 1;
          color: #333;
        }
        
        .sales {
          color: #999;
          font-size: 12px;
        }
      }
    }
  }
}
</style>
