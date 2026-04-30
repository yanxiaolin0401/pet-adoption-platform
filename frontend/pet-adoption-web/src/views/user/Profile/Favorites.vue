<template>
  <div class="favorites-page">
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
                <span>我的收藏</span>
                <router-link to="/pets" class="browse-link">去浏览更多宠物 →</router-link>
              </div>
            </template>

            <div class="pets-grid" v-loading="loading">
              <div v-for="pet in favorites" :key="pet.id" class="pet-card">
                <div class="pet-image">
                  <img :src="pet.coverImageUrl || '/placeholder-pet.jpg'" :alt="pet.name" />
                  <span class="status-tag" :class="pet.adoptionStatus">
                    {{ statusText(pet.adoptionStatus) }}
                  </span>
                </div>
                <div class="pet-info">
                  <h3>{{ pet.name }}</h3>
                  <p class="pet-meta">
                    <span>{{ speciesText(pet.species) }}</span>
                    <span v-if="pet.breed">· {{ pet.breed }}</span>
                  </p>
                  <div class="pet-actions">
                    <el-button size="small" @click="viewPet(pet.id)">查看详情</el-button>
                    <el-button size="small" type="danger" plain @click="removeFavorite(pet.id)">取消收藏</el-button>
                  </div>
                </div>
              </div>
            </div>

            <el-empty v-if="!loading && favorites.length === 0" description="暂无收藏">
              <el-button type="primary" @click="$router.push('/pets')">去领养</el-button>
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
import { User, Document, Star, EditPen, Bell, ChatDotRound, ChatLineRound, Warning, Setting } from '@element-plus/icons-vue'
import * as petApi from '@/api/pet'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const favorites = ref([])
const userInfo = ref({})
const activeMenu = computed(() => route.path)

const statusText = (status) => {
  const map = { AVAILABLE: '待领养', ADOPTED: '已领养', PENDING: '审核中' }
  return map[status] || status
}

const speciesText = (species) => {
  const map = { CAT: '猫咪', DOG: '狗狗', OTHER: '其他' }
  return map[species] || species
}

const fetchFavorites = async () => {
  loading.value = true
  try {
    const result = await petApi.getFavorites()
    favorites.value = result.content || result || []
  } catch (error) {
    console.error('获取收藏失败:', error)
  } finally {
    loading.value = false
  }
}

const viewPet = (id) => {
  router.push(`/pets/${id}`)
}

const removeFavorite = async (petId) => {
  try {
    await ElMessageBox.confirm('确定取消收藏吗？', '提示', { type: 'warning' })
    await petApi.toggleFavorite(petId)
    favorites.value = favorites.value.filter(p => p.id !== petId)
    ElMessage.success('已取消收藏')
  } catch (error) {
    if (error !== 'cancel') console.error(error)
  }
}

onMounted(() => {
  const user = localStorage.getItem('user')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
  fetchFavorites()
})
</script>

<style scoped>
.favorites-page {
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

.browse-link {
  color: var(--primary-color);
  font-size: 14px;
}

.pets-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: var(--space-md);
}

.pet-card {
  background: var(--bg-color);
  border-radius: var(--radius-md);
  overflow: hidden;
  transition: all 0.3s;
}

.pet-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.pet-image {
  position: relative;
  height: 150px;
}

.pet-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.status-tag {
  position: absolute;
  top: var(--space-xs);
  right: var(--space-xs);
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-size: 12px;
  color: white;
}

.status-tag.AVAILABLE {
  background: var(--success-color);
}

.status-tag.ADOPTED {
  background: var(--text-tertiary);
}

.status-tag.PENDING {
  background: var(--warning-color);
}

.pet-info {
  padding: var(--space-md);
}

.pet-info h3 {
  color: var(--text-primary);
  font-size: 16px;
  margin-bottom: var(--space-xs);
}

.pet-meta {
  color: var(--text-tertiary);
  font-size: 13px;
  margin-bottom: var(--space-sm);
}

.pet-actions {
  display: flex;
  gap: var(--space-xs);
}

@media (max-width: 768px) {
  .profile-layout {
    flex-direction: column;
  }

  .profile-sidebar {
    width: 100%;
  }

  .pets-grid {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  }
}
</style>