<template>
  <div class="forum-page">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">交流论坛</h1>
        <el-button type="primary" @click="showCreateDialog">
          <el-icon><Plus /></el-icon>
          发帖
        </el-button>
      </div>

      <div class="filter-tabs">
        <el-radio-group v-model="currentCategory" @change="fetchPosts">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="GENERAL">综合讨论</el-radio-button>
          <el-radio-button value="ADOPTION_EXPERIENCE">领养经验</el-radio-button>
          <el-radio-button value="PET_CARE">宠物护理</el-radio-button>
          <el-radio-button value="VOLUNTEER">志愿者活动</el-radio-button>
        </el-radio-group>
      </div>

      <div class="posts-list" v-loading="loading">
        <div
          v-for="post in posts"
          :key="post.id"
          class="post-card"
          @click="viewDetail(post.id)"
        >
          <div class="post-header">
            <span class="author">{{ post.userName }}</span>
            <span class="category-tag" :class="`cat-${post.forumCategory}`">
              {{ categoryText(post.forumCategory) }}
            </span>
          </div>
          <h3 class="post-title">{{ post.title }}</h3>
          <p class="post-summary">{{ post.summary }}</p>
          <div class="post-footer">
            <span class="stat"><el-icon><View /></el-icon> {{ post.viewCount }}</span>
            <span class="stat"><el-icon><ChatDotRound /></el-icon> {{ post.commentCount }}</span>
            <span class="stat"><el-icon><Star /></el-icon> {{ post.likeCount }}</span>
            <span class="time">{{ formatDate(post.createdAt) }}</span>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && posts.length === 0" description="暂无帖子" />

      <div class="pagination" v-if="totalPages > 1">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="totalElements"
          layout="prev, pager, next"
          @current-change="fetchPosts"
        />
      </div>
    </div>

    <el-dialog v-model="createVisible" title="发布帖子" width="600px">
      <el-form ref="formRef" :model="createForm" :rules="rules" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="createForm.title" placeholder="请输入帖子标题" maxlength="100" />
        </el-form-item>
        <el-form-item label="分类" prop="forumCategory">
          <el-select v-model="createForm.forumCategory" placeholder="请选择分类">
            <el-option value="GENERAL" label="综合讨论" />
            <el-option value="ADOPTION_EXPERIENCE" label="领养经验" />
            <el-option value="PET_CARE" label="宠物护理" />
            <el-option value="VOLUNTEER" label="志愿者活动" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input
            v-model="createForm.content"
            type="textarea"
            :rows="8"
            placeholder="请输入帖子内容..."
            maxlength="5000"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitPost">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus, View, ChatDotRound, Star } from '@element-plus/icons-vue'
import { auth } from '@/utils/auth'
import * as postApi from '@/api/post'

const router = useRouter()

const loading = ref(false)
const submitting = ref(false)
const posts = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const currentCategory = ref('')

const createVisible = ref(false)
const formRef = ref(null)
const createForm = ref({
  title: '',
  forumCategory: 'GENERAL',
  content: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  forumCategory: [{ required: true, message: '请选择分类', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const categoryText = (category) => {
  const map = {
    GENERAL: '综合讨论',
    ADOPTION_EXPERIENCE: '领养经验',
    PET_CARE: '宠物护理',
    VOLUNTEER: '志愿者活动'
  }
  return map[category] || category
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days === 0) {
    const hours = Math.floor(diff / (1000 * 60 * 60))
    if (hours === 0) {
      const minutes = Math.floor(diff / (1000 * 60))
      return minutes <= 1 ? '刚刚' : `${minutes}分钟前`
    }
    return `${hours}小时前`
  } else if (days < 7) {
    return `${days}天前`
  }
  return date.toLocaleDateString('zh-CN')
}

const fetchPosts = async () => {
  loading.value = true
  try {
    const result = await postApi.getPostList({
      page: currentPage.value,
      size: pageSize.value,
      category: currentCategory.value || undefined
    })
    posts.value = result.content || []
    totalPages.value = result.totalPages || 0
    totalElements.value = result.totalElements || 0
  } catch (error) {
    console.error('获取帖子列表失败:', error)
  } finally {
    loading.value = false
  }
}

const showCreateDialog = () => {
  if (!auth.isLogin()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  createForm.value = { title: '', forumCategory: 'GENERAL', content: '' }
  createVisible.value = true
}

const submitPost = async () => {
  try {
    await formRef.value.validate()
  } catch (error) {
    return
  }

  submitting.value = true
  try {
    await postApi.createPost(createForm.value)
    ElMessage.success('发布成功')
    createVisible.value = false
    currentPage.value = 1
    fetchPosts()
  } catch (error) {
    console.error('发布失败:', error)
  } finally {
    submitting.value = false
  }
}

const viewDetail = (id) => {
  router.push(`/forum/${id}`)
}

onMounted(() => {
  fetchPosts()
})
</script>

<style scoped>
.forum-page {
  padding: var(--space-lg) 0;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-xl);
}

.page-title {
  color: var(--primary-color);
}

.filter-tabs {
  margin-bottom: var(--space-xl);
}

.posts-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.post-card {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: all 0.3s;
}

.post-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-sm);
}

.author {
  color: var(--text-secondary);
  font-size: 14px;
}

.category-tag {
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-size: 12px;
}

.cat-GENERAL { background: #E3F2FD; color: #1976D2; }
.cat-ADOPTION_EXPERIENCE { background: #E8F5E9; color: #388E3C; }
.cat-PET_CARE { background: #FFF3E0; color: #F57C00; }
.cat-VOLUNTEER { background: #FCE4EC; color: #C2185B; }

.post-title {
  color: var(--text-primary);
  font-size: 18px;
  margin-bottom: var(--space-sm);
}

.post-summary {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: var(--space-md);
}

.post-footer {
  display: flex;
  gap: var(--space-lg);
  color: var(--text-tertiary);
  font-size: 13px;
}

.stat {
  display: flex;
  align-items: center;
  gap: 4px;
}

.time {
  margin-left: auto;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--space-xl);
}
</style>