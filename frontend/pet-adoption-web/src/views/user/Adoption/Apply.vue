<template>
  <div class="apply-page">
    <div class="container">
      <h1 class="page-title">申请领养</h1>

      <div v-if="pet" class="apply-card">
        <div class="pet-summary">
          <img :src="pet.coverImageUrl" :alt="pet.name" class="pet-image" />
          <div class="pet-info">
            <h2>{{ pet.name }}</h2>
            <p class="pet-breed">{{ pet.breed || '未知品种' }}</p>
            <span class="status-tag" :class="`status-${pet.adoptionStatus}`">{{ statusText }}</span>
          </div>
        </div>

        <el-steps :active="currentStep" finish-status="success" simple class="steps">
          <el-step title="基本信息" />
          <el-step title="住房与领取" />
          <el-step title="身份验证" />
          <el-step title="确认提交" />
        </el-steps>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="apply-form">
          <div v-show="currentStep === 0" class="step-content">
            <el-form-item label="申请理由" prop="applicationReason">
              <el-input
                v-model="form.applicationReason"
                type="textarea"
                :rows="6"
                placeholder="请描述您的领养动机和养护计划"
                maxlength="500"
                show-word-limit
              />
            </el-form-item>
          </div>

          <div v-show="currentStep === 1" class="step-content">
            <el-form-item label="住房类型" prop="housingType">
              <el-radio-group v-model="form.housingType">
                <el-radio label="OWNED">自有住房</el-radio>
                <el-radio label="RENTED">租房</el-radio>
                <el-radio label="OTHER">其他</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="住房说明" prop="housingDescription">
              <el-input
                v-model="form.housingDescription"
                type="textarea"
                :rows="4"
                placeholder="选填，描述您的居住环境"
                maxlength="300"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="领取方式" prop="deliveryMethod">
              <el-radio-group v-model="form.deliveryMethod">
                <el-radio label="SELF_PICKUP">自取</el-radio>
                <el-radio label="EXPRESS">快递配送</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item v-if="form.deliveryMethod === 'EXPRESS'" label="收货地址" prop="deliveryAddress">
              <el-input
                v-model="form.deliveryAddress"
                type="textarea"
                :rows="3"
                placeholder="请输入详细收货地址"
                maxlength="200"
                show-word-limit
              />
            </el-form-item>
          </div>

          <div v-show="currentStep === 2" class="step-content">
            <p class="upload-tip">请上传身份证正反面照片用于身份验证</p>
            <div class="upload-group">
              <el-form-item label="身份证正面" prop="idCardFrontUrl">
                <el-upload
                  class="id-card-uploader"
                  :action="uploadUrl"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :on-success="(res) => handleUploadSuccess(res, 'front')"
                  :before-upload="beforeUpload"
                  accept="image/*"
                >
                  <img v-if="form.idCardFrontUrl" :src="form.idCardFrontUrl" class="id-card-preview" />
                  <div v-else class="upload-placeholder">
                    <el-icon><Plus /></el-icon>
                    <span>上传正面</span>
                  </div>
                </el-upload>
              </el-form-item>

              <el-form-item label="身份证反面" prop="idCardBackUrl">
                <el-upload
                  class="id-card-uploader"
                  :action="uploadUrl"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :on-success="(res) => handleUploadSuccess(res, 'back')"
                  :before-upload="beforeUpload"
                  accept="image/*"
                >
                  <img v-if="form.idCardBackUrl" :src="form.idCardBackUrl" class="id-card-preview" />
                  <div v-else class="upload-placeholder">
                    <el-icon><Plus /></el-icon>
                    <span>上传反面</span>
                  </div>
                </el-upload>
              </el-form-item>
            </div>
          </div>

          <div v-show="currentStep === 3" class="step-content">
            <div class="confirm-info">
              <h3>请确认您的申请信息</h3>

              <div class="info-item">
                <span class="label">申请理由：</span>
                <span class="value">{{ form.applicationReason }}</span>
              </div>
              <div class="info-item">
                <span class="label">住房类型：</span>
                <span class="value">{{ housingTypeText }}</span>
              </div>
              <div v-if="form.housingDescription" class="info-item">
                <span class="label">住房说明：</span>
                <span class="value">{{ form.housingDescription }}</span>
              </div>
              <div class="info-item">
                <span class="label">领取方式：</span>
                <span class="value">{{ deliveryMethodText }}</span>
              </div>
              <div v-if="form.deliveryMethod === 'EXPRESS'" class="info-item">
                <span class="label">收货地址：</span>
                <span class="value">{{ form.deliveryAddress }}</span>
              </div>
              <div class="info-item">
                <span class="label">身份证照片：</span>
                <span class="value">已上传</span>
              </div>

              <el-checkbox v-model="agreement" class="agreement">
                我已阅读并同意<a href="/agreement.html" target="_blank" class="agreement-link">《领养协议》</a>
              </el-checkbox>
            </div>
          </div>
        </el-form>

        <div class="actions">
          <el-button v-if="currentStep > 0" @click="prevStep">上一步</el-button>
          <el-button v-if="currentStep < 3" type="primary" @click="nextStep">下一步</el-button>
          <el-button
            v-if="currentStep === 3"
            type="primary"
            :loading="submitting"
            :disabled="!agreement"
            @click="submitApply"
          >
            提交申请
          </el-button>
          <el-button @click="goBack">取消</el-button>
        </div>
      </div>

      <el-empty v-else-if="!loading" description="宠物不存在或暂时不可领养" />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { auth } from '@/utils/auth'
