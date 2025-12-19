<template>
  <div class="leader-list">
    <div class="page-card">
      <div class="page-title">团长列表</div>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="团长姓名">
          <el-input v-model="queryParams.name" placeholder="请输入团长姓名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="queryParams.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="审核通过" :value="1" />
            <el-option label="审核拒绝" :value="2" />
            <el-option label="已禁用" :value="3" />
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
        <el-table-column prop="name" label="团长姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="communityName" label="所属社区" width="150" />
        <el-table-column prop="commissionRate" label="佣金比例" width="100">
          <template #default="{ row }">
            {{ row.commissionRate }}%
          </template>
        </el-table-column>
        <el-table-column prop="totalCommission" label="累计佣金" width="120">
          <template #default="{ row }">
            ¥{{ row.totalCommission || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="statusDesc" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="primary" link @click="handleEditRate(row)">调整佣金</el-button>
            <el-button 
              v-if="row.status === 1" 
              type="danger" 
              link 
              @click="handleDisable(row)"
            >禁用</el-button>
            <el-button 
              v-if="row.status === 3" 
              type="success" 
              link 
              @click="handleEnable(row)"
            >启用</el-button>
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
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    
    <!-- 查看详情弹窗 -->
    <el-dialog v-model="detailVisible" title="团长详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="团长姓名">{{ currentLeader.name }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentLeader.phone }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ currentLeader.idCard }}</el-descriptions-item>
        <el-descriptions-item label="所属社区">{{ currentLeader.communityName }}</el-descriptions-item>
        <el-descriptions-item label="详细地址" :span="2">{{ currentLeader.address }}</el-descriptions-item>
        <el-descriptions-item label="佣金比例">{{ currentLeader.commissionRate }}%</el-descriptions-item>
        <el-descriptions-item label="累计佣金">¥{{ currentLeader.totalCommission || 0 }}</el-descriptions-item>
        <el-descriptions-item label="可提现佣金">¥{{ currentLeader.availableCommission || 0 }}</el-descriptions-item>
        <el-descriptions-item label="已提现佣金">¥{{ currentLeader.withdrawnCommission || 0 }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentLeader.status)">{{ currentLeader.statusDesc }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentLeader.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
    
    <!-- 调整佣金弹窗 -->
    <el-dialog v-model="rateVisible" title="调整佣金比例" width="400px">
      <el-form :model="rateForm" label-width="100px">
        <el-form-item label="团长姓名">
          <span>{{ currentLeader.name }}</span>
        </el-form-item>
        <el-form-item label="当前比例">
          <span>{{ currentLeader.commissionRate }}%</span>
        </el-form-item>
        <el-form-item label="新佣金比例">
          <el-input-number 
            v-model="rateForm.commissionRate" 
            :min="0" 
            :max="100" 
            :precision="2"
          />
          <span class="ml-10">%</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rateVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRate">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getLeaderPage, updateLeaderStatus, updateCommissionRate } from '@/api/leader'

/**
 * 团长列表页面
 * 展示团长列表，支持搜索、查看详情、调整佣金等操作
 */

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const detailVisible = ref(false)
const rateVisible = ref(false)
const currentLeader = ref({})

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  name: '',
  phone: '',
  status: null
})

// 佣金表单
const rateForm = reactive({
  commissionRate: 5
})

/**
 * 获取状态标签类型
 */
const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }
  return types[status] || 'info'
}

/**
 * 加载数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getLeaderPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载团长列表失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 搜索
 */
const handleSearch = () => {
  queryParams.current = 1
  loadData()
}

/**
 * 重置
 */
const handleReset = () => {
  queryParams.name = ''
  queryParams.phone = ''
  queryParams.status = null
  queryParams.current = 1
  loadData()
}

/**
 * 查看详情
 */
const handleView = (row) => {
  currentLeader.value = row
  detailVisible.value = true
}

/**
 * 调整佣金
 */
const handleEditRate = (row) => {
  currentLeader.value = row
  rateForm.commissionRate = row.commissionRate
  rateVisible.value = true
}

/**
 * 保存佣金比例
 */
const handleSaveRate = async () => {
  try {
    await updateCommissionRate(currentLeader.value.id, rateForm.commissionRate)
    ElMessage.success('佣金比例更新成功')
    rateVisible.value = false
    loadData()
  } catch (error) {
    console.error('更新佣金比例失败:', error)
  }
}

/**
 * 禁用团长
 */
const handleDisable = (row) => {
  ElMessageBox.confirm('确定要禁用该团长吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await updateLeaderStatus(row.id, 3)
    ElMessage.success('禁用成功')
    loadData()
  }).catch(() => {})
}

/**
 * 启用团长
 */
const handleEnable = (row) => {
  ElMessageBox.confirm('确定要启用该团长吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await updateLeaderStatus(row.id, 1)
    ElMessage.success('启用成功')
    loadData()
  }).catch(() => {})
}

const handleSizeChange = () => loadData()
const handleCurrentChange = () => loadData()

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.leader-list {
  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
