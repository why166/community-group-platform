<template>
  <div class="product-list">
    <div class="page-card">
      <div class="page-title">商品列表</div>
      
      <!-- 搜索表单 -->
      <el-form :inline="true" :model="queryParams" class="search-form">
        <el-form-item label="商品名称">
          <el-input v-model="queryParams.name" placeholder="请输入商品名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
            <el-option label="下架" :value="0" />
            <el-option label="上架" :value="1" />
            <el-option label="预售" :value="2" />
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
            <el-icon><Plus /></el-icon>新增商品
          </el-button>
        </el-form-item>
      </el-form>
      
      <!-- 表格 -->
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="商品图片" width="100">
          <template #default="{ row }">
            <el-image 
              :src="row.mainImage || 'https://via.placeholder.com/60'" 
              :preview-src-list="[row.mainImage]"
              style="width: 60px; height: 60px;"
              fit="cover"
            />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="商品名称" min-width="150" show-overflow-tooltip />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column label="价格" width="150">
          <template #default="{ row }">
            <div>
              <span style="color: #999; text-decoration: line-through;">¥{{ row.originalPrice }}</span>
              <span style="color: #f56c6c; font-weight: bold; margin-left: 8px;">¥{{ row.groupPrice }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="availableStock" label="库存" width="80" />
        <el-table-column prop="salesCount" label="销量" width="80" />
        <el-table-column prop="groupSize" label="开团人数" width="100">
          <template #default="{ row }">
            <el-tag type="primary">{{ row.groupSize || 2 }}人团</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="statusDesc" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.statusDesc }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="220">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button 
              v-if="row.status === 0" 
              type="success" 
              link 
              @click="handleOnShelf(row)"
            >上架</el-button>
            <el-button 
              v-if="row.status === 1" 
              type="warning" 
              link 
              @click="handleOffShelf(row)"
            >下架</el-button>
            <el-button type="info" link @click="handleWarmUp(row)">预热库存</el-button>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑商品' : '新增商品'" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品副标题">
          <el-input v-model="form.subtitle" placeholder="请输入商品副标题" />
        </el-form-item>
        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类">
            <el-option label="生鲜水果" :value="1" />
            <el-option label="蔬菜肉蛋" :value="2" />
            <el-option label="粮油调味" :value="3" />
            <el-option label="休闲零食" :value="4" />
            <el-option label="酒水饮料" :value="5" />
          </el-select>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="原价" prop="originalPrice">
              <el-input-number v-model="form.originalPrice" :min="0" :precision="2" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="团购价" prop="groupPrice">
              <el-input-number v-model="form.groupPrice" :min="0" :precision="2" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="库存" prop="totalStock">
              <el-input-number v-model="form.totalStock" :min="0" style="width: 100%;" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开团人数" prop="groupSize">
              <el-input-number v-model="form.groupSize" :min="2" :max="100" style="width: 100%;" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="单位">
              <el-input v-model="form.unit" placeholder="如：斤、个、盒" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="规格">
              <el-input v-model="form.specification" placeholder="如：500g/份" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品主图">
          <div class="image-upload-wrapper">
            <el-upload
              class="image-uploader"
              action="/api/file/upload"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :before-upload="beforeUpload"
              accept="image/*"
            >
              <img v-if="form.mainImage" :src="form.mainImage" class="uploaded-image" />
              <div v-else class="upload-placeholder">
                <el-icon class="upload-icon"><Plus /></el-icon>
                <span>上传图片</span>
              </div>
            </el-upload>
            <div class="upload-tips">支持 JPG、PNG、GIF 格式，大小不超过 5MB</div>
          </div>
        </el-form-item>
        <el-form-item label="商品详情">
          <el-input v-model="form.detail" type="textarea" :rows="4" placeholder="请输入商品详情" />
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
import { Plus } from '@element-plus/icons-vue'
import { getProductPage, createProduct, updateProduct, onShelfProduct, offShelfProduct, deleteProduct, warmUpStock } from '@/api/product'

/**
 * 商品列表页面
 * 展示商品列表，支持增删改查、上下架、库存预热等操作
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
  status: null
})

// 表单数据
const form = reactive({
  id: null,
  name: '',
  subtitle: '',
  categoryId: null,
  mainImage: '',
  originalPrice: 0,
  groupPrice: 0,
  totalStock: 0,
  groupSize: 2,
  unit: '',
  specification: '',
  detail: ''
})

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  originalPrice: [{ required: true, message: '请输入原价', trigger: 'blur' }],
  groupPrice: [{ required: true, message: '请输入团购价', trigger: 'blur' }],
  totalStock: [{ required: true, message: '请输入库存', trigger: 'blur' }],
  groupSize: [{ required: true, message: '请输入开团人数', trigger: 'blur' }]
}

/**
 * 获取状态标签类型
 */
const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'warning' }
  return types[status] || 'info'
}

/**
 * 加载数据
 */
const loadData = async () => {
  loading.value = true
  try {
    const res = await getProductPage(queryParams)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载商品列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.current = 1
  loadData()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.status = null
  queryParams.current = 1
  loadData()
}

const resetForm = () => {
  Object.keys(form).forEach(key => {
    form[key] = key === 'id' || key === 'categoryId' ? null : 
                typeof form[key] === 'number' ? 0 : ''
  })
}

const handleAdd = () => {
  resetForm()
  isEdit.value = false
  dialogVisible.value = true
}

const handleEdit = (row) => {
  Object.assign(form, row)
  isEdit.value = true
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (isEdit.value) {
      await updateProduct(form)
      ElMessage.success('更新成功')
    } else {
      await createProduct(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存失败:', error)
  }
}

const handleOnShelf = async (row) => {
  await onShelfProduct(row.id)
  ElMessage.success('上架成功')
  loadData()
}

const handleOffShelf = async (row) => {
  await offShelfProduct(row.id)
  ElMessage.success('下架成功')
  loadData()
}

const handleWarmUp = async (row) => {
  await warmUpStock(row.id)
  ElMessage.success('库存预热成功')
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除该商品吗？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteProduct(row.id)
      ElMessage.success('删除成功')
      loadData()
    }).catch(() => {})
}

/**
 * 图片上传前校验
 */
const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5
  
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return false
  }
  return true
}

/**
 * 图片上传成功
 */
const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.mainImage = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.product-list {
  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}

.image-upload-wrapper {
  .image-uploader {
    :deep(.el-upload) {
      border: 2px dashed #dcdfe6;
      border-radius: 8px;
      cursor: pointer;
      position: relative;
      overflow: hidden;
      transition: all 0.3s;
      
      &:hover {
        border-color: #409eff;
      }
    }
  }
  
  .uploaded-image {
    width: 150px;
    height: 150px;
    object-fit: cover;
    display: block;
  }
  
  .upload-placeholder {
    width: 150px;
    height: 150px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #909399;
    
    .upload-icon {
      font-size: 32px;
      margin-bottom: 8px;
    }
    
    span {
      font-size: 14px;
    }
  }
  
  .upload-tips {
    font-size: 12px;
    color: #909399;
    margin-top: 8px;
  }
}
</style>
