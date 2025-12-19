<template>
  <div class="commission-list">
    <div class="page-card">
      <div class="page-title">佣金管理</div>
      
      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stat-row mb-20">
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">累计佣金</div>
            <div class="stat-value">¥{{ stats.totalCommission }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">待结算佣金</div>
            <div class="stat-value">¥{{ stats.pendingCommission }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">已提现佣金</div>
            <div class="stat-value">¥{{ stats.withdrawnCommission }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">本月新增</div>
            <div class="stat-value">¥{{ stats.monthCommission }}</div>
          </div>
        </el-col>
      </el-row>
      
      <!-- 操作按钮 -->
      <div class="action-bar mb-20">
        <el-button type="primary" @click="handleBatchSettle">
          <el-icon><Finished /></el-icon>批量结算
        </el-button>
        <el-button type="success" @click="handleBatchUpgrade">
          <el-icon><TrendCharts /></el-icon>批量升级等级
        </el-button>
      </div>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="团长ID">
          <el-input v-model="queryParams.leaderId" placeholder="请输入团长ID" clearable />
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="queryParams.type" placeholder="请选择类型" clearable>
            <el-option label="订单佣金" :value="1" />
            <el-option label="提现" :value="2" />
            <el-option label="退款扣除" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待结算" :value="0" />
            <el-option label="已结算" :value="1" />
            <el-option label="已取消" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="leaderName" label="团长" width="120" />
        <el-table-column prop="typeDesc" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTagType(row.type)">{{ row.typeDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.type === 2 || row.type === 3 ? '#f56c6c' : '#67c23a' }">
              {{ row.type === 2 || row.type === 3 ? '-' : '+' }}¥{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="关联订单" width="180" />
        <el-table-column prop="statusDesc" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="120">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 0 && row.type === 2" 
              type="success" 
              link 
              @click="handleSettle(row)"
            >结算</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.current"
          v-model:page-size="queryParams.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCommissionPage, settleCommission, batchSettleCommission, batchUpgradeCommissionLevel } from '@/api/leader'

/**
 * 佣金管理页面
 * 展示佣金记录列表，支持查询和结算操作
 */

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

// 统计数据
const stats = ref({
  totalCommission: '0.00',
  pendingCommission: '0.00',
  withdrawnCommission: '0.00',
  monthCommission: '0.00'
})

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  leaderId: null,
  type: null,
  status: null
})

/**
 * 获取类型标签类型
 */
const getTypeTagType = (type) => {
  const types = { 1: 'success', 2: 'warning', 3: 'danger' }
  return types[type] || ''
}

/**
 * 获取状态标签类型
 */
const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'info' }
  return types[status] || 'info'
}

/**
 * 加载数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getCommissionPage({
      current: queryParams.current,
      size: queryParams.size,
      leaderId: queryParams.leaderId,
      type: queryParams.type
    })
    
    if (res.code === 200 && res.data) {
      const records = res.data.records || res.data
      tableData.value = records.map(item => ({
        id: item.id,
        leaderId: item.leaderId,
        leaderName: item.leaderName || '团长' + item.leaderId,
        type: item.type,
        typeDesc: item.typeDesc || (item.type === 1 ? '佣金收入' : '佣金提现'),
        amount: item.commissionAmount,
        orderNo: item.orderId ? 'ORD' + item.orderId : '-',
        status: item.status,
        statusDesc: item.statusDesc || (item.status === 0 ? '待结算' : '已结算'),
        remark: item.remark || '',
        createTime: item.createTime
      }))
      total.value = res.data.total || records.length
      
      // 计算统计数据
      let totalAmount = 0
      let pendingAmount = 0
      let withdrawnAmount = 0
      records.forEach(item => {
        if (item.type === 1) {
          totalAmount += parseFloat(item.commissionAmount || 0)
          if (item.status === 0) {
            pendingAmount += parseFloat(item.commissionAmount || 0)
          }
        } else if (item.type === 2 && item.status === 1) {
          withdrawnAmount += parseFloat(item.commissionAmount || 0)
        }
      })
      stats.value.totalCommission = totalAmount.toFixed(2)
      stats.value.pendingCommission = pendingAmount.toFixed(2)
      stats.value.withdrawnCommission = withdrawnAmount.toFixed(2)
    }
  } catch (error) {
    console.error('加载佣金记录失败:', error)
    ElMessage.error('加载佣金记录失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.current = 1
  loadData()
}

const handleReset = () => {
  queryParams.leaderId = null
  queryParams.type = null
  queryParams.status = null
  queryParams.current = 1
  loadData()
}

/**
 * 结算佣金
 */
const handleSettle = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要结算该佣金记录（¥${row.amount}）吗？`, '提示', {
      type: 'warning'
    })
    
    const res = await settleCommission(row.id)
    if (res.code === 200) {
      ElMessage.success('结算成功')
      loadData()
    } else {
      ElMessage.error(res.message || '结算失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('结算失败:', error)
      ElMessage.error('结算失败')
    }
  }
}

/**
 * 批量结算
 */
const handleBatchSettle = async () => {
  try {
    await ElMessageBox.confirm('确定要批量结算所有待结算的佣金记录吗？', '提示', {
      type: 'warning'
    })
    
    const res = await batchSettleCommission()
    if (res.code === 200) {
      ElMessage.success(`批量结算完成，共结算${res.data}条记录`)
      loadData()
    } else {
      ElMessage.error(res.message || '批量结算失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量结算失败:', error)
      ElMessage.error('批量结算失败')
    }
  }
}

/**
 * 批量升级团长等级
 */
const handleBatchUpgrade = async () => {
  try {
    await ElMessageBox.confirm('确定要批量升级所有团长的佣金等级吗？', '提示', {
      type: 'warning'
    })
    
    const res = await batchUpgradeCommissionLevel()
    if (res.code === 200) {
      ElMessage.success(`批量升级完成，共升级${res.data}位团长`)
    } else {
      ElMessage.error(res.message || '批量升级失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量升级失败:', error)
      ElMessage.error('批量升级失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.commission-list {
  .stat-row {
    .stat-item {
      background: #fff;
      border-radius: 8px;
      padding: 20px;
      text-align: center;
      box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
      
      .stat-label {
        font-size: 14px;
        color: #909399;
        margin-bottom: 8px;
      }
      
      .stat-value {
        font-size: 24px;
        font-weight: 600;
        color: #303133;
      }
    }
  }
  
  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
