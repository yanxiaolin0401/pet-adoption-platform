<template>
  <div class="my-posts-page">
    <div class="container">
      <div class="profile-layout">
        <!-- 左侧菜单 -->
        <aside class="profile-sidebar">
          <div class="user-card">
            <el-avatar :size="80" :src="userInfo.avatarUrl">
              {{ userInfo.nickname?.charAt(0) || '用' }}
            </el-avatar>
            <h3>{{ userInfo.nickname || '用户' }}</h3>
            <p class="user-role">{{ userInfo.role === 'ADMIN' ? '管理员' : '普通用户' }}</p>
          </div>
          <el-menu :default-active="activeMenu" router>
            <el-menu-item index="/profile"><el-icon><User /></el-icon><span>个人信息</span></el-menu-item>
            <el-menu-item index="/adoptions/my"><el-icon><Document /></el-icon><span>我的领养</span></el-menu-item>
            <el-menu-item index="/profile/favorites"><el-icon><Star /></el-icon><span>我的收藏</span></el-menu-item>
            <el-menu-item index="/profile/posts"><el-icon><EditPen /></el-icon><span>我的帖子</span></el-menu-item>
            <el-menu-item index="/profile/preference"><el-icon><Setting /></el-icon><span>领养偏好</span></el-menu-item>
            <el-menu-item index="/messages"><el-icon><ChatDotRound /></el-icon><span>私信</span></el-menu-item>
            <el-menu-item index="/notifications"><el-icon><Bell /></el-icon><span>消息通知</span></el-menu-item>
            <el-menu-item index="/consultation"><el-icon><ChatLineRound /></el-icon><span>在线咨询</span></el-menu-item>
            <el-menu-item index="/profile/complaint"><el-icon><Warning /></el-icon><span>投诉反馈</span></el-menu-item>
          </el-menu>
        </aside>

        <!-- 右侧内容 -->
        <main class="profile-content">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>我的帖子</span>
                <el-button type="primary" size="small" @click="$router.push('/forum/create')">发布新帖</el-button>
              </div>
            </template>

            <div class="posts-list" v-loading="loading">
              <div v-for="post in posts" :key="post.id" class="post-item">
                <div class="post-content">
                  <h3>{{ post.title }}</h3>
                  <p class="post-summary">{{ post.summary || post.content?.substring(0, 100) }}</p>
                  <div class="post-meta">
                    <span><el-icon><View /></el-icon> {{ post.viewCount || 0 }}</span>
                    <span><el-icon><Star /></el-icon> {{ post.likeCount || 0 }}</span>
                    <span><el-icon><ChatDotRound /></el-icon> {{ post.commentCount || 0 }}</span>
                    <span class="post-time">{{ formatTime(post.createdAt) }}</span>
                    <el-tag :type="post.status === 'PUBLISHED' ? 'success' : 'info'" size="small">
                      {{ post.status === 'PUBLISHED' ? '已发布' : (post.status === 'DRAFT' ? '草稿' : '已下架') }}
                    </el-tag>
                  </div>
                </div>
                <div class="post-actions">
                  <el-button size="small" @click="viewPost(post.id)">查看</el-button>
                  <el-button size="small" type="danger" plain @click="deletePost(post)">删除</el-button>
                </div>
              </div>
            </div>

            <el-empty v-if="!loading && posts.length === 0" description="暂无帖子">
              <el-button type="primary" @click="$router.push('/forum/create')">发布帖子</el-button>
            </el-empty>
          </el-card>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Document, Star, EditPen, Bell, ChatDotRound, ChatLineRound, Warning, View, Setting } from '@element-plus/icons-vue'
import * as postApi from '@/api/post'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const posts = ref([])
const userInfo = ref({})
const activeMenu = computed(() => route.path)

const formatTime = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleDateString('zh-CN')
}

const fetchPosts = async () => {
  loading.value = true
  try {
    const result = await postApi.getMyPosts()
    posts.value = result.content || result || []
  } catch (error) {
    console.error('获取帖子失败:', error)
  } finally {
    loading.value = false
  }
}

const viewPost = (id) => {
  router.push(`/forum/${id}`)
}

const deletePost = async (post) => {
  try {
    await ElMessageBox.confirm(`确定删除帖子"${post.title}"吗？`, '提示', { type: 'warning' })
    await postApi.deletePost(post.id)
    posts.value = posts.value.filter(p => p.id !== post.id)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

onMounted(() => {
  const user = localStorage.getItem('user')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
  fetchPosts()
})
</script>

<style scoped>
.my-posts-page {
  min-height: calc(100vh - 60px);
  background: var(--bg-color);
  padding: var(--space-xl) 0;
}

.profile-layout {
  display: flex;
  gap: var(--space-xl);
}

.profile-sidebar {
  width: 240px;
  flex-shrink: 0;
}

.user-card {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--space-xl);
  text-align: center;
  margin-bottom: var(--space-md);
  box-shadow: var(--shadow-sm);
}

.user-card h3 {
  margin: var(--space-md) 0 var(--space-sm);
  color: var(--text-primary);
}

.user-role {
  color: var(--text-tertiary);
  font-size: 14px;
}

.profile-content {
  flex: 1;
  min-width: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.posts-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.post-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: var(--bg-color);
  border-radius: var(--radius-md);
  padding: var(--space-md);
  transition: all 0.3s;
}

.post-item:hover {
  background: var(--bg-tertiary);
}

.post-content {
  flex: 1;
  min-width: 0;
}

.post-content h3 {
  color: var(--text-primary);
  font-size: 16px;
  margin-bottom: var(--space-xs);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.post-summary {
  color: var(--text-tertiary);
  font-size: 13px;
  margin-bottom: var(--space-xs);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  color: var(--text-tertiary);
  font-size: 12px;
}

.post-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.post-time {
  margin-left: auto;
}

.post-actions {
  display: flex;
  gap: var(--space-xs);
  margin-left: var(--space-md);
}

@media (max-width: 768px) {
  .profile-layout {
    flex-direction: column;
  }

  .profile-sidebar {
    width: 100%;
  }

  .post-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .post-actions {
    margin-left: 0;
    margin-top: var(--space-sm);
  }
}
</style>
