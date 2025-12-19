<template>
  <div class="leader-apply-page">
    <div class="page-header">
      <div class="container">
        <h2><span class="icon">👑</span> 团长入驻</h2>
        <p>成为团长，开启社区团购创业之路</p>
      </div>
    </div>
    
    <div class="container">
      <div class="apply-layout">
        <!-- 左侧表单 -->
        <div class="apply-form-section">
          <div class="form-card">
            <el-steps :active="currentStep" align-center class="apply-steps">
              <el-step title="基本信息" />
              <el-step title="资质认证" />
              <el-step title="提交审核" />
            </el-steps>
            
            <!-- 步骤1：基本信息 -->
            <div v-show="currentStep === 0" class="step-content">
              <el-form :model="form" :rules="rules" ref="formRef1" label-width="100px">
                <el-form-item label="姓名" prop="name">
                  <el-input v-model="form.name" placeholder="请输入真实姓名" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="form.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="所在社区" prop="communityName">
                  <el-input v-model="form.communityName" placeholder="请输入社区名称" />
                </el-form-item>
                <el-form-item label="详细地址" prop="address">
                  <el-input v-model="form.address" placeholder="请输入详细地址" />
                </el-form-item>
                <el-form-item label="自提点类型" prop="pickupType">
                  <el-radio-group v-model="form.pickupType">
                    <el-radio :label="1">便利店</el-radio>
                    <el-radio :label="2">快递驿站</el-radio>
                    <el-radio :label="3">社区物业</el-radio>
                    <el-radio :label="4">其他</el-radio>
                  </el-radio-group>
                </el-form-item>
              </el-form>
            </div>
            
            <!-- 步骤2：资质认证 -->
            <div v-show="currentStep === 1" class="step-content">
              <el-form :model="form" :rules="rules" ref="formRef2" label-width="100px">
                <el-form-item label="身份证号" prop="idCard">
                  <el-input v-model="form.idCard" placeholder="请输入身份证号" />
                </el-form-item>
                <el-form-item label="身份证正面">
                  <el-upload
                    class="id-uploader"
                    action="/api/file/upload"
                    :show-file-list="false"
                    :on-success="(res) => handleUpload(res, 'idCardFront')"
                  >
                    <img v-if="form.idCardFront" :src="form.idCardFront" class="id-image" />
                    <div v-else class="upload-placeholder">
                      <span class="icon">📷</span>
                      <span>上传身份证正面</span>
                    </div>
                  </el-upload>
                </el-form-item>
                <el-form-item label="身份证反面">
                  <el-upload
                    class="id-uploader"
                    action="/api/file/upload"
                    :show-file-list="false"
                    :on-success="(res) => handleUpload(res, 'idCardBack')"
                  >
                    <img v-if="form.idCardBack" :src="form.idCardBack" class="id-image" />
                    <div v-else class="upload-placeholder">
                      <span class="icon">📷</span>
                      <span>上传身份证反面</span>
                    </div>
                  </el-upload>
                </el-form-item>
                <el-form-item label="自提点照片">
                  <el-upload
                    class="id-uploader"
                    action="/api/file/upload"
                    :show-file-list="false"
                    :on-success="(res) => handleUpload(res, 'storeImage')"
                  >
                    <img v-if="form.storeImage" :src="form.storeImage" class="id-image" />
                    <div v-else class="upload-placeholder">
                      <span class="icon">🏪</span>
                      <span>上传自提点照片</span>
                    </div>
                  </el-upload>
                </el-form-item>
              </el-form>
            </div>
            
            <!-- 步骤3：提交审核 -->
            <div v-show="currentStep === 2" class="step-content">
              <div class="confirm-info">
                <h4>请确认您的入驻信息</h4>
                <div class="info-list">
                  <div class="info-item">
                    <span class="label">姓名：</span>
                    <span class="value">{{ form.name }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">手机号：</span>
                    <span class="value">{{ form.phone }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">社区：</span>
                    <span class="value">{{ form.communityName }}</span>
                  </div>
                  <div class="info-item">
                    <span class="label">地址：</span>
                    <span class="value">{{ form.address }}</span>
                  </div>
                </div>
                <el-checkbox v-model="agreeTerms" class="agree-checkbox">
                  我已阅读并同意<a href="#">《团长入驻协议》</a>
                </el-checkbox>
              </div>
            </div>
            
            <!-- 操作按钮 -->
            <div class="form-actions">
              <el-button v-if="currentStep > 0" @click="prevStep">上一步</el-button>
              <el-button v-if="currentStep < 2" type="primary" @click="nextStep">下一步</el-button>
              <el-button v-if="currentStep === 2" type="primary" :loading="submitting" @click="handleSubmit">
                提交申请
              </el-button>
            </div>
          </div>
        </div>
        
        <!-- 右侧权益 -->
        <div class="benefits-section">
          <div class="benefits-card">
            <h3>团长权益</h3>
            <div class="benefit-list">
              <div class="benefit-item">
                <span class="icon">💰</span>
                <div class="content">
                  <h4>高额佣金</h4>
                  <p>每笔订单可获得10%-20%佣金</p>
                </div>
              </div>
              <div class="benefit-item">
                <span class="icon">📦</span>
                <div class="content">
                  <h4>零库存经营</h4>
                  <p>无需囤货，平台统一配送</p>
                </div>
              </div>
              <div class="benefit-item">
                <span class="icon">🎓</span>
                <div class="content">
                  <h4>专业培训</h4>
                  <p>免费提供运营培训和指导</p>
                </div>
              </div>
              <div class="benefit-item">
                <span class="icon">🛡️</span>
                <div class="content">
                  <h4>售后保障</h4>
                  <p>平台统一处理售后问题</p>
                </div>
              </div>
            </div>
          </div>
          
          <div class="contact-card">
            <h4>咨询热线</h4>
            <p class="phone">400-888-8888</p>
            <p class="time">工作时间：9:00-18:00</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()
const currentStep = ref(0)
const submitting = ref(false)
const agreeTerms = ref(false)
const formRef1 = ref(null)
const formRef2 = ref(null)

const form = reactive({
  name: '',
  phone: '',
  communityName: '',
  address: '',
  pickupType: 1,
  idCard: '',
  idCardFront: '',
  idCardBack: '',
  storeImage: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  communityName: [{ required: true, message: '请输入社区名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '身份证号格式不正确', trigger: 'blur' }
  ]
}

const handleUpload = (response, field) => {
  if (response.code === 200) {
    form[field] = response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const nextStep = async () => {
  if (currentStep.value === 0) {
    await formRef1.value.validate()
  } else if (currentStep.value === 1) {
    await formRef2.value.validate()
  }
  currentStep.value++
}

const prevStep = () => {
  currentStep.value--
}

const handleSubmit = async () => {
  if (!agreeTerms.value) {
    ElMessage.warning('请先同意团长入驻协议')
    return
  }
  
  submitting.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 1500))
    ElMessage.success('申请提交成功，请等待审核')
    router.push('/')
  } finally {
    submitting.value = false
  }
}
</script>

<style lang="scss" scoped>
$primary-color: #52c41a;

.leader-apply-page {
  background: #f5f5f5;
  min-height: calc(100vh - 64px);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-header {
  background: linear-gradient(135deg, #faad14, #ffc53d);
  padding: 40px 0;
  
  h2 {
    color: #fff;
    font-size: 28px;
    margin-bottom: 10px;
    display: flex;
    align-items: center;
    gap: 10px;
  }
  
  p {
    color: rgba(255, 255, 255, 0.9);
    font-size: 16px;
  }
}

.apply-layout {
  display: flex;
  gap: 24px;
  padding: 24px 0 40px;
}

.apply-form-section {
  flex: 1;
  
  .form-card {
    background: #fff;
    border-radius: 16px;
    padding: 32px;
  }
  
  .apply-steps {
    margin-bottom: 40px;
  }
  
  .step-content {
    min-height: 300px;
  }
  
  .form-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    margin-top: 32px;
    padding-top: 24px;
    border-top: 1px solid #f0f0f0;
    
    .el-button {
      min-width: 120px;
      height: 44px;
    }
  }
}

.id-uploader {
  :deep(.el-upload) {
    border: 2px dashed #dcdfe6;
    border-radius: 8px;
    cursor: pointer;
    overflow: hidden;
    transition: all 0.3s;
    
    &:hover {
      border-color: $primary-color;
    }
  }
  
  .id-image {
    width: 200px;
    height: 130px;
    object-fit: cover;
  }
  
  .upload-placeholder {
    width: 200px;
    height: 130px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 8px;
    color: #999;
    
    .icon {
      font-size: 32px;
    }
    
    span:last-child {
      font-size: 13px;
    }
  }
}

.confirm-info {
  h4 {
    font-size: 18px;
    color: #333;
    margin-bottom: 24px;
  }
  
  .info-list {
    background: #f9f9f9;
    border-radius: 8px;
    padding: 20px;
    margin-bottom: 24px;
  }
  
  .info-item {
    display: flex;
    padding: 10px 0;
    
    .label {
      width: 80px;
      color: #999;
    }
    
    .value {
      flex: 1;
      color: #333;
    }
  }
  
  .agree-checkbox {
    a {
      color: $primary-color;
    }
  }
}

.benefits-section {
  width: 320px;
  flex-shrink: 0;
}

.benefits-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 16px;
  
  h3 {
    font-size: 18px;
    color: #333;
    margin-bottom: 20px;
  }
  
  .benefit-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  
  .benefit-item {
    display: flex;
    gap: 16px;
    
    .icon {
      font-size: 32px;
    }
    
    .content {
      h4 {
        font-size: 15px;
        color: #333;
        margin-bottom: 4px;
      }
      
      p {
        font-size: 13px;
        color: #999;
      }
    }
  }
}

.contact-card {
  background: linear-gradient(135deg, $primary-color, #73d13d);
  border-radius: 16px;
  padding: 24px;
  color: #fff;
  text-align: center;
  
  h4 {
    font-size: 14px;
    margin-bottom: 12px;
    opacity: 0.9;
  }
  
  .phone {
    font-size: 24px;
    font-weight: 700;
    margin-bottom: 8px;
  }
  
  .time {
    font-size: 13px;
    opacity: 0.8;
  }
}
</style>
