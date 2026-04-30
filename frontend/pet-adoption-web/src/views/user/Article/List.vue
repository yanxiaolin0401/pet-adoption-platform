<template>
  <div class="article-list-page">
    <div class="container">
      <h1 class="page-title">公益资讯</h1>

      <div class="filter-tabs">
        <el-radio-group v-model="currentType" @change="fetchArticles">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="NEWS">救助新闻</el-radio-button>
          <el-radio-button value="KNOWLEDGE">养宠知识</el-radio-button>
          <el-radio-button value="VOLUNTEER">志愿者活动</el-radio-button>
        </el-radio-group>
      </div>

      <div class="articles-grid" v-loading="loading">
        <div
          v-for="article in articles"
          :key="article.id"
          class="article-card"
          @click="viewDetail(article.id)"
        >
          <div class="article-cover">
            <img :src="article.coverImageUrl || '/placeholder-article.jpg'" :alt="article.title" />
            <span class="article-type" :class="`type-${article.articleType}`">
              {{ typeText(article.articleType) }}
            </span>
          </div>
          <div class="article-content">
            <h3 class="article-title">{{ article.title }}</h3>
            <p class="article-summary">{{ article.summary || article.content?.slice(0, 100) }}</p>
            <div class="article-meta">
              <span class="author">{{ article.authorName }}</span>
              <span class="date">{{ formatDate(article.createdAt) }}</span>
              <span class="views">👁 {{ article.viewCount }}</span>
            </div>
          </div>
        </div>
      </div>

      <el-empty v-if="!loading && articles.length === 0" description="暂无资讯" />

      <div class="pagination" v-if="totalPages > 1">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="totalElements"
          layout="prev, pager, next"
          @current-change="fetchArticles"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import * as articleApi from '@/api/article'

const router = useRouter()

const loading = ref(false)
const articles = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const totalPages = ref(0)
const totalElements = ref(0)
const currentType = ref('')

const typeText = (type) => {
  const map = { NEWS: '救助新闻', KNOWLEDGE: '养宠知识', VOLUNTEER: '志愿者活动' }
  return map[type] || type
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleDateString('zh-CN')
}

const fetchArticles = async () => {
  loading.value = true
  try {
    const result = await articleApi.getArticleList({
      page: currentPage.value,
      size: pageSize.value,
      type: currentType.value || undefined
    })
    articles.value = result.content || []
    totalPages.value = result.totalPages || 0
    totalElements.value = result.totalElements || 0
  } catch (error) {
    console.error('获取资讯列表失败:', error)
  } finally {
    loading.value = false
  }
}

const viewDetail = (id) => {
  router.push(`/articles/${id}`)
}

onMounted(() => {
  fetchArticles()
})
</script>

<style scoped>
.article-list-page {
  padding: var(--space-lg) 0;
  min-height: 100vh;
}

.page-title {
  color: var(--primary-color);
  margin-bottom: var(--space-xl);
}

.filter-tabs {
  margin-bottom: var(--space-xl);
}

.articles-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: var(--space-lg);
}

.article-card {
  background: white;
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: all 0.3s;
}

.article-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-4px);
}

.article-cover {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.article-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.article-card:hover .article-cover img {
  transform: scale(1.05);
}

.article-type {
  position: absolute;
  top: var(--space-sm);
  left: var(--space-sm);
  padding: var(--space-xs) var(--space-sm);
  border-radius: var(--radius-sm);
  font-size: 12px;
  font-weight: 500;
}

.type-NEWS {
  background: #E3F2FD;
  color: #1976D2;
}

.type-KNOWLEDGE {
  background: #E8F5E9;
  color: #388E3C;
}

.type-VOLUNTEER {
  background: #FFF3E0;
  color: #F57C00;
}

.article-content {
  padding: var(--space-md);
}

.article-title {
  font-size: 16px;
  color: var(--text-primary);
  margin-bottom: var(--space-sm);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-summary {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: var(--space-sm);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.article-meta {
  display: flex;
  gap: var(--space-md);
  font-size: 12px;
  color: var(--text-tertiary);
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--space-xl);
}
</style>
