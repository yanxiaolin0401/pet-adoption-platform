<template>
  <AdminLayout>
    <div class="admin-pet-edit-page">
      <div class="page-header">
        <el-button @click="goBack" plain>← 返回</el-button>
        <h1>{{ isEdit ? '编辑宠物' : '添加宠物' }}</h1>
      </div>

      <div class="edit-form" v-loading="loading">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
          class="pet-form"
        >
          <el-form-item label="宠物名称" prop="name">
            <el-input v-model="form.name" placeholder="请输入宠物名称" maxlength="50" />
          </el-form-item>

          <el-form-item label="物种" prop="species">
            <el-radio-group v-model="form.species">
              <el-radio value="CAT">猫咪</el-radio>
              <el-radio value="DOG">狗狗</el-radio>
              <el-radio value="OTHER">其他</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="品种" prop="breed">
            <el-input v-model="form.breed" placeholder="请输入品种，如：英国短毛猫" maxlength="50" />
          </el-form-item>

          <el-form-item label="性别" prop="gender">
            <el-radio-group v-model="form.gender">
              <el-radio value="MALE">弟弟</el-radio>
              <el-radio value="FEMALE">妹妹</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="年龄" prop="age">
            <el-input-number v-model="form.age" :min="0" :max="300" placeholder="月龄" />
            <span class="input-hint">（月）</span>
          </el-form-item>

          <el-form-item label="体重" prop="weight">
            <el-input-number v-model="form.weight" :min="0" :max="100" :precision="1" placeholder="体重" />
            <span class="input-hint">（kg）</span>
          </el-form-item>

          <el-form-item label="健康状况" prop="healthStatus">
            <el-select v-model="form.healthStatus" placeholder="请选择健康状况">
              <el-option value="HEALTHY" label="健康" />
              <el-option value="RECOVERING" label="恢复中" />
              <el-option value="CHRONIC" label="慢性病" />
            </el-select>
          </el-form-item>

          <el-form-item label="领养状态" prop="adoptionStatus">
            <el-select v-model="form.adoptionStatus" placeholder="请选择领养状态">
              <el-option value="AVAILABLE" label="可领养" />
              <el-option value="ADOPTED" label="已领养" />
              <el-option value="PENDING" label="审核中" />
            </el-select>
          </el-form-item>

          <el-form-item label="绝育状态">
            <el-switch v-model="form.isSterilized" active-text="已绝育" inactive-text="未绝育" />
          </el-form-item>

          <el-form-item label="疫苗状态">
            <el-switch v-model="form.isVaccinated" active-text="已接种疫苗" inactive-text="未接种" />
          </el-form-item>

          <el-form-item label="性格描述" prop="personality">
            <el-input
              v-model="form.personality"
              type="textarea"
              :rows="3"
              placeholder="请描述宠物的性格特点..."
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="背景故事" prop="backstory">
            <el-input
              v-model="form.backstory"
              type="textarea"
              :rows="4"
              placeholder="请描述宠物的背景故事..."
              maxlength="1000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="封面图片" prop="coverImageUrl">
            <el-upload
              class="cover-uploader"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleCoverSuccess"
              :before-upload="beforeUpload"
              accept="image/*"
            >
              <img v-if="form.coverImageUrl" :src="getImageUrl(form.coverImageUrl)" class="cover-preview" />
              <div v-else class="upload-placeholder">
                <el-icon><Plus /></el-icon>
                <span>上传封面</span>
              </div>
            </el-upload>
          </el-form-item>

          <el-form-item label="更多图片">
            <el-upload
              class="images-uploader"
              :action="uploadUrl"
              :headers="uploadHeaders"
              :file-list="imageFileList"
              list-type="picture-card"
              :on-success="handleImageSuccess"
              :on-remove="handleImageRemove"
              :before-upload="beforeUpload"
              accept="image/*"
              multiple
            >
              <el-icon><Plus /></el-icon>
            </el-upload>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="submitForm">
              {{ isEdit ? '保存修改' : '添加宠物' }}
            </el-button>
            <el-button @click="goBack">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import AdminLayout from '@/components/admin/AdminLayout.vue'
