<template>
  <AdminLayout>
    <div class="admin-articles-page">
      <div class="page-header">
        <h1>资讯管理</h1>
        <router-link to="/admin/articles/add">
          <el-button type="primary">
            <el-icon><Plus /></el-icon>
            发布资讯
          </el-button>
        </router-link>
      </div>

      <div class="articles-table" v-loading="loading">
        <el-table :data="articles" stripe style="width: 100%">
          <el-table-column label="资讯" width="300">
            <template #default="{ row }">
              <div class="article-cell">
                <img :src="row.coverImageUrl" :alt="row.title" class="article-thumb" />
                <div>
                  <p class="article-title">{{ row.title }}</p>
                  <span class="article-type" :class="`type-${row.articleType}`">
                    {{ typeText(row.articleType) }}
                  </span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="authorName" label="作者" width="120" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'PUBLISHED' ? 'success' : 'info'" size="small">
                {{ row.status === 'PUBLISHED' ? '已发布' : '草稿' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="viewCount" label="浏览量" width="80" />
          <el-table-column label="创建时间" width="160">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="200">
            <template #default="{ row }">
              <el-button size="small" @click="editArticle(row)">编辑</el-button>
              <el-button
                size="small"
                :type="row.status === 'PUBLISHED' ? 'warning' : 'success'"
                @click="togglePublish(row)"
              >
                {{ row.status === 'PUBLISHED' ? '撤回' : '发布' }}
              </el-button>
              <el-button size="small" type="danger" @click="deleteArticle(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          :page-size="pageSize"
          :total="totalElements"
          layout="total, prev, pager, next"
          @current-change="fetchArticles"
        />
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import AdminLayout from '@/components/admin/AdminLayout.vue'
import * as articleApi from '@/api/article'

const router = useRouter()

const loading = ref(false)
const articles = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const totalElements = ref(0)

const typeText = (type) => {
  const map = { NEWS: '救助新闻', KNOWLEDGE: '养宠知识', VOLUNTEER: '志愿者活动' }
  return map[type] || type
}

const formatTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

const fetchArticles = async () => {
  loading.value = true
  try {
    const result = await articleApi.getAllArticles({
      page: currentPage.value,
      size: pageSize.value
    })
    articles.value = result.content || []
    totalElements.value = result.totalElements || 0
  } catch (error) {
    console.error('获取资讯列表失败:', error)
  } finally {
    loading.value = false
  }
}

const editArticle = (article) => {
  router.push(`/admin/articles/edit/${article.id}`)
}

const togglePublish = async (article) => {
  try {
    if (article.status === 'PUBLISHED') {
      await articleApi.unpublishArticle(article.id)
      ElMessage.success('已撤回发布')
    } else {
      await articleApi.publishArticle(article.id)
      ElMessage.success('发布成功')
    }
    fetchArticles()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const deleteArticle = async (article) => {
  try {
    await ElMessageBox.confirm(`确定要删除资讯"${article.title}"吗？`, '确认删除', {
      type: 'warning'
    })
    await articleApi.deleteArticle(article.id)
    ElMessage.success('删除成功')
    fetchArticles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  fetchArticles()
})
</script>

<style scoped>
.admin-articles-page {
  max-width: 1400px;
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

.article-cell {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.article-thumb {
  width: 60px;
  height: 40px;
  object-fit: cover;
  border-radius: var(--radius-sm);
}

.article-title {
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: var(--space-xs);
}

.article-type {
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-size: 12px;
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

.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--space-lg);
}
</style>