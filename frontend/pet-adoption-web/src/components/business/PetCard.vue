<!--
  宠物卡片组件
  展示宠物基本信息，支持收藏和跳转详情

  @author sunhui
  @since 1.0.0
-->
<template>
  <div class="pet-card" @click="goToDetail">
    <div class="pet-image">
      <img v-if="pet.coverImageUrl" :src="getImageUrl(pet.coverImageUrl)" :alt="pet.name" />
      <div v-else class="no-image">🐱</div>
      <div class="pet-image-overlay">
        <span class="pet-species">{{ speciesText }}</span>
      </div>
    </div>

    <div class="pet-info">
      <h3 class="pet-name">{{ pet.name }}</h3>

      <div class="pet-tags">
        <span class="tag tag-gender">{{ genderText }}</span>
        <span class="tag tag-status">{{ statusText }}</span>
      </div>

      <div class="pet-meta">
        <span v-if="pet.breed">🏷️ {{ pet.breed }}</span>
        <span v-if="pet.age">🎂 {{ pet.age }}个月</span>
        <span v-if="pet.weight">⚖️ {{ pet.weight }}kg</span>
      </div>

      <div class="pet-actions">
        <button
          class="btn-fav"
          :class="{ active: pet.isFavorited }"
          @click.stop="toggleFavorite"
        >
          {{ pet.isFavorited ? '已收藏' : '收藏' }}
        </button>
        <button v-if="pet.adoptionStatus === 'AVAILABLE'" class="btn-adopt">
          申请领养
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
/**
 * 宠物卡片组件逻辑
 */
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { auth } from '@/utils/auth'
import { checkFavorite, toggleFavorite as toggleFav } from '@/api/pet'
import { getImageUrl } from '@/utils/image'

const props = defineProps({
  pet: {
    type: Object,
    required: true
  }
})

const router = useRouter()

const speciesText = computed(() => {
  const map = {
    CAT: '猫咪',
    DOG: '狗狗',
    OTHER: '其他'
  }
  return map[props.pet.species] || props.pet.species
})

const genderText = computed(() => {
  const map = {
    MALE: '弟弟',
    FEMALE: '妹妹'
  }
  return map[props.pet.gender] || props.pet.gender
})

const statusText = computed(() => {
  const map = {
    AVAILABLE: '可领养',
    ADOPTED: '已领养',
    PENDING: '审核中'
  }
  return map[props.pet.adoptionStatus] || props.pet.adoptionStatus
})

const goToDetail = () => {
  router.push(`/pets/${props.pet.id}`)
}

const toggleFavorite = async () => {
  if (!auth.isLogin()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    const result = await toggleFav(props.pet.id)
    props.pet.isFavorited = result
    ElMessage.success(result ? '收藏成功' : '取消收藏')
  } catch (error) {
    console.error('收藏失败:', error)
  }
}
</script>

<style scoped>
.pet-card {
  background: var(--bg-secondary);
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-md);
  transition: all 0.3s ease;
  cursor: pointer;
}

.pet-card:hover {
  box-shadow: var(--shadow-lg);
  transform: translateY(-4px);
}

.pet-image {
  position: relative;
  width: 100%;
  padding-top: 75%; /* 4:3 比例 */
  background: var(--bg-tertiary);
  overflow: hidden;
}

.pet-image img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-image {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
}

.pet-image-overlay {
  position: absolute;
  top: var(--space-sm);
  left: var(--space-sm);
  background: rgba(0, 0, 0, 0.6);
  color: white;
  padding: var(--space-xs) var(--space-sm);
  border-radius: var(--radius-md);
  font-size: 12px;
}

.pet-info {
  padding: var(--space-md);
}

.pet-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: var(--space-sm);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pet-tags {
  display: flex;
  gap: var(--space-sm);
  margin-bottom: var(--space-sm);
  flex-wrap: wrap;
}

.tag {
  padding: var(--space-xs) var(--space-sm);
  border-radius: var(--radius-full);
  font-size: 12px;
  font-weight: 500;
}

.tag-gender {
  background: var(--bg-tertiary);
  color: var(--primary-color);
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

.pet-meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-md);
  margin-bottom: var(--space-md);
  font-size: 13px;
  color: var(--text-secondary);
}

.pet-actions {
  display: flex;
  gap: var(--space-sm);
}

.btn-fav {
  flex: 1;
  padding: var(--space-sm);
  background: white;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.3s;
}

.btn-fav:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.btn-fav.active {
  background: var(--primary-color);
  color: white;
  border-color: var(--primary-color);
}

.btn-adopt {
  flex: 2;
  padding: var(--space-sm);
  background: var(--primary-color);
  color: white;
  border: none;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.3s;
}

.btn-adopt:hover {
  background: var(--primary-dark);
}
</style>