import { auth } from '@/utils/auth'
import { getImageUrl } from '@/utils/image'
import * as petApi from '@/api/pet'

const router = useRouter()
const route = useRoute()

const isEdit = computed(() => !!route.params.id)
const petId = computed(() => route.params.id)

const loading = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = ref({
  name: '',
  species: 'CAT',
  breed: '',
  gender: 'MALE',
  age: 6,
  weight: 3.0,
  healthStatus: 'HEALTHY',
  adoptionStatus: 'AVAILABLE',
  isSterilized: false,
  isVaccinated: false,
  personality: '',
  backstory: '',
  coverImageUrl: '',
  imageUrls: []
})

const imageFileList = ref([])

const rules = {
  name: [{ required: true, message: '请输入宠物名称', trigger: 'blur' }],
  species: [{ required: true, message: '请选择物种', trigger: 'change' }],
  breed: [{ required: true, message: '请输入品种', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  healthStatus: [{ required: true, message: '请选择健康状况', trigger: 'change' }],
  adoptionStatus: [{ required: true, message: '请选择领养状态', trigger: 'change' }],
  coverImageUrl: [{ required: true, message: '请上传封面图片', trigger: 'change' }]
}

const uploadUrl = '/api/upload/image'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${auth.getToken()}`
}))

const fetchPetDetail = async () => {
  if (!isEdit.value) return

  loading.value = true
  try {
    const detail = await petApi.getPetDetail(petId.value)
    form.value = {
      name: detail.name,
      species: detail.species,
      breed: detail.breed,
      gender: detail.gender,
      age: detail.age,
      weight: detail.weight,
      healthStatus: detail.healthStatus,
      adoptionStatus: detail.adoptionStatus,
      isSterilized: detail.isSterilized,
      isVaccinated: detail.isVaccinated,
      personality: detail.personality || '',
      backstory: detail.backstory || '',
      coverImageUrl: detail.coverImageUrl || '',
      imageUrls: detail.imageUrls || []
    }

    if (detail.imageUrls && detail.imageUrls.length > 0) {
      imageFileList.value = detail.imageUrls.map((url, index) => ({
        name: `image-${index}`,
        url
      }))
    }
  } catch (error) {
    ElMessage.error('获取宠物信息失败')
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

const handleCoverSuccess = (response) => {
  if (response.code === 200) {
    form.value.coverImageUrl = response.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(response.message || '上传失败')
  }
}

const handleImageSuccess = (response, file, fileList) => {
  if (response.code === 200) {
    form.value.imageUrls = fileList
      .filter(f => f.status === 'success')
      .map(f => f.response?.data?.url || f.url)
  }
}

const handleImageRemove = (file, fileList) => {
  form.value.imageUrls = fileList
    .filter(f => f.status === 'success')
    .map(f => f.response?.data?.url || f.url)
}

const submitForm = async () => {
  try {
    await formRef.value.validate()
  } catch (error) {
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await petApi.updatePet(petId.value, form.value)
      ElMessage.success('修改成功')
    } else {
      await petApi.createPet(form.value)
      ElMessage.success('添加成功')
    }
    router.push('/admin/pets')
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  fetchPetDetail()
})
</script>

<style scoped>
.admin-pet-edit-page {
  max-width: 800px;
}

.page-header {
  display: flex;
  align-items: center;
  gap: var(--space-lg);
  margin-bottom: var(--space-xl);
}

.page-header h1 {
  color: var(--text-primary);
}

.edit-form {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--space-xl);
  box-shadow: var(--shadow-sm);
}

.pet-form {
  max-width: 600px;
}

.input-hint {
  color: var(--text-tertiary);
  margin-left: var(--space-sm);
}

.cover-uploader :deep(.el-upload) {
  width: 200px;
  height: 150px;
  border: 2px dashed var(--border-color);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.3s;
}

.cover-uploader :deep(.el-upload:hover) {
  border-color: var(--primary-color);
}

.cover-preview {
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
  font-size: 28px;
}
</style>
