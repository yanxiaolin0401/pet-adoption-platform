<template>
  <AdminLayout>
    <div class="admin-posts-page">
      <h1>帖子管理</h1>

      <div class="posts-table" v-loading="loading">
        <el-table :data="posts" stripe style="width: 100%">
          <el-table-column prop="title" label="标题" min-width="200" />
          <el-table-column prop="userName" label="作者" width="120" />
          <el-table-column label="分类" width="120">
            <template #default="{ row }">
              {{ categoryText(row.forumCategory) }}
            </template>
          </el-table-column>
          <el-table-column prop="viewCount" label="浏览" width="80" />
          <el-table-column prop="likeCount" label="点赞" width="80" />
          <el-table-column prop="commentCount" label="评论" width="80" />
          <el-table-column label="创建时间" width="160">
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="100">
            <template #default="{ row }">
              <el-button size="small" type="danger" @click="deletePost(row)">删除</el-button>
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
          @current-change="fetchPosts"
        />
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import AdminLayout from '@/components/admin/AdminLayout.vue'
import * as postApi from '@/api/post'

const loading = ref(false)
const posts = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const totalElements = ref(0)

const categoryText = (category) => {
  const map = { GENERAL: '综合讨论', ADOPTION_EXPERIENCE: '领养经验', PET_CARE: '宠物护理', VOLUNTEER: '志愿者活动' }
  return map[category] || category
}

const formatTime = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

const fetchPosts = async () => {
  loading.value = true
  try {
    const result = await postApi.getPostList({ page: currentPage.value, size: pageSize.value })
    posts.value = result.content || []
    totalElements.value = result.totalElements || 0
  } catch (error) {
    console.error('获取帖子列表失败:', error)
  } finally {
    loading.value = false
  }
}

const deletePost = async (post) => {
  try {
    await ElMessageBox.confirm(`确定要删除帖子"${post.title}"吗？`, '确认删除', { type: 'warning' })
    await postApi.adminDeletePost(post.id)
    ElMessage.success('删除成功')
    fetchPosts()
  } catch (error) {
    if (error !== 'cancel') console.error('删除失败:', error)
  }
}

onMounted(() => fetchPosts())
</script>

<style scoped>
.admin-posts-page { max-width: 1200px; }
.admin-posts-page h1 { color: var(--text-primary); margin-bottom: var(--space-xl); }
.pagination { display: flex; justify-content: center; margin-top: var(--space-lg); }
</style>