<template>
  <div class="notification-page">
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
                <span>消息通知</span>
                <el-button v-if="unreadCount > 0" @click="markAllRead" type="primary" plain size="small">
                  全部已读
                </el-button>
              </div>
            </template>

            <div class="notifications-list" v-loading="loading">
              <div
                v-for="item in notifications"
                :key="item.id"
                class="notification-item"
                :class="{ unread: !item.isRead }"
                @click="handleClick(item)"
              >
                <div class="notification-icon">
                  <el-icon v-if="item.notificationType === 'SYSTEM'"><Bell /></el-icon>
                  <el-icon v-else-if="item.notificationType === 'ADOPTION_STATUS'"><Document /></el-icon>
                  <el-icon v-else><ChatDotRound /></el-icon>
                </div>
                <div class="notification-content">
                  <h4>{{ item.title }}</h4>
                  <p>{{ item.content }}</p>
                  <span class="notification-time">{{ formatDate(item.createdAt) }}</span>
                </div>
                <span v-if="!item.isRead" class="unread-dot"></span>
              </div>
            </div>

            <el-empty v-if="!loading && notifications.length === 0" description="暂无消息" />

            <div class="pagination" v-if="totalPages > 1">
              <el-pagination
                v-model:current-page="currentPage"
                :page-size="pageSize"
                :total="totalElements"
                layout="prev, pager, next"
                @current-change="fetchNotifications"
              />
            </div>
          </el-card>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Document, Star, EditPen, Bell, ChatDotRound, ChatLineRound, Warning, Setting } from '@element-plus/icons-vue'
import * as notificationApi from '@/api/notification'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const notifications = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const unreadCount = ref(0)
const userInfo = ref({})
const activeMenu = computed(() => route.path)

const formatDate = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

const fetchNotifications = async () => {
  loading.value = true
  try {
    const result = await notificationApi.getNotifications({
      page: currentPage.value,
      size: pageSize.value
    })
    notifications.value = result.content || []
    totalPages.value = result.totalPages || 0
    totalElements.value = result.totalElements || 0
  } catch (error) {
    console.error('获取消息失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchUnreadCount = async () => {
  try {
    const result = await notificationApi.getUnreadCount()
    unreadCount.value = result.unreadCount || 0
  } catch (error) {
    console.error('获取未读数失败:', error)
  }
}

const handleClick = async (item) => {
  if (!item.isRead) {
    await notificationApi.markAsRead(item.id)
    item.isRead = true
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  }
}

const markAllRead = async () => {
  try {
    await notificationApi.markAllAsRead()
    notifications.value.forEach(n => n.isRead = true)
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    console.error('操作失败:', error)
  }
}

onMounted(() => {
  const user = localStorage.getItem('user')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
  fetchNotifications()
  fetchUnreadCount()
})
</script>

<style scoped>
.notification-page {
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

.notifications-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
}

.notification-item {
  display: flex;
  gap: var(--space-md);
  padding: var(--space-md);
  background: var(--bg-color);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.notification-item:hover {
  background: var(--bg-tertiary);
}

.notification-item.unread {
  background: #FFF8F0;
}

.notification-icon {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
  border-radius: 50%;
  color: var(--primary-color);
  font-size: 18px;
}

.notification-content {
  flex: 1;
}

.notification-content h4 {
  color: var(--text-primary);
  font-size: 14px;
  margin-bottom: 2px;
}

.notification-content p {
  color: var(--text-secondary);
  font-size: 13px;
  margin-bottom: 2px;
}

.notification-time {
  color: var(--text-tertiary);
  font-size: 12px;
}

.unread-dot {
  position: absolute;
  top: var(--space-md);
  right: var(--space-md);
  width: 8px;
  height: 8px;
  background: var(--primary-color);
  border-radius: 50%;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--space-lg);
}

@media (max-width: 768px) {
  .profile-layout {
    flex-direction: column;
  }

  .profile-sidebar {
    width: 100%;
  }
}
</style>