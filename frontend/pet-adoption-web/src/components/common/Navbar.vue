<!--
  导航栏组件
  提供网站导航、用户登录状态显示、下拉菜单等功能

  @author sunhui
  @since 1.0.0
-->
<template>
  <nav class="navbar">
    <div class="container">
      <div class="navbar-content">
        <!-- Logo -->
        <router-link to="/" class="logo">
          <span class="logo-icon">🐱</span>
          <span class="logo-text">宠物救助领养平台</span>
        </router-link>

        <!-- 导航链接 -->
        <div class="nav-links">
          <router-link to="/home" class="nav-link">首页</router-link>
          <router-link to="/pets" class="nav-link">宠物领养</router-link>
          <router-link to="/articles" class="nav-link">公益资讯</router-link>
          <router-link to="/forum" class="nav-link">交流论坛</router-link>
        </div>

        <!-- 用户操作区 -->
        <div class="user-actions">
          <!-- 未登录状态 -->
          <template v-if="!isLoggedIn">
            <router-link to="/login" class="btn-login">登录</router-link>
            <router-link to="/register" class="btn-register">注册</router-link>
          </template>

          <!-- 已登录状态 -->
          <template v-else>
            <!-- 通知图标 -->
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
              <router-link to="/notifications" class="icon-btn">
                <el-icon :size="20"><Bell /></el-icon>
              </router-link>
            </el-badge>

            <!-- 用户头像下拉菜单 -->
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-avatar">
                <el-avatar :size="32" :src="userInfo?.avatarUrl">
                  {{ userInfo?.nickname?.charAt(0) || '用' }}
                </el-avatar>
                <span class="user-name">{{ userInfo?.nickname || '用户' }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <!-- 普通用户菜单 -->
                <el-dropdown-menu v-if="!isAdmin">
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="adoptions">
                    <el-icon><Document /></el-icon>我的领养
                  </el-dropdown-item>
                  <el-dropdown-item command="favorites">
                    <el-icon><Star /></el-icon>我的收藏
                  </el-dropdown-item>
                  <el-dropdown-item command="messages">
                    <el-icon><ChatDotRound /></el-icon>私信
                  </el-dropdown-item>
                  <el-dropdown-item command="complaint">
                    <el-icon><Warning /></el-icon>投诉反馈
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
                <!-- 管理员菜单 -->
                <el-dropdown-menu v-else>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="admin">
                    <el-icon><Setting /></el-icon>管理后台
                  </el-dropdown-item>
                  <el-dropdown-item command="complaints">
                    <el-icon><Warning /></el-icon>投诉处理
                  </el-dropdown-item>
                  <el-dropdown-item command="consultations">
                    <el-icon><ChatLineRound /></el-icon>咨询回复
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </div>
      </div>
    </div>
  </nav>
</template>

<script setup>
/**
 * 导航栏组件逻辑
 */
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Bell, ArrowDown, User, Document, Star,
  ChatDotRound, SwitchButton, Setting,
  Warning, ChatLineRound
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const unreadCount = ref(0)
const userInfo = ref(null)

// 响应式登录状态
const isLoggedIn = computed(() => {
  return !!localStorage.getItem('token')
})

const isAdmin = computed(() => {
  return userInfo.value?.role === 'ADMIN'
})

// 更新用户信息
const updateUserInfo = () => {
  const user = localStorage.getItem('user')
  if (user) {
    userInfo.value = JSON.parse(user)
  } else {
    userInfo.value = null
  }
}

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'adoptions':
      router.push('/adoptions/my')
      break
    case 'favorites':
      router.push('/profile/favorites')
      break
    case 'messages':
      router.push('/messages')
      break
    case 'complaint':
      router.push('/profile/complaint')
      break
    case 'admin':
      router.push('/admin/dashboard')
      break
    case 'complaints':
      router.push('/admin/complaints')
      break
    case 'consultations':
      router.push('/admin/consultations')
      break
    case 'logout':
      localStorage.clear()
      userInfo.value = null
      ElMessage.success('已退出登录')
      router.push('/home')
      break
  }
}

const fetchUnreadCount = async () => {
  if (localStorage.getItem('token')) {
    try {
      // 动态导入避免循环依赖
      const { getUnreadCount } = await import('@/api/notification')
      const result = await getUnreadCount()
      unreadCount.value = result.unreadCount || 0
    } catch (error) {
      console.error('获取未读数失败:', error)
    }
  }
}

// 监听路由变化，更新用户状态
watch(() => route.path, () => {
  updateUserInfo()
  fetchUnreadCount()
})

// 监听storage变化（其他标签页登录/退出）
const handleStorageChange = () => {
  updateUserInfo()
  fetchUnreadCount()
}

onMounted(() => {
  updateUserInfo()
  fetchUnreadCount()
  window.addEventListener('storage', handleStorageChange)
})
</script>

<style scoped>
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  background: #FFFFFF;
  box-shadow: var(--shadow-sm);
  z-index: 1000;
  height: 60px;
}

.navbar-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  gap: var(--space-lg);
}

.logo {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  font-size: 18px;
  font-weight: bold;
  color: var(--primary-color);
  text-decoration: none;
}

.logo-icon {
  font-size: 24px;
}

.logo-text {
  white-space: nowrap;
}

.nav-links {
  display: flex;
  gap: var(--space-lg);
}

.nav-link {
  color: var(--text-secondary);
  font-weight: 500;
  text-decoration: none;
  padding: var(--space-sm) var(--space-md);
  border-radius: var(--radius-md);
  transition: all 0.3s;
}

.nav-link:hover,
.nav-link.router-link-active {
  color: var(--primary-color);
  background: var(--bg-tertiary);
}

.user-actions {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.btn-login,
.btn-register {
  padding: var(--space-sm) var(--space-lg);
  border-radius: var(--radius-md);
  font-weight: 500;
  text-decoration: none;
  transition: all 0.3s;
}

.btn-login {
  color: var(--primary-color);
  border: 1px solid var(--primary-color);
  background: white;
}

.btn-login:hover {
  background: var(--bg-tertiary);
}

.btn-register {
  background: var(--primary-color);
  color: white;
  border: 1px solid var(--primary-color);
}

.btn-register:hover {
  background: var(--primary-dark);
  border-color: var(--primary-dark);
}

.notification-badge {
  margin-right: var(--space-sm);
}

.icon-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  color: var(--text-secondary);
  transition: all 0.3s;
  text-decoration: none;
}

.icon-btn:hover {
  background: var(--bg-tertiary);
  color: var(--primary-color);
}

.user-avatar {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  cursor: pointer;
  padding: var(--space-xs) var(--space-sm);
  border-radius: var(--radius-md);
  transition: background 0.3s;
}

.user-avatar:hover {
  background: var(--bg-tertiary);
}

.user-name {
  color: var(--text-primary);
  font-weight: 500;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-avatar .el-icon {
  color: var(--text-tertiary);
  font-size: 12px;
}

:deep(.el-dropdown-menu__item) {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

@media (max-width: 768px) {
  .navbar-content {
    gap: var(--space-md);
  }

  .nav-links {
    display: none;
  }

  .logo-text {
    display: none;
  }

  .user-name {
    display: none;
  }
}
</style>
