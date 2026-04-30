<!--
  宠物详情页面
  展示宠物详细信息，支持收藏和申请领养

  @author sunhui
  @since 1.0.0
-->
<template>
  <div class="pet-detail-page" v-loading="loading">
    <div class="container">
      <!-- 返回按钮 -->
      <el-button class="btn-back" @click="goBack" plain>
        ← 返回列表
      </el-button>

      <!-- 宠物详情卡片 -->
      <div class="detail-card" v-if="pet">
        <!-- 图片轮播 -->
        <div class="gallery">
          <div class="gallery-main">
            <img v-if="currentImage" :src="currentImageUrl" :alt="pet.name" />
            <div v-else class="no-image">🐱</div>
          </div>
          <div class="gallery-thumbs" v-if="pet.imageUrls && pet.imageUrls.length > 1">
            <div
              v-for="(img, index) in pet.imageUrls"
              :key="index"
              class="thumb"
              :class="{ active: currentImage === img }"
              @click="currentImage = img"
            >
              <img :src="getImageUrl(img)" :alt="`图片${index + 1}`" />
            </div>
          </div>
        </div>

        <!-- 详细信息 -->
        <div class="pet-info">
          <div class="pet-header">
            <h1 class="pet-name">{{ pet.name }}</h1>
            <button
              class="btn-fav"
              :class="{ active: pet.isFavorited }"
              @click="toggleFavorite"
            >
              {{ pet.isFavorited ? '已收藏' : '收藏' }}
            </button>
          </div>

          <!-- 状态标签 -->
          <div class="status-tags">
            <span class="tag tag-species">{{ speciesText }}</span>
            <span class="tag tag-gender">{{ genderText }}</span>
            <span class="tag tag-status" :class="`status-${pet.adoptionStatus}`">
              {{ statusText }}
            </span>
          </div>

          <!-- 基本信息 -->
          <div class="info-section">
            <h3>基本信息</h3>
            <div class="info-grid">
              <div class="info-item">
                <span class="label">🏷️ 品种：</span>
                <span class="value">{{ pet.breed || '未知' }}</span>
              </div>
              <div class="info-item">
                <span class="label">🎂 年龄：</span>
                <span class="value">{{ pet.age }}个月</span>
              </div>
              <div class="info-item">
                <span class="label">⚖️ 体重：</span>
                <span class="value">{{ pet.weight }}kg</span>
              </div>
            </div>
          </div>

          <!-- 健康信息 -->
          <div class="info-section">
            <h3>健康信息</h3>
            <div class="health-items">
              <div class="health-item">
                <span class="health-status" :class="healthClass">
                  {{ healthText }}
                </span>
              </div>
              <div class="health-item" v-if="pet.isSterilized">
                ✓ 已绝育
              </div>
              <div class="health-item" v-if="pet.isVaccinated">
                ✓ 已接种疫苗
              </div>
            </div>
          </div>

          <!-- 性格故事 -->
          <div class="info-section" v-if="pet.personality || pet.backstory">
            <h3>关于它</h3>
            <p class="description personality" v-if="pet.personality">
              <strong>性格：</strong>{{ pet.personality }}
            </p>
            <p class="description backstory" v-if="pet.backstory">
              <strong>背景故事：</strong>{{ pet.backstory }}
            </p>
          </div>

          <!-- 操作按钮 -->
          <div class="actions" v-if="pet.adoptionStatus === 'AVAILABLE'">
            <el-button
              type="primary"
              size="large"
              @click="showApplyDialog"
            >
              申请领养 →
            </el-button>
          </div>
          <div class="actions" v-else-if="pet.adoptionStatus === 'ADOPTED'">
            <el-button disabled>
              已被领养
            </el-button>
          </div>
          <div class="actions" v-else>
            <el-button disabled>
              审核中
            </el-button>
          </div>

          <!-- 元数据 -->
          <div class="metadata">
            <span class="meta-item">浏览 {{ pet.viewCount || 0 }}</span>
            <span class="meta-item">{{ formatTime(pet.createdAt) }} 发布</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { auth } from '@/utils/auth'
import { getImageUrl } from '@/utils/image'
import * as petApi from '@/api/pet'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const pet = ref(null)
const petId = ref(route.params.id)
const currentImage = ref('')

// 计算当前显示图片的完整URL
const currentImageUrl = computed(() => getImageUrl(currentImage.value))

const speciesText = computed(() => {
  if (!pet.value) return ''
  const map = { CAT: '猫咪', DOG: '狗狗', OTHER: '其他' }
  return map[pet.value.species] || pet.value.species
})

const genderText = computed(() => {
  if (!pet.value) return ''
  const map = { MALE: '弟弟', FEMALE: '妹妹' }
  return map[pet.value.gender] || pet.value.gender
})

const statusText = computed(() => {
  if (!pet.value) return ''
  const map = { AVAILABLE: '可领养', ADOPTED: '已领养', PENDING: '审核中' }
  return map[pet.value.adoptionStatus] || pet.value.adoptionStatus
})

const healthText = computed(() => {
  if (!pet.value) return ''
  const map = { HEALTHY: '健康', RECOVERING: '恢复中', CHRONIC: '慢性病' }
  return map[pet.value.healthStatus] || pet.value.healthStatus
})

