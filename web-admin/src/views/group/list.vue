<template>
  <div class="group-list">
    <div class="page-card">
      <div class="page-title">拼团列表</div>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="拼团中" :value="0" />
            <el-option label="拼团成功" :value="1" />
            <el-option label="拼团失败" :value="2" />
            <el-option label="已取消" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
          <el-button type="warning" @click="handleExpired">
            <el-icon><Timer /></el-icon>处理过期拼团
          </el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="groupNo" label="拼团编号" width="180" />
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <div class="product-info">
              <el-image 
                :src="row.productImage || 'https://via.placeholder.com/50'" 
                style="width: 50px; height: 50px; margin-right: 10px;"
                fit="cover"
              />
              <span>{{ row.productName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="groupPrice" label="团购价" width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold;">¥{{ row.groupPrice }}</span>
          </template>
        </el-table-column>
        <el-table-column label="拼团进度" width="150">
          <template #default="{ row }">
            <el-progress 
              :percentage="(row.currentCount / row.requiredCount) * 100" 
              :format="() => `${row.currentCount}/${row.requiredCount}`"
              :status="row.status === 1 ? 'success' : ''"
            />
          </template>
        </el-table-column>
        <el-table-column label="剩余时间" width="120">
          <template #default="{ row }">
            <span v-if="row.status === 0" style="color: #e6a23c;">
              {{ formatRemainTime(row.remainSeconds) }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="statusDesc" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="120">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看详情</el-button>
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
    
    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="拼团详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="拼团编号">{{ currentGroup.groupNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentGroup.status)">{{ currentGroup.statusDesc }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="商品名称" :span="2">{{ currentGroup.productName }}</el-descriptions-item>
        <el-descriptions-item label="团购价">¥{{ currentGroup.groupPrice }}</el-descriptions-item>
        <el-descriptions-item label="拼团进度">{{ currentGroup.currentCount }}/{{ currentGroup.requiredCount }}人</el-descriptions-item>
        <el-descriptions-item label="过期时间">{{ currentGroup.expireTime }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentGroup.createTime }}</el-descriptions-item>
      </el-descriptions>
      
      <div class="member-section">
        <h4>拼团成员</h4>
        <el-table :data="currentGroup.members || []" stripe size="small">
          <el-table-column label="用户" width="200">
            <template #default="{ row }">
              <div class="member-info">
                <el-avatar :size="32" :src="row.avatar" />
                <span class="ml-10">{{ row.nickname }}</span>
                <el-tag v-if="row.isLeader === 1" size="small" type="warning" class="ml-10">团长</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="payAmount" label="支付金额" width="100">
            <template #default="{ row }">¥{{ row.payAmount }}</template>
          </el-table-column>
          <el-table-column prop="statusDesc" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="getMemberStatusType(row.status)" size="small">{{ row.statusDesc }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="加入时间" />
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getGroupPage, getGroupById, handleExpiredGroups } from '@/api/group'

/**
 * 拼团列表页面
 * 展示拼团列表，支持查看详情、处理过期拼团等操作
 */

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const detailVisible = ref(false)
const currentGroup = ref({})

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  status: null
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
  if (hours > 0) {
    return `${hours}小时${minutes}分钟`
  }
  return `${minutes}分钟`
}

/**
 * 加载数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getGroupPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载拼团列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.current = 1
  loadData()
}

const handleReset = () => {
  queryParams.status = null
  queryParams.current = 1
  loadData()
}

/**
 * 查看详情
 */
const handleView = async (row) => {
  try {
    const res = await getGroupById(row.id)
    currentGroup.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取拼团详情失败:', error)
  }
}

/**
 * 处理过期拼团
 */
const handleExpired = async () => {
  try {
    await handleExpiredGroups()
    ElMessage.success('处理完成')
    loadData()
  } catch (error) {
    console.error('处理过期拼团失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.group-list {
  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
  
  .product-info {
    display: flex;
    align-items: center;
  }
  
  .member-section {
    margin-top: 20px;
    
    h4 {
      margin-bottom: 12px;
      color: #303133;
    }
  }
  
  .member-info {
    display: flex;
    align-items: center;
  }
}
</style>
