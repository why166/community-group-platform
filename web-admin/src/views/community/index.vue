<template>
  <div class="community-list">
    <div class="page-card">
      <div class="page-title">社区管理</div>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="社区名称">
          <el-input v-model="queryParams.name" placeholder="请输入社区名称" clearable />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="queryParams.city" placeholder="请输入城市" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>重置
          </el-button>
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增社区
          </el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="社区名称" width="150" />
        <el-table-column prop="fullAddress" label="地址" show-overflow-tooltip />
        <el-table-column prop="memberCount" label="社区人数" width="100" />
        <el-table-column prop="leaderName" label="团长" width="100" />
        <el-table-column prop="statusDesc" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button 
              v-if="row.status === 1" 
              type="danger" 
              link 
              @click="handleUpdateStatus(row, 0)"
            >禁用</el-button>
            <el-button 
              v-else 
              type="success" 
              link 
              @click="handleUpdateStatus(row, 1)"
            >启用</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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
    
    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑社区' : '新增社区'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="社区名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入社区名称" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="省份" prop="province">
              <el-input v-model="form.province" placeholder="省份" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="城市" prop="city">
              <el-input v-model="form.city" placeholder="城市" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="区县" prop="district">
              <el-input v-model="form.district" placeholder="区县" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="社区人数">
          <el-input-number v-model="form.memberCount" :min="0" />
        </el-form-item>
        <el-form-item label="社区描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入社区描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCommunityPage, createCommunity, updateCommunity, updateCommunityStatus, deleteCommunity } from '@/api/community'

/**
 * 社区管理页面
 * 展示社区列表，支持增删改查操作
 */

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  name: '',
  city: ''
})

// 表单数据
const form = reactive({
  id: null,
  name: '',
  province: '',
  city: '',
  district: '',
  address: '',
  memberCount: 0,
  description: ''
})

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入社区名称', trigger: 'blur' }],
  province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  district: [{ required: true, message: '请输入区县', trigger: 'blur' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

/**
 * 加载数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getCommunityPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载社区列表失败:', error)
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
  queryParams.city = ''
  queryParams.current = 1
  loadData()
}

/**
 * 重置表单
 */
const resetForm = () => {
  form.id = null
  form.name = ''
  form.province = ''
  form.city = ''
  form.district = ''
  form.address = ''
  form.memberCount = 0
  form.description = ''
}

/**
 * 新增
 */
const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

/**
 * 编辑
 */
const handleEdit = (row) => {
  Object.assign(form, row)
  isEdit.value = true
  dialogVisible.value = true
}

/**
 * 提交表单
 */
const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (isEdit.value) {
      await updateCommunity(form)
      ElMessage.success('更新成功')
    } else {
      await createCommunity(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存失败:', error)
  }
}

/**
 * 更新状态
 */
const handleUpdateStatus = async (row, status) => {
  const action = status === 1 ? '启用' : '禁用'
  ElMessageBox.confirm(`确定要${action}该社区吗？`, '提示', {
    type: 'warning'
  }).then(async () => {
    await updateCommunityStatus(row.id, status)
    ElMessage.success(`${action}成功`)
    loadData()
  }).catch(() => {})
}

/**
 * 删除
 */
const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该社区吗？', '提示', {
    type: 'warning'
  }).then(async () => {
    await deleteCommunity(row.id)
    ElMessage.success('删除成功')
    loadData()
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.community-list {
  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
