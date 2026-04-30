<template>
  <AdminLayout>
    <div class="admin-article-edit-page">
      <div class="page-header">
        <el-button @click="goBack" plain>← 返回</el-button>
        <h1>{{ isEdit ? '编辑资讯' : '发布资讯' }}</h1>
      </div>

      <div class="edit-form" v-loading="loading">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="100px"
          class="article-form"
        >
          <el-form-item label="标题" prop="title">
            <el-input v-model="form.title" placeholder="请输入资讯标题" maxlength="100" show-word-limit />
          </el-form-item>

          <el-form-item label="类型" prop="articleType">
            <el-radio-group v-model="form.articleType">
              <el-radio value="NEWS">救助新闻</el-radio>
              <el-radio value="KNOWLEDGE">养宠知识</el-radio>
              <el-radio value="VOLUNTEER">志愿者活动</el-radio>
            </el-radio-group>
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
              <img v-if="form.coverImageUrl" :src="form.coverImageUrl" class="cover-preview" />
              <div v-else class="upload-placeholder">
                <el-icon><Plus /></el-icon>
                <span>上传封面</span>
              </div>
            </el-upload>
          </el-form-item>

          <el-form-item label="摘要" prop="summary">
            <el-input
              v-model="form.summary"
              type="textarea"
              :rows="3"
              placeholder="请输入资讯摘要..."
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="内容" prop="content">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="10"
              placeholder="请输入资讯内容..."
              maxlength="5000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="submitting" @click="submitForm">
              {{ isEdit ? '保存修改' : '保存草稿' }}
            </el-button>
            <el-button
              v-if="!isEdit || form.status === 'DRAFT'"
              type="success"
              :loading="publishing"
              @click="publishForm"
            >
              直接发布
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
import * as articleApi from '@/api/article'

const router = useRouter()
const route = useRoute()

const isEdit = computed(() => !!route.params.id)
const articleId = computed(() => route.params.id)

const loading = ref(false)
const submitting = ref(false)
const publishing = ref(false)
const formRef = ref(null)

const form = ref({
  title: '',
  articleType: 'NEWS',
  coverImageUrl: '',
  summary: '',
  content: '',
  status: 'DRAFT'
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  articleType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const uploadUrl = '/api/upload/image'
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${auth.getToken()}`
}))

const fetchArticle = async () => {
  if (!isEdit.value) return

  loading.value = true
  try {
    const detail = await articleApi.getAdminArticleById(articleId.value)
    form.value = {
      title: detail.title,
      articleType: detail.articleType,
      coverImageUrl: detail.coverImageUrl || '',
      summary: detail.summary || '',
      content: detail.content,
      status: detail.status
    }
  } catch (error) {
    ElMessage.error('获取资讯详情失败')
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

const submitForm = async () => {
  try {
    await formRef.value.validate()
  } catch (error) {
    return
  }

  submitting.value = true
  try {
    if (isEdit.value) {
      await articleApi.updateArticle(articleId.value, form.value)
      ElMessage.success('修改成功')
    } else {
      await articleApi.createArticle(form.value)
      ElMessage.success('保存成功')
    }
    router.push('/admin/articles')
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

const publishForm = async () => {
  try {
    await formRef.value.validate()
  } catch (error) {
    return
  }

  publishing.value = true
  try {
    let id = articleId.value
    if (!isEdit.value) {
      const result = await articleApi.createArticle(form.value)
      id = result.id
    } else {
      await articleApi.updateArticle(articleId.value, form.value)
    }
    await articleApi.publishArticle(id)
    ElMessage.success('发布成功')
    router.push('/admin/articles')
  } catch (error) {
    console.error('发布失败:', error)
  } finally {
    publishing.value = false
  }
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  fetchArticle()
})
</script>

<style scoped>
.admin-article-edit-page {
  max-width: 900px;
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

.article-form {
  max-width: 700px;
}

.cover-uploader :deep(.el-upload) {
  width: 300px;
  height: 200px;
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