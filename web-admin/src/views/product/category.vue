<template>
  <div class="product-category">
    <div class="page-card">
      <div class="page-title">商品分类</div>
      
      <!-- 操作栏 -->
      <div class="table-toolbar">
        <el-button type="success" @click="handleAdd(null)">
          <el-icon><Plus /></el-icon>新增一级分类
        </el-button>
      </div>
      
      <!-- 表格 -->
      <el-table 
        :data="tableData" 
        v-loading="loading" 
        row-key="id"
        :tree-props="{ children: 'children' }"
        stripe
      >
        <el-table-column prop="name" label="分类名称" min-width="200" />
        <el-table-column prop="level" label="层级" width="80">
          <template #default="{ row }">
            <el-tag :type="getLevelType(row.level)">{{ row.level }}级</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="80" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button 
              v-if="row.level < 3" 
              type="primary" 
              link 
              @click="handleAdd(row)"
            >添加子分类</el-button>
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
          </template>
        </el-table-column>
      </el-table>
    </div>
    
    <!-- 新增/编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="上级分类" v-if="form.parentId">
          <span>{{ parentName }}</span>
        </el-form-item>
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="分类图标">
          <div class="image-upload-wrapper">
            <el-upload
              class="image-uploader"
              action="/api/file/upload"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :before-upload="beforeUpload"
              accept="image/*"
            >
              <img v-if="form.icon" :src="form.icon" class="uploaded-image" />
              <div v-else class="upload-placeholder">
                <el-icon class="upload-icon"><Plus /></el-icon>
                <span>上传图标</span>
              </div>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

/**
 * 商品分类页面
 * 展示分类树形结构，支持增删改操作
 */

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const isEdit = ref(false)
const parentName = ref('')
const formRef = ref(null)

// 表单数据
const form = reactive({
  id: null,
  name: '',
  parentId: 0,
  level: 1,
  icon: '',
  sortOrder: 0
})

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }]
}

// 弹窗标题
const dialogTitle = computed(() => {
  if (isEdit.value) return '编辑分类'
  return form.parentId ? '添加子分类' : '新增一级分类'
})

/**
 * 获取层级标签类型
 */
const getLevelType = (level) => {
  const types = { 1: '', 2: 'success', 3: 'warning' }
  return types[level] || ''
}

/**
 * 加载数据（模拟数据）
 */
const loadData = async () => {
  loading.value = true
  try {
    // 模拟分类树形数据
    tableData.value = [
      {
        id: 1, name: '生鲜水果', level: 1, sortOrder: 1, status: 1,
        children: [
          { id: 11, name: '新鲜水果', level: 2, sortOrder: 1, status: 1, parentId: 1 },
          { id: 12, name: '海鲜水产', level: 2, sortOrder: 2, status: 1, parentId: 1 }
        ]
      },
      {
        id: 2, name: '蔬菜肉蛋', level: 1, sortOrder: 2, status: 1,
        children: [
          { id: 21, name: '新鲜蔬菜', level: 2, sortOrder: 1, status: 1, parentId: 2 },
          { id: 22, name: '肉禽蛋品', level: 2, sortOrder: 2, status: 1, parentId: 2 }
        ]
      },
      { id: 3, name: '粮油调味', level: 1, sortOrder: 3, status: 1, children: [] },
      { id: 4, name: '休闲零食', level: 1, sortOrder: 4, status: 1, children: [] },
      { id: 5, name: '酒水饮料', level: 1, sortOrder: 5, status: 1, children: [] }
    ]
  } finally {
    loading.value = false
  }
}

/**
 * 重置表单
 */
const resetForm = () => {
  form.id = null
  form.name = ''
  form.parentId = 0
  form.level = 1
  form.icon = ''
  form.sortOrder = 0
}

/**
 * 新增分类
 */
const handleAdd = (parent) => {
  resetForm()
  isEdit.value = false
  if (parent) {
    form.parentId = parent.id
    form.level = parent.level + 1
    parentName.value = parent.name
  }
  dialogVisible.value = true
}

/**
 * 编辑分类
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
  ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
  dialogVisible.value = false
  loadData()
}

/**
 * 更新状态
 */
const handleUpdateStatus = (row, status) => {
  ElMessage.success(status === 1 ? '启用成功' : '禁用成功')
  loadData()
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
    form.icon = response.data
    ElMessage.success('图标上传成功')
  } else {
    ElMessage.error(response.message || '图标上传失败')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.product-category {
  .table-toolbar {
    margin-bottom: 16px;
  }
}

.image-upload-wrapper {
  .image-uploader {
    :deep(.el-upload) {
      border: 2px dashed #dcdfe6;
      border-radius: 8px;
      cursor: pointer;
      overflow: hidden;
      transition: all 0.3s;
      
      &:hover {
        border-color: #409eff;
      }
    }
  }
  
  .uploaded-image {
    width: 100px;
    height: 100px;
    object-fit: cover;
    display: block;
  }
  
  .upload-placeholder {
    width: 100px;
    height: 100px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #909399;
    
    .upload-icon {
      font-size: 24px;
      margin-bottom: 6px;
    }
    
    span {
      font-size: 12px;
    }
  }
}
</style>
