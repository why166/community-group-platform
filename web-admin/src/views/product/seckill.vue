<template>
  <div class="seckill-list">
    <div class="page-card">
      <div class="page-title">秒杀管理</div>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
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
          <el-button type="success" @click="handleAdd">
            <el-icon><Plus /></el-icon>创建秒杀
          </el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column label="价格" width="150">
          <template #default="{ row }">
            <div>
              <span style="color: #999; text-decoration: line-through;">¥{{ row.originalPrice }}</span>
              <span style="color: #f56c6c; font-weight: bold; margin-left: 8px;">¥{{ row.seckillPrice }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="库存/已售" width="120">
          <template #default="{ row }">
            {{ row.remainStock }} / {{ row.soldCount }}
          </template>
        </el-table-column>
        <el-table-column prop="limitCount" label="限购" width="80" />
        <el-table-column label="活动时间" width="320">
          <template #default="{ row }">
            {{ row.startTime }} ~ {{ row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="statusDesc" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="200">
          <template #default="{ row }">
            <el-button 
              v-if="row.status === 0" 
              type="primary" 
              link 
              @click="handleEdit(row)"
            >编辑</el-button>
            <el-button 
              v-if="row.status === 0" 
              type="info" 
              link 
              @click="handleWarmUp(row)"
            >预热库存</el-button>
            <el-button 
              v-if="row.status === 0 || row.status === 1" 
              type="danger" 
              link 
              @click="handleCancel(row)"
            >取消</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑秒杀' : '创建秒杀'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="选择商品" prop="productId">
          <el-select v-model="form.productId" placeholder="请选择商品" filterable style="width: 100%;">
            <el-option 
              v-for="item in productList" 
              :key="item.id" 
              :label="item.name" 
              :value="item.id" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="活动标题">
          <el-input v-model="form.title" placeholder="请输入活动标题" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="秒杀价格" prop="seckillPrice">
              <el-input-number v-model="form.seckillPrice" :min="0" :precision="2" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="秒杀库存" prop="seckillStock">
              <el-input-number v-model="form.seckillStock" :min="1" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="每人限购">
          <el-input-number v-model="form.limitCount" :min="1" />
        </el-form-item>
        <el-form-item label="活动时间" prop="timeRange">
          <el-date-picker
            v-model="form.timeRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%;"
          />
        </el-form-item>
        <el-form-item label="活动描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入活动描述" />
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
import { getSeckillPage, createSeckill, updateSeckill, cancelSeckill, warmUpSeckillStock } from '@/api/seckill'
import { getProductPage } from '@/api/product'

/**
 * 秒杀管理页面
 * 展示秒杀活动列表，支持创建、编辑、取消、库存预热等操作
 */

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

// 商品列表
const productList = ref([])

// 查询参数
const queryParams = reactive({
  current: 1,
  size: 10,
  status: null
})

// 表单数据
const form = reactive({
  id: null,
  productId: null,
  title: '',
  seckillPrice: 0,
  seckillStock: 100,
  limitCount: 1,
  timeRange: [],
  description: ''
})

// 表单验证规则
const rules = {
  productId: [{ required: true, message: '请选择商品', trigger: 'change' }],
  seckillPrice: [{ required: true, message: '请输入秒杀价格', trigger: 'blur' }],
  seckillStock: [{ required: true, message: '请输入秒杀库存', trigger: 'blur' }],
  timeRange: [{ required: true, message: '请选择活动时间', trigger: 'change' }]
}

/**
 * 获取状态标签类型
 */
const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'warning', 3: 'danger' }
  return types[status] || 'info'
}

/**
 * 加载数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getSeckillPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载秒杀列表失败:', error)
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

const resetForm = () => {
  form.id = null
  form.productId = null
  form.title = ''
  form.seckillPrice = 0
  form.seckillStock = 100
  form.limitCount = 1
  form.timeRange = []
  form.description = ''
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  // 显式赋值确保id正确传递
  form.id = row.id
  form.productId = row.productId
  form.title = row.title || ''
  form.seckillPrice = row.seckillPrice
  form.seckillStock = row.seckillStock
  form.limitCount = row.limitCount || 1
  form.description = row.description || ''
  form.timeRange = [row.startTime, row.endTime]
  isEdit.value = true
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    const data = {
      id: form.id,
      productId: form.productId,
      title: form.title,
      seckillPrice: form.seckillPrice,
      seckillStock: form.seckillStock,
      limitCount: form.limitCount,
      description: form.description,
      startTime: form.timeRange[0],
      endTime: form.timeRange[1]
    }
    console.log('提交数据:', data)
    if (isEdit.value) {
      await updateSeckill(data)
      ElMessage.success('更新成功')
    } else {
      await createSeckill(data)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存失败:', error)
  }
}

const handleWarmUp = async (row) => {
  await warmUpSeckillStock(row.id)
  ElMessage.success('库存预热成功')
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定要取消该秒杀活动吗？', '提示', { type: 'warning' })
    .then(async () => {
      await cancelSeckill(row.id)
      ElMessage.success('取消成功')
      loadData()
    }).catch(() => {})
}

// 加载商品列表
const loadProductList = async () => {
  try {
    const res = await getProductPage({ current: 1, size: 100, status: 1 })
    if (res.code === 200 && res.data) {
      productList.value = (res.data.records || res.data).map(item => ({
        id: item.id,
        name: item.name
      }))
    }
  } catch (error) {
    console.error('加载商品列表失败:', error)
  }
}

onMounted(() => {
  loadData()
  loadProductList()
})
</script>

<style lang="scss" scoped>
.seckill-list {
  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
