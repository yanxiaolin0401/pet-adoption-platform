<template>
  <div class="article-detail-page" v-loading="loading">
    <div class="container" v-if="article">
      <div class="article-header">
        <el-button class="btn-back" @click="goBack" plain>← 返回列表</el-button>
        <span class="article-type" :class="`type-${article.articleType}`">
          {{ typeText(article.articleType) }}
        </span>
      </div>

      <article class="article-content">
        <h1 class="article-title">{{ article.title }}</h1>

        <div class="article-meta">
          <span class="author">作者：{{ article.authorName }}</span>
          <span class="date">{{ formatDate(article.createdAt) }}</span>
          <span class="views">阅读 {{ article.viewCount }}</span>
        </div>

        <div class="article-cover" v-if="article.coverImageUrl">
          <img :src="article.coverImageUrl" :alt="article.title" />
        </div>

        <div class="article-body" v-html="formattedContent"></div>

        <!-- 志愿活动报名区域 -->
        <div v-if="article.articleType === 'VOLUNTEER'" class="volunteer-section">
          <div class="volunteer-info">
            <span class="registration-count">已有 {{ registrationCount }} 人报名</span>
          </div>
          <el-button
            v-if="!isRegistered"
            type="primary"
            size="large"
            @click="showRegisterDialog"
          >
            立即报名
          </el-button>
          <el-button
            v-else
            type="success"
            size="large"
            disabled
          >
            已报名
          </el-button>
        </div>
      </article>

      <div class="related-section" v-if="relatedArticles.length > 0">
        <h3>相关推荐</h3>
        <div class="related-list">
          <div
            v-for="item in relatedArticles"
            :key="item.id"
            class="related-item"
            @click="viewRelated(item.id)"
          >
            <img :src="item.coverImageUrl || '/placeholder-article.jpg'" :alt="item.title" />
            <div class="related-info">
              <h4>{{ item.title }}</h4>
              <span>{{ formatDate(item.createdAt) }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 报名弹窗 -->
    <el-dialog v-model="registerDialogVisible" title="志愿活动报名" width="400px">
      <el-form :model="registerForm" label-width="80px">
        <el-form-item label="联系电话" required>
          <el-input v-model="registerForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="registerForm.remark" type="textarea" :rows="3" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRegistration" :loading="registering">确认报名</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { auth } from '@/utils/auth'
import * as articleApi from '@/api/article'
import * as volunteerApi from '@/api/volunteer'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const article = ref(null)
const relatedArticles = ref([])
const isRegistered = ref(false)
const registrationCount = ref(0)
const registerDialogVisible = ref(false)
const registering = ref(false)
const registerForm = ref({
  contactPhone: '',
  remark: ''
})

const articleId = computed(() => route.params.id)

const typeText = (type) => {
  const map = { NEWS: '救助新闻', KNOWLEDGE: '养宠知识', VOLUNTEER: '志愿者活动' }
  return map[type] || type
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

const formattedContent = computed(() => {
  if (!article.value?.content) return ''
  const content = article.value.content
  if (/<[a-z][\s\S]*>/i.test(content)) {
    return content
  }
  return content.replace(/\n/g, '<br>')
})

const fetchArticle = async () => {
  loading.value = true
  try {
    article.value = await articleApi.getArticleById(articleId.value)
    fetchRelatedArticles()
    // 如果是志愿活动，检查报名状态
    if (article.value.articleType === 'VOLUNTEER') {
      checkRegistrationStatus()
    }
  } catch (error) {
    ElMessage.error('获取文章详情失败')
    router.back()
  } finally {
    loading.value = false
  }
}

const fetchRelatedArticles = async () => {
  try {
    const result = await articleApi.getHotArticles(4)
    relatedArticles.value = result.filter(a => a.id !== articleId.value).slice(0, 3)
  } catch (error) {
    console.error('获取相关文章失败:', error)
  }
}

const checkRegistrationStatus = async () => {
  if (!auth.isLogin()) return
  try {
    const result = await volunteerApi.checkRegistration(articleId.value)
    isRegistered.value = result.isRegistered
    registrationCount.value = result.registrationCount
  } catch (error) {
    console.error('检查报名状态失败:', error)
  }
}

const showRegisterDialog = () => {
  if (!auth.isLogin()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  registerDialogVisible.value = true
}

const submitRegistration = async () => {
  if (!registerForm.value.contactPhone.trim()) {
    ElMessage.warning('请输入联系电话')
    return
  }

  registering.value = true
  try {
    await volunteerApi.registerVolunteer({
      articleId: articleId.value,
      contactPhone: registerForm.value.contactPhone,
      remark: registerForm.value.remark
    })
    ElMessage.success('报名成功！')
    registerDialogVisible.value = false
    isRegistered.value = true
    registrationCount.value++
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '报名失败')
  } finally {
    registering.value = false
  }
}

const goBack = () => {
  router.push('/articles')
}

const viewRelated = (id) => {
  router.push(`/articles/${id}`)
}

// 监听路由变化，重新加载文章
watch(articleId, () => {
  if (articleId.value) {
    fetchArticle()
  }
})

onMounted(() => {
  fetchArticle()
})
</script>

<style scoped>
.article-detail-page { padding: var(--space-lg) 0; min-height: 100vh; }
.article-header { display: flex; align-items: center; gap: var(--space-md); margin-bottom: var(--space-xl); }
.btn-back { color: var(--text-secondary); }
.article-type { padding: var(--space-xs) var(--space-md); border-radius: var(--radius-full); font-size: 13px; font-weight: 500; }
.type-NEWS { background: #E3F2FD; color: #1976D2; }
.type-KNOWLEDGE { background: #E8F5E9; color: #388E3C; }
.type-VOLUNTEER { background: #FFF3E0; color: #F57C00; }
.article-content { background: white; border-radius: var(--radius-lg); padding: var(--space-xl); box-shadow: var(--shadow-sm); }
.article-title { font-size: 28px; color: var(--text-primary); margin-bottom: var(--space-lg); line-height: 1.4; }
.article-meta { display: flex; gap: var(--space-lg); color: var(--text-tertiary); font-size: 14px; margin-bottom: var(--space-xl); padding-bottom: var(--space-lg); border-bottom: 1px solid var(--border-light); }
.article-cover { margin-bottom: var(--space-xl); border-radius: var(--radius-md); overflow: hidden; }
.article-cover img { width: 100%; max-height: 400px; object-fit: cover; }
.article-body { font-size: 16px; line-height: 1.8; color: var(--text-primary); }
.article-body :deep(h1), .article-body :deep(h2), .article-body :deep(h3) { margin: 1.5em 0 0.8em; color: var(--text-primary); }
.article-body :deep(h3) { font-size: 18px; border-bottom: 1px solid var(--border-light); padding-bottom: 0.5em; }
.article-body :deep(p) { margin: 1em 0; line-height: 1.8; }
.article-body :deep(ul), .article-body :deep(ol) { margin: 1em 0; padding-left: 2em; }
.article-body :deep(li) { margin: 0.5em 0; line-height: 1.6; }
.article-body :deep(blockquote) { margin: 1em 0; padding: 0.5em 1em; border-left: 4px solid var(--primary-color); background: var(--bg-color); color: var(--text-secondary); }
.article-body :deep(code) { background: var(--bg-color); padding: 2px 6px; border-radius: 4px; font-family: monospace; }
.article-body :deep(pre) { background: var(--bg-color); padding: 1em; border-radius: var(--radius-md); overflow-x: auto; }
.article-body :deep(img) { max-width: 100%; border-radius: var(--radius-md); margin: 1em 0; }
.article-body :deep(a) { color: var(--primary-color); text-decoration: none; }
.article-body :deep(a:hover) { text-decoration: underline; }

/* 志愿活动报名区域 */
.volunteer-section { margin-top: var(--space-xl); padding: var(--space-xl); background: linear-gradient(135deg, #FFF3E0 0%, #FFE0B2 100%); border-radius: var(--radius-lg); text-align: center; }
.volunteer-info { margin-bottom: var(--space-md); }
.registration-count { color: #E65100; font-weight: 500; }

.related-section { margin-top: var(--space-2xl); }
.related-section h3 { color: var(--text-primary); margin-bottom: var(--space-lg); }
.related-list { display: grid; grid-template-columns: repeat(auto-fill, minmax(250px, 1fr)); gap: var(--space-md); }
.related-item { display: flex; gap: var(--space-md); padding: var(--space-md); background: white; border-radius: var(--radius-md); box-shadow: var(--shadow-sm); cursor: pointer; transition: all 0.3s; }
.related-item:hover { box-shadow: var(--shadow-md); }
.related-item img { width: 80px; height: 60px; object-fit: cover; border-radius: var(--radius-sm); }
.related-info h4 { font-size: 14px; color: var(--text-primary); margin-bottom: var(--space-xs); display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.related-info span { font-size: 12px; color: var(--text-tertiary); }
</style>
