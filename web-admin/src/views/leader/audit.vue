<template>
  <div class="leader-audit">
    <div class="page-card">
      <div class="page-title">团长审核</div>
      
      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="团长姓名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="idCard" label="身份证号" width="180" />
        <el-table-column prop="communityName" label="申请社区" width="150" />
        <el-table-column prop="address" label="详细地址" show-overflow-tooltip />
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" fixed="right" width="150">
          <template #default="{ row }">
            <el-button type="success" link @click="handleAudit(row, 1)">通过</el-button>
            <el-button type="danger" link @click="handleAudit(row, 2)">拒绝</el-button>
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
    
    <!-- 审核弹窗 -->
    <el-dialog v-model="auditVisible" :title="auditForm.status === 1 ? '审核通过' : '审核拒绝'" width="500px">
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="团长姓名">
          <span>{{ currentLeader.name }}</span>
        </el-form-item>
        <el-form-item label="手机号">
          <span>{{ currentLeader.phone }}</span>
        </el-form-item>
        <el-form-item label="审核备注">
          <el-input 
            v-model="auditForm.auditRemark" 
            type="textarea" 
            :rows="3"
            :placeholder="auditForm.status === 1 ? '请输入审核通过备注' : '请输入拒绝原因'"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button 
          :type="auditForm.status === 1 ? 'success' : 'danger'" 
          @click="handleSubmitAudit"
        >
          {{ auditForm.status === 1 ? '确认通过' : '确认拒绝' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getLeaderPage, auditLeader } from '@/api/leader'

/**
 * 团长审核页面
 * 展示待审核的团长列表，支持通过或拒绝操作
 */

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const auditVisible = ref(false)
const currentLeader = ref({})

// 查询参数（只查询待审核的）
const queryParams = reactive({
  current: 1,
  size: 10,
  status: 0
})

// 审核表单
const auditForm = reactive({
  leaderId: null,
  status: 1,
  auditRemark: ''
})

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
    console.error('加载待审核团长列表失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 打开审核弹窗
 */
const handleAudit = (row, status) => {
  currentLeader.value = row
  auditForm.leaderId = row.id
  auditForm.status = status
  auditForm.auditRemark = ''
  auditVisible.value = true
}

/**
 * 提交审核
 */
const handleSubmitAudit = async () => {
  try {
    await auditLeader(auditForm)
    ElMessage.success(auditForm.status === 1 ? '审核通过' : '已拒绝')
    auditVisible.value = false
    loadData()
  } catch (error) {
    console.error('审核失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.leader-audit {
  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
