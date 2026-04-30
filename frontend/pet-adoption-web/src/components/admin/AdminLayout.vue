<!--
  管理后台布局组件
  提供左侧菜单导航和内容区域

  @author sunhui
  @since 1.0.0
-->
<template>
  <div class="admin-layout">
    <aside class="admin-sidebar">
      <div class="sidebar-header">
        <span class="logo-icon">🐱</span>
        <span class="logo-text">管理后台</span>
      </div>

      <nav class="sidebar-nav">
        <router-link to="/admin/dashboard" class="nav-item">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据看板</span>
        </router-link>
        <router-link to="/admin/pets" class="nav-item">
          <el-icon><User /></el-icon>
          <span>宠物管理</span>
        </router-link>
        <router-link to="/admin/adoptions" class="nav-item">
          <el-icon><Document /></el-icon>
          <span>领养申请</span>
        </router-link>
        <router-link to="/admin/users" class="nav-item">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </router-link>
        <router-link to="/admin/articles" class="nav-item">
          <el-icon><Reading /></el-icon>
          <span>资讯管理</span>
        </router-link>
        <router-link to="/admin/carousels" class="nav-item">
          <el-icon><Picture /></el-icon>
          <span>轮播图管理</span>
        </router-link>
        <router-link to="/admin/posts" class="nav-item">
          <el-icon><ChatDotRound /></el-icon>
          <span>帖子管理</span>
        </router-link>
        <router-link to="/admin/consultations" class="nav-item">
          <el-icon><Service /></el-icon>
          <span>咨询管理</span>
        </router-link>
        <router-link to="/admin/complaints" class="nav-item">
          <el-icon><Warning /></el-icon>
          <span>投诉管理</span>
        </router-link>
        <router-link to="/admin/system" class="nav-item">
          <el-icon><Tools /></el-icon>
          <span>系统运维</span>
        </router-link>
        <router-link to="/home" class="nav-item">
          <el-icon><Back /></el-icon>
          <span>返回前台</span>
        </router-link>
      </nav>
    </aside>

    <main class="admin-content">
      <slot />
    </main>
  </div>
</template>

<script setup>
import { DataAnalysis, Document, Back, User, UserFilled, Reading, Picture, ChatDotRound, Service, Warning, Tools } from '@element-plus/icons-vue'
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: var(--bg-color);
}

.admin-sidebar {
  width: 220px;
  background: white;
  box-shadow: var(--shadow-sm);
  flex-shrink: 0;
}

.sidebar-header {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-lg);
  border-bottom: 1px solid var(--border-light);
}

.logo-icon {
  font-size: 24px;
}

.logo-text {
  font-size: 16px;
  font-weight: bold;
  color: var(--primary-color);
}

.sidebar-nav {
  padding: var(--space-md);
}

.nav-item {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md);
  color: var(--text-secondary);
  border-radius: var(--radius-md);
  margin-bottom: var(--space-xs);
  transition: all 0.3s;
}

.nav-item:hover {
  background: var(--bg-color);
  color: var(--primary-color);
}

.nav-item.router-link-active {
  background: var(--primary-color);
  color: white;
}

.admin-content {
  flex: 1;
  padding: var(--space-lg);
  overflow-y: auto;
}
</style>
