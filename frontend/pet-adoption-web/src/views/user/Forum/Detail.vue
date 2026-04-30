<template>
  <div class="forum-detail-page" v-loading="loading">
    <div class="container" v-if="post">
      <el-button class="btn-back" @click="goBack" plain>← 返回论坛</el-button>

      <div class="post-detail">
        <div class="post-header">
          <h1 class="post-title">{{ post.title }}</h1>
          <span class="category-tag" :class="`cat-${post.forumCategory}`">
            {{ categoryText(post.forumCategory) }}
          </span>
        </div>

        <div class="post-meta">
          <span class="author">{{ post.userName }}</span>
          <span class="time">{{ formatFullDate(post.createdAt) }}</span>
          <span class="stat"><el-icon><View /></el-icon> {{ post.viewCount }}</span>
        </div>

        <div class="post-content" v-html="post.content"></div>

        <div class="post-actions">
          <el-button :type="post.isLiked ? 'primary' : 'default'" @click="handleLike">
            <el-icon><Star /></el-icon>
            {{ post.isLiked ? '已点赞' : '点赞' }} ({{ post.likeCount }})
          </el-button>
        </div>
      </div>

      <div class="comments-section">
        <h3>评论 ({{ comments.length }})</h3>

        <div class="comment-form" v-if="auth.isLogin()">
          <el-input
            v-model="commentContent"
            type="textarea"
            :rows="3"
            placeholder="写下你的评论..."
            maxlength="500"
            show-word-limit
          />
          <el-button type="primary" :loading="commenting" @click="submitComment">
            发表评论
          </el-button>
        </div>
        <div class="login-tip" v-else>
          <router-link to="/login">登录</router-link> 后参与讨论
        </div>

        <div class="comments-list">
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <div class="comment-header">
              <span class="comment-author">{{ comment.userName }}</span>
              <span class="comment-time">{{ formatDate(comment.createdAt) }}</span>
            </div>
            <p class="comment-content">{{ comment.content }}</p>
            <div class="comment-actions">
              <span class="like-btn" :class="{ liked: comment.isLiked }" @click="handleCommentLike(comment)">
                <el-icon><Star /></el-icon> {{ comment.likeCount || 0 }}
              </span>
            </div>
          </div>
        </div>

        <el-empty v-if="comments.length === 0" description="暂无评论，快来抢沙发吧~" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { View, Star } from '@element-plus/icons-vue'
import { auth } from '@/utils/auth'
import * as postApi from '@/api/post'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const commenting = ref(false)
const post = ref(null)
const comments = ref([])
const commentContent = ref('')

const postId = route.params.id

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

const formatFullDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

const fetchPost = async () => {
  loading.value = true
  try {
    post.value = await postApi.getPostById(postId)
    fetchComments()
  } catch (error) {
    ElMessage.error('获取帖子详情失败')
    router.back()
  } finally {
    loading.value = false
  }
}

const fetchComments = async () => {
  try {
    comments.value = await postApi.getPostComments(postId)
  } catch (error) {
    console.error('获取评论失败:', error)
  }
}

const handleLike = async () => {
  if (!auth.isLogin()) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const result = await postApi.togglePostLike(postId)
    post.value.isLiked = result.liked
    post.value.likeCount += result.liked ? 1 : -1
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const submitComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }

  commenting.value = true
  try {
    await postApi.createComment(postId, { content: commentContent.value })
    ElMessage.success('评论成功')
    commentContent.value = ''
    fetchComments()
  } catch (error) {
    console.error('评论失败:', error)
  } finally {
    commenting.value = false
  }
}