import * as petApi from '@/api/pet'
import * as adoptionApi from '@/api/adoption'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const submitting = ref(false)
const pet = ref(null)
const petId = ref(route.params.petId)
const currentStep = ref(0)
const formRef = ref(null)
const agreement = ref(false)

const form = ref({
  petId: null,
  applicationReason: '',
  housingType: 'OWNED',
  housingDescription: '',
  idCardFrontUrl: '',
  idCardBackUrl: '',
  deliveryMethod: 'SELF_PICKUP',
  deliveryAddress: ''
})

const validateDeliveryAddress = (_rule, value, callback) => {
  if (form.value.deliveryMethod === 'EXPRESS' && !value?.trim()) {
    callback(new Error('快递配送需要填写收货地址'))
    return
  }
  callback()
}

const rules = {
  applicationReason: [
    { required: true, message: '请输入申请理由', trigger: 'blur' },
    { min: 20, message: '申请理由至少20个字符', trigger: 'blur' }
  ],
  housingType: [{ required: true, message: '请选择住房类型', trigger: 'change' }],
  deliveryMethod: [{ required: true, message: '请选择领取方式', trigger: 'change' }],
  deliveryAddress: [{ validator: validateDeliveryAddress, trigger: 'blur' }],
  idCardFrontUrl: [{ required: true, message: '请上传身份证正面', trigger: 'change' }],
  idCardBackUrl: [{ required: true, message: '请上传身份证反面', trigger: 'change' }]
}

const uploadUrl = '/api/upload/image'
const uploadHeaders = computed(() => ({ Authorization: `Bearer ${auth.getToken()}` }))

const statusText = computed(() => {
  if (!pet.value) return ''
  const map = { AVAILABLE: '可领养', ADOPTED: '已领养', PENDING: '审核中' }
  return map[pet.value.adoptionStatus] || pet.value.adoptionStatus
})

const housingTypeText = computed(() => {
  const map = { OWNED: '自有住房', RENTED: '租房', OTHER: '其他' }
  return map[form.value.housingType] || form.value.housingType
})

const deliveryMethodText = computed(() => {
  const map = { SELF_PICKUP: '自取', EXPRESS: '快递配送' }
  return map[form.value.deliveryMethod] || form.value.deliveryMethod
})

