<template>
  <div class="create-post-page">
    <div class="container">
      <div class="page-header">
        <h1>发布帖子</h1>
        <el-button @click="$router.back()">返回</el-button>
      </div>

      <el-card>
        <el-form ref="formRef" :model="formData" :rules="rules" label-width="80px">
          <el-form-item label="标题" prop="title">
            <el-input v-model="formData.title" placeholder="请输入帖子标题" maxlength="100" show-word-limit />
          </el-form-item>

          <el-form-item label="摘要" prop="summary">
            <el-input
              v-model="formData.summary"
              type="textarea"
              :rows="2"
              placeholder="请输入帖子摘要（可选）"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="分类" prop="forumCategory">
            <el-select v-model="formData.forumCategory" placeholder="请选择分类">
              <el-option label="综合讨论" value="GENERAL" />
              <el-option label="领养经验" value="ADOPTION_EXPERIENCE" />
              <el-option label="宠物护理" value="PET_CARE" />
              <el-option label="志愿者活动" value="VOLUNTEER" />
            </el-select>
          </el-form-item>

          <el-form-item label="内容" prop="content">
            <el-input
              v-model="formData.content"
              type="textarea"
              :rows="10"
              placeholder="请输入帖子内容"
              maxlength="5000"
              show-word-limit
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" :loading="loading" @click="submitPost">发布</el-button>
            <el-button @click="$router.back()">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as postApi from '@/api/post'

const router = useRouter()
const formRef = ref()
const loading = ref(false)

const formData = ref({
  title: '',
  summary: '',
  content: '',
  forumCategory: 'GENERAL'
})

const rules = {
  title: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' },
    { min: 5, max: 100, message: '标题长度在5-100个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' },
    { min: 10, message: '内容至少10个字符', trigger: 'blur' }
  ]
}

const submitPost = async () => {
  try {
    await formRef.value.validate()
    loading.value = true

    const result = await postApi.createPost(formData.value)
    ElMessage.success('发布成功')
    router.push(`/forum/${result.id}`)
  } catch (error) {
    console.error('发布失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.create-post-page {
  min-height: calc(100vh - 60px);
  background: var(--bg-color);
  padding: var(--space-xl) 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-xl);
}

.page-header h1 {
  color: var(--text-primary);
}
</style>