const handleCommentLike = async (comment) => {
  if (!auth.isLogin()) {
    ElMessage.warning('请先登录')
    return
  }
  try {
    const result = await postApi.toggleCommentLike(comment.id)
    comment.isLiked = result.liked
    comment.likeCount += result.liked ? 1 : -1
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const goBack = () => {
  router.push('/forum')
}

onMounted(() => {
  fetchPost()
})
</script>

<style scoped>
.forum-detail-page {
  padding: var(--space-lg) 0;
  min-height: 100vh;
}

.btn-back {
  margin-bottom: var(--space-lg);
}

.post-detail {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--space-xl);
  box-shadow: var(--shadow-sm);
  margin-bottom: var(--space-xl);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: var(--space-md);
}

.post-title {
  color: var(--text-primary);
  font-size: 24px;
}

.category-tag {
  padding: 4px 12px;
  border-radius: var(--radius-sm);
  font-size: 13px;
}

.cat-GENERAL { background: #E3F2FD; color: #1976D2; }
.cat-ADOPTION_EXPERIENCE { background: #E8F5E9; color: #388E3C; }
.cat-PET_CARE { background: #FFF3E0; color: #F57C00; }
.cat-VOLUNTEER { background: #FCE4EC; color: #C2185B; }

.post-meta {
  display: flex;
  gap: var(--space-lg);
  color: var(--text-tertiary);
  font-size: 14px;
  margin-bottom: var(--space-xl);
  padding-bottom: var(--space-lg);
  border-bottom: 1px solid var(--border-light);
}

.stat {
  display: flex;
  align-items: center;
  gap: 4px;
}

.post-content {
  font-size: 16px;
  line-height: 1.8;
  color: var(--text-primary);
  margin-bottom: var(--space-xl);
}

.post-content :deep(h1),
.post-content :deep(h2),
.post-content :deep(h3) {
  margin: 1.5em 0 0.8em;
  color: var(--text-primary);
}

.post-content :deep(h3) {
  font-size: 18px;
  border-bottom: 1px solid var(--border-light);
  padding-bottom: 0.5em;
}

.post-content :deep(p) {
  margin: 1em 0;
  line-height: 1.8;
}

.post-content :deep(ul),
.post-content :deep(ol) {
  margin: 1em 0;
  padding-left: 2em;
}

.post-content :deep(li) {
  margin: 0.5em 0;
  line-height: 1.6;
}

.post-content :deep(blockquote) {
  margin: 1em 0;
  padding: 0.5em 1em;
  border-left: 4px solid var(--primary-color);
  background: var(--bg-color);
  color: var(--text-secondary);
}

.post-content :deep(code) {
  background: var(--bg-color);
  padding: 2px 6px;
  border-radius: 4px;
  font-family: monospace;
}

.post-content :deep(pre) {
  background: var(--bg-color);
  padding: 1em;
  border-radius: var(--radius-md);
  overflow-x: auto;
}

.post-content :deep(img) {
  max-width: 100%;
  border-radius: var(--radius-md);
  margin: 1em 0;
}

.post-content :deep(a) {
  color: var(--primary-color);
  text-decoration: none;
}

.post-content :deep(a:hover) {
  text-decoration: underline;
}

.post-actions {
  display: flex;
  gap: var(--space-md);
}

.comments-section {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--space-xl);
  box-shadow: var(--shadow-sm);
}

.comments-section h3 {
  color: var(--text-primary);
  margin-bottom: var(--space-lg);
}

.comment-form {
  margin-bottom: var(--space-xl);
}

.comment-form .el-textarea {
  margin-bottom: var(--space-md);
}

.login-tip {
  text-align: center;
  padding: var(--space-lg);
  color: var(--text-secondary);
  margin-bottom: var(--space-xl);
}

.login-tip a {
  color: var(--primary-color);
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-lg);
}

.comment-item {
  padding: var(--space-md);
  background: var(--bg-color);
  border-radius: var(--radius-md);
}

.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: var(--space-sm);
}

.comment-author {
  color: var(--text-primary);
  font-weight: 500;
}

.comment-time {
  color: var(--text-tertiary);
  font-size: 12px;
}

.comment-content {
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: var(--space-sm);
}

.comment-actions {
  display: flex;
  gap: var(--space-md);
}

.like-btn {
  color: var(--text-tertiary);
  font-size: 13px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
}

.like-btn:hover {
  color: var(--primary-color);
}

.like-btn.liked {
  color: var(--primary-color);
}
</style>