const fetchPetDetail = async () => {
  loading.value = true
  try {
    const detail = await petApi.getPetDetail(petId.value)
    if (detail.adoptionStatus !== 'AVAILABLE') {
      ElMessage.warning('该宠物暂不可领养')
      router.back()
      return
    }

    pet.value = detail
    form.value.petId = detail.id

    const checkResult = await adoptionApi.checkApplication(petId.value)
    if (checkResult.hasPendingOrApproved) {
      ElMessage.warning('您已有该宠物的待审核/已通过申请')
      router.push('/adoptions/my')
    }
  } catch (error) {
    ElMessage.error('获取宠物详情失败')
    router.back()
  } finally {
    loading.value = false
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isImage) {
    ElMessage.error('只能上传图片文件')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过10MB')
    return false
  }
  return true
}

const handleUploadSuccess = (response, side) => {
  if (response.code !== 200) {
    ElMessage.error(response.message || '上传失败')
    return
  }
  if (side === 'front') {
    form.value.idCardFrontUrl = response.data.url
  } else {
    form.value.idCardBackUrl = response.data.url
  }
  ElMessage.success('上传成功')
}

const nextStep = async () => {
  const fieldsByStep = [
    ['applicationReason'],
    ['housingType', 'deliveryMethod', 'deliveryAddress'],
    ['idCardFrontUrl', 'idCardBackUrl']
  ]
  const fields = fieldsByStep[currentStep.value]
  try {
    await formRef.value.validateField(fields)
    currentStep.value += 1
  } catch (e) {
    // validation failed
  }
}

const prevStep = () => {
  currentStep.value -= 1
}

const submitApply = async () => {
  if (!agreement.value) {
    ElMessage.warning('请确认同意领养协议后再提交')
    return
  }
  submitting.value = true
  try {
    await adoptionApi.applyAdoption(form.value)
    ElMessage.success('申请提交成功')
    router.push('/adoptions/my')
  } finally {
    submitting.value = false
  }
}

const goBack = () => router.back()

onMounted(() => {
  if (!auth.isLogin()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  fetchPetDetail()
})
</script>

<style scoped>
.apply-page {
  padding: var(--space-lg) 0;
  min-height: 100vh;
}
.page-title {
  color: var(--primary-color);
  margin-bottom: var(--space-xl);
}
.apply-card {
  background: #fff;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
  padding: var(--space-xl);
}
.pet-summary {
  display: flex;
  gap: var(--space-lg);
  padding: var(--space-lg);
  background: var(--bg-color);
  border-radius: var(--radius-md);
  margin-bottom: var(--space-xl);
}
.pet-image {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: var(--radius-md);
}
.pet-breed {
  color: var(--text-secondary);
  margin-bottom: var(--space-sm);
}
.status-tag {
  padding: var(--space-xs) var(--space-md);
  border-radius: var(--radius-full);
  font-size: 13px;
  font-weight: 500;
}
.status-AVAILABLE {
  background: #52c41a;
  color: #fff;
}
.steps {
  margin-bottom: var(--space-xl);
}
.step-content {
  min-height: 300px;
  padding: var(--space-lg) 0;
}
.upload-tip {
  color: var(--text-secondary);
  margin-bottom: var(--space-lg);
}
.upload-group {
  display: flex;
  gap: var(--space-xl);
  flex-wrap: wrap;
}
.id-card-uploader {
  width: 280px;
  height: 180px;
}
.id-card-uploader :deep(.el-upload) {
  width: 100%;
  height: 100%;
  border: 2px dashed var(--border-color);
  border-radius: var(--radius-md);
  cursor: pointer;
}
.id-card-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: var(--radius-md);
}
.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--text-tertiary);
  gap: var(--space-sm);
}
.upload-placeholder .el-icon {
  font-size: 32px;
}
.confirm-info {
  padding: var(--space-lg);
  background: var(--bg-color);
  border-radius: var(--radius-md);
}
.info-item {
  display: flex;
  margin-bottom: var(--space-md);
  line-height: 1.6;
}
.info-item .label {
  width: 110px;
  flex-shrink: 0;
  color: var(--text-secondary);
}
.agreement-link {
  color: var(--primary-color);
  text-decoration: none;
}
.agreement-link:hover {
  text-decoration: underline;
}
.actions {
  display: flex;
  justify-content: center;
  gap: var(--space-md);
  padding-top: var(--space-xl);
  border-top: 1px solid var(--border-light);
}
</style>