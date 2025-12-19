<template>
  <div class="leader-apply">
    <div class="apply-container">
      <div class="apply-header">
        <img src="@/assets/logo.svg" alt="logo" class="logo" />
        <h1>团长入驻申请</h1>
        <p>加入我们，成为社区团购团长</p>
      </div>
      
      <el-card class="apply-card">
        <el-steps :active="currentStep" finish-status="success" align-center class="mb-30">
          <el-step title="填写信息" />
          <el-step title="选择社区" />
          <el-step title="提交审核" />
        </el-steps>
        
        <!-- 步骤1：填写基本信息 -->
        <div v-show="currentStep === 0">
          <el-form :model="form" :rules="rules" ref="formRef1" label-width="100px">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="form.name" placeholder="请输入真实姓名" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="身份证号" prop="idCard">
              <el-input v-model="form.idCard" placeholder="请输入身份证号" />
            </el-form-item>
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="form.address" type="textarea" :rows="2" placeholder="请输入详细地址" />
            </el-form-item>
          </el-form>
        </div>
        
        <!-- 步骤2：选择社区 -->
        <div v-show="currentStep === 1">
          <el-form :model="form" :rules="rules" ref="formRef2" label-width="100px">
            <el-form-item label="选择社区" prop="communityId">
              <el-select v-model="form.communityId" placeholder="请选择要入驻的社区" style="width: 100%;" filterable>
                <el-option 
                  v-for="item in communityList" 
                  :key="item.id" 
                  :label="item.name" 
                  :value="item.id"
                >
                  <span>{{ item.name }}</span>
                  <span style="color: #999; margin-left: 10px;">{{ item.address }}</span>
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item label="自提点地址" prop="pickupAddress">
              <el-input v-model="form.pickupAddress" type="textarea" :rows="2" placeholder="请输入自提点详细地址" />
            </el-form-item>
            <el-form-item label="备注说明">
              <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入其他说明（选填）" />
            </el-form-item>
          </el-form>
        </div>
        
        <!-- 步骤3：确认提交 -->
        <div v-show="currentStep === 2">
          <el-descriptions title="申请信息确认" :column="1" border>
            <el-descriptions-item label="姓名">{{ form.name }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ form.phone }}</el-descriptions-item>
            <el-descriptions-item label="身份证号">{{ form.idCard }}</el-descriptions-item>
            <el-descriptions-item label="详细地址">{{ form.address }}</el-descriptions-item>
            <el-descriptions-item label="入驻社区">{{ selectedCommunityName }}</el-descriptions-item>
            <el-descriptions-item label="自提点地址">{{ form.pickupAddress }}</el-descriptions-item>
            <el-descriptions-item label="备注说明">{{ form.remark || '无' }}</el-descriptions-item>
          </el-descriptions>
          
          <div class="agreement">
            <el-checkbox v-model="agreed">
              我已阅读并同意<a href="#" @click.prevent>《团长入驻协议》</a>
            </el-checkbox>
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="step-actions">
          <el-button v-if="currentStep > 0" @click="prevStep">上一步</el-button>
          <el-button v-if="currentStep < 2" type="primary" @click="nextStep">下一步</el-button>
          <el-button v-if="currentStep === 2" type="success" :loading="submitting" @click="handleSubmit">
            提交申请
          </el-button>
        </div>
      </el-card>
      
      <!-- 申请成功提示 -->
      <el-dialog v-model="successVisible" title="申请提交成功" width="400px" :close-on-click-modal="false">
        <div class="success-content">
          <el-icon class="success-icon"><CircleCheck /></el-icon>
          <p>您的团长入驻申请已提交成功！</p>
          <p>我们将在1-3个工作日内完成审核，请耐心等待。</p>
          <p>审核结果将通过短信通知您。</p>
        </div>
        <template #footer>
          <el-button type="primary" @click="$router.push('/login')">返回登录</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { applyLeader } from '@/api/leader'
import { getEnabledCommunities } from '@/api/community'

/**
 * 团长入驻申请页面
 * 提供团长入驻申请功能
 */

const currentStep = ref(0)
const submitting = ref(false)
const agreed = ref(false)
const successVisible = ref(false)
const formRef1 = ref(null)
const formRef2 = ref(null)

// 社区列表
const communityList = ref([
  { id: 1, name: '阳光花园小区', address: '北京市朝阳区阳光花园1号' },
  { id: 2, name: '翠苑小区', address: '北京市海淀区翠苑路10号' },
  { id: 3, name: '金色家园', address: '北京市西城区金色家园5号楼' }
])

// 表单数据
const form = reactive({
  name: '',
  phone: '',
  idCard: '',
  address: '',
  communityId: null,
  pickupAddress: '',
  remark: ''
})

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '身份证号格式不正确', trigger: 'blur' }
  ],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
  communityId: [{ required: true, message: '请选择社区', trigger: 'change' }],
  pickupAddress: [{ required: true, message: '请输入自提点地址', trigger: 'blur' }]
}

// 选中的社区名称
const selectedCommunityName = computed(() => {
  const community = communityList.value.find(c => c.id === form.communityId)
  return community ? community.name : ''
})

/**
 * 下一步
 */
const nextStep = async () => {
  if (currentStep.value === 0) {
    await formRef1.value.validate()
  } else if (currentStep.value === 1) {
    await formRef2.value.validate()
  }
  currentStep.value++
}

/**
 * 上一步
 */
const prevStep = () => {
  currentStep.value--
}

/**
 * 提交申请
 */
const handleSubmit = async () => {
  if (!agreed.value) {
    ElMessage.warning('请先阅读并同意团长入驻协议')
    return
  }
  
  submitting.value = true
  try {
    await applyLeader(form)
    successVisible.value = true
  } catch (error) {
    console.error('提交申请失败:', error)
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
.leader-apply {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 40px 20px;
  
  .apply-container {
    max-width: 700px;
    margin: 0 auto;
  }
  
  .apply-header {
    text-align: center;
    color: #fff;
    margin-bottom: 30px;
    
    .logo {
      width: 64px;
      height: 64px;
      margin-bottom: 16px;
    }
    
    h1 {
      font-size: 28px;
      margin-bottom: 8px;
    }
    
    p {
      opacity: 0.8;
    }
  }
  
  .apply-card {
    border-radius: 16px;
    
    .step-actions {
      display: flex;
      justify-content: center;
      gap: 20px;
      margin-top: 30px;
    }
    
    .agreement {
      margin-top: 20px;
      text-align: center;
      
      a {
        color: #409eff;
      }
    }
  }
  
  .success-content {
    text-align: center;
    padding: 20px 0;
    
    .success-icon {
      font-size: 64px;
      color: #67c23a;
      margin-bottom: 20px;
    }
    
    p {
      color: #666;
      margin-bottom: 10px;
    }
  }
}
</style>