const healthClass = computed(() => {
  if (!pet.value) return ''
  const map = { HEALTHY: 'healthy', RECOVERING: 'recovering', CHRONIC: 'chronic' }
  return map[pet.value.healthStatus] || ''
})

// 获取宠物详情
const fetchPetDetail = async () => {
  loading.value = true
  try {
    const detail = await petApi.getPetDetail(petId.value)
    pet.value = detail
    currentImage.value = detail.coverImageUrl || detail.imageUrls?.[0]

    // 增加浏览量
    await petApi.incrementViewCount(petId.value)
  } catch (error) {
    ElMessage.error('获取宠物详情失败')
  } finally {
    loading.value = false
  }
}

// 切换收藏
const toggleFavorite = async () => {
  if (!auth.isLogin()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    const result = await petApi.toggleFavorite(petId.value)
    pet.value.isFavorited = result
    ElMessage.success(result ? '收藏成功' : '取消收藏')
  } catch (error) {
    console.error('收藏失败:', error)
  }
}

// 显示申请对话框
const showApplyDialog = () => {
  if (!auth.isLogin()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  router.push(`/adoptions/apply/${petId.value}`)
}

// 返回列表
const goBack = () => {
  router.back()
}

// 格式化时间
const formatTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  const year = date.getFullYear()
  const month = date.getMonth() + 1
  return `${year}年${month}月`
}

onMounted(() => {
  fetchPetDetail()
})
</script>

<style scoped>
.pet-detail-page {
  padding: var(--space-lg) 0;
  min-height: 100vh;
}

.btn-back {
  margin-bottom: var(--space-lg);
}

.detail-card {
  background: #FFFFFF;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-md);
  overflow: hidden;
  @media (min-width: 768px) {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 0;
  }
}

.gallery {
  background: var(--bg-color);
  padding: var(--space-lg);
}

.gallery-main {
  width: 100%;
  aspect-ratio: 4/3;
  background: var(--bg-tertiary);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: var(--space-md);
}

.gallery-main img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-image {
  font-size: 64px;
}

.gallery-thumbs {
  display: flex;
  gap: var(--space-sm);
  overflow-x: auto;
}

.thumb {
  width: 80px;
  height: 60px;
  flex-shrink: 0;
  border-radius: var(--radius-md);
  overflow: hidden;
  cursor: pointer;
  opacity: 0.6;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.thumb.active {
  opacity: 1;
  border-color: var(--primary-color);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pet-info {
  padding: var(--space-xl);
}

.pet-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-lg);
  gap: var(--space-md);
  flex-wrap: wrap;
}

.pet-name {
  font-size: 32px;
  font-weight: bold;
  color: var(--primary-color);
}

.btn-fav {
  padding: var(--space-sm) var(--space-lg);
  background: white;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.3s;
  flex-shrink: 0;
}

.btn-fav:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.btn-fav.active {
  background: var(--primary-color);
  color: white;
}

.status-tags {
  display: flex;
  gap: var(--space-sm);
  margin-bottom: var(--space-xl);
  flex-wrap: wrap;
}

.tag {
  padding: var(--space-xs) var(--space-md);
  border-radius: var(--radius-full);
  font-size: 14px;
  font-weight: 500;
}

.tag-species {
  background: var(--bg-tertiary);
  color: var(--primary-color);
}

.tag-gender {
  background: var(--bg-tertiary);
  color: var(--text-secondary);
}

.tag-status {
  background: var(--primary-color);
  color: white;
}

.status-AVAILABLE {
  background: #52C441;
}

.status-PENDING {
  background: #FF9800;
}

.status-ADOPTED {
  background: #999;
}

.info-section {
  margin-bottom: var(--space-2xl);
}

.info-section h3 {
  color: var(--text-primary);
  margin-bottom: var(--space-md);
  font-size: 18px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: var(--space-md);
}

.info-item {
  display: flex;
  font-size: 14px;
  line-height: 1.6;
}

.label {
  color: var(--text-secondary);
  flex-shrink: 0;
}

.value {
  color: var(--text-primary);
  font-weight: 500;
}

.health-items {
  display: flex;
  gap: var(--space-md);
}

.health-item {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: var(--text-secondary);
}

.health-status {
  padding: var(--space-xs) var(--space-md);
  border-radius: var(--radius-full);
  font-weight: 500;
}

.health-healthy {
  background: #52C441;
  color: white;
}

.health-recovering {
  background: #FF9800;
  color: white;
}

.health-chronic {
  background: #F44336;
  color: white;
}

.description {
  color: var(--text-secondary);
  line-height: 1.8;
  margin-bottom: var(--space-md);
}

.actions {
  display: flex;
  gap: var(--space-md);
  margin-top: var(--space-2xl);
  padding-top: var(--space-xl);
  border-top: 1px solid var(--border-light);
}

.metadata {
  margin-top: var(--space-2xl);
  padding-top: var(--space-xl);
  border-top: 1px solid var(--border-light);
  color: var(--text-tertiary);
  font-size: 13px;
}

.meta-item {
  margin-right: var(--space-lg);
}

@media (max-width: 768px) {
  .pet-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
