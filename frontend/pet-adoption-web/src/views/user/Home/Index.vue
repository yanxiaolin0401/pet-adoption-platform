<!--
  首页组件
  展示轮播图、数据看板、推荐宠物、推荐资讯等

  @author sunhui
  @since 1.0.0
-->
<template>
  <div class="home-page">
    <!-- 轮播图 -->
    <section class="carousel-section" v-loading="carouselLoading">
      <el-carousel
        v-if="carousels.length > 0"
        height="400px"
        :interval="5000"
        indicator-position="outside"
      >
        <el-carousel-item v-for="item in carousels" :key="item.id">
          <div class="carousel-item" @click="handleCarouselClick(item)">
            <img :src="getImageUrl(item.imageUrl)" :alt="item.title" />
            <div class="carousel-overlay">
              <h2>{{ item.title }}</h2>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
      <div v-else class="hero-placeholder">
        <h1>欢迎来到宠物救助领养平台 🐾</h1>
        <p>每只宠物都值得被爱，让我们用行动温暖它们的世界</p>
      </div>
    </section>

    <!-- 数据看板 -->
    <section class="stats-section">
      <div class="container">
        <div class="stats-grid">
          <div class="stat-item">
            <div class="stat-value">{{ stats.totalPets || 0 }}</div>
            <div class="stat-label">救助宠物</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ stats.adoptedPets || 0 }}</div>
            <div class="stat-label">成功领养</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ stats.availablePets || 0 }}</div>
            <div class="stat-label">待领养</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ adoptionStats.pending || 0 }}</div>
            <div class="stat-label">待审核申请</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 推荐宠物 -->
    <section class="pets-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">待领养宠物</h2>
          <router-link to="/pets" class="view-more">查看更多 →</router-link>
        </div>

        <div class="pets-grid" v-loading="petsLoading">
          <PetCard
            v-for="pet in recommendedPets"
            :key="pet.id"
            :pet="pet"
            @click="viewPetDetail(pet.id)"
          />
        </div>

        <el-empty v-if="!petsLoading && recommendedPets.length === 0" description="暂无待领养宠物" />
      </div>
    </section>

    <!-- 平台特色 -->
    <section class="features-section">
      <div class="container">
        <h2 class="section-title">平台特色</h2>
        <div class="feature-grid">
          <div class="feature-card">
            <div class="feature-icon">🏠</div>
            <h3>温馨之家</h3>
            <p>为流浪的宠物提供一个安全的避风港</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">❤️</div>
            <h3>爱心领养</h3>
            <p>领养代替购买，让每只宠物都能找到家</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">🤝</div>
            <h3>志愿参与</h3>
            <p>鼓励更多人参与到救助行动中来</p>
          </div>
          <div class="feature-card">
            <div class="feature-icon">📚</div>
            <h3>知识科普</h3>
            <p>分享科学的养宠知识和救助经验</p>
          </div>
        </div>
      </div>
    </section>

    <!-- 热门资讯 -->
    <section class="articles-section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">热门资讯</h2>
          <router-link to="/articles" class="view-more">查看更多 →</router-link>
        </div>

        <div class="articles-grid" v-loading="articlesLoading">
          <div
            v-for="article in hotArticles"
            :key="article.id"
            class="article-card"
            @click="viewArticle(article.id)"
          >
            <img :src="article.coverImageUrl || '/placeholder-article.jpg'" :alt="article.title" />
            <div class="article-info">
              <span class="article-type" :class="`type-${article.articleType}`">
                {{ typeText(article.articleType) }}
              </span>
              <h4>{{ article.title }}</h4>
              <p>{{ article.summary || '点击查看详情...' }}</p>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 领养流程指引 -->
    <section class="process-section">
      <div class="container">
        <h2 class="section-title">领养流程</h2>
        <div class="process-steps">
          <div class="process-step">
            <div class="step-icon">🔍</div>
            <div class="step-number">01</div>
            <h3>浏览宠物</h3>
            <p>选择心仪的宠物</p>
          </div>
          <div class="step-arrow">→</div>
          <div class="process-step">
            <div class="step-icon">📝</div>
            <div class="step-number">02</div>
            <h3>提交申请</h3>
            <p>填写领养申请表</p>
          </div>
          <div class="step-arrow">→</div>
          <div class="process-step">
            <div class="step-icon">✅</div>
            <div class="step-number">03</div>
            <h3>审核资质</h3>
            <p>等待平台审核</p>
          </div>
          <div class="step-arrow">→</div>
          <div class="process-step">
            <div class="step-icon">📄</div>
            <div class="step-number">04</div>
            <h3>签署协议</h3>
            <p>签订领养协议</p>
          </div>
          <div class="step-arrow">→</div>
          <div class="process-step">
            <div class="step-icon">🏠</div>
            <div class="step-number">05</div>
            <h3>迎回爱宠</h3>
            <p>带它回家</p>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import PetCard from '@/components/business/PetCard.vue'
import { getImageUrl } from '@/utils/image'
import * as carouselApi from '@/api/carousel'
import * as petApi from '@/api/pet'
import * as articleApi from '@/api/article'
import * as adoptionApi from '@/api/adoption'

const router = useRouter()

const carouselLoading = ref(false)
const petsLoading = ref(false)
const articlesLoading = ref(false)

const carousels = ref([])
const stats = ref({})
const adoptionStats = ref({})
const recommendedPets = ref([])
const hotArticles = ref([])

const typeText = (type) => {
  const map = { NEWS: '救助新闻', KNOWLEDGE: '养宠知识', VOLUNTEER: '志愿者活动' }
  return map[type] || type
}

const fetchCarousels = async () => {
  carouselLoading.value = true
  try {
    carousels.value = await carouselApi.getActiveCarousels()
  } catch (error) {
    console.error('获取轮播图失败:', error)
  } finally {
    carouselLoading.value = false
  }
}

const fetchStats = async () => {
  try {
    stats.value = await petApi.getPetStats()
    adoptionStats.value = await adoptionApi.getAdoptionStats()
  } catch (error) {
    console.error('获取统计失败:', error)
  }
}

const fetchRecommendedPets = async () => {
  petsLoading.value = true
  try {
    const result = await petApi.getPetList({
      page: 1,
      size: 8,
      adoptionStatus: 'AVAILABLE'
    })
    recommendedPets.value = result.content || []
  } catch (error) {
    console.error('获取推荐宠物失败:', error)
  } finally {
    petsLoading.value = false
  }
}

const fetchHotArticles = async () => {
  articlesLoading.value = true
  try {
    hotArticles.value = await articleApi.getHotArticles(4)
  } catch (error) {
    console.error('获取热门资讯失败:', error)
  } finally {
    articlesLoading.value = false
  }
}

const handleCarouselClick = (item) => {
  if (item.linkUrl) {
    if (item.linkUrl.startsWith('/')) {
      router.push(item.linkUrl)
    } else {
      window.open(item.linkUrl, '_blank')
    }
  }
}

const viewPetDetail = (id) => {
  router.push(`/pets/${id}`)
}

const viewArticle = (id) => {
  router.push(`/articles/${id}`)
}

onMounted(() => {
  fetchCarousels()
  fetchStats()
  fetchRecommendedPets()
  fetchHotArticles()
})
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  margin-top: -60px; /* 抵消 main-content 的 padding-top */
}

.carousel-section {
  background: var(--bg-color);
  padding-top: 60px; /* 确保轮播图不被导航栏遮挡 */
}

.carousel-item {
  height: 100%;
  cursor: pointer;
}

.carousel-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.carousel-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: var(--space-xl);
  background: linear-gradient(transparent, rgba(0,0,0,0.6));
  color: white;
}

.carousel-overlay h2 {
  font-size: 24px;
}

.hero-placeholder {
  height: 400px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--primary-color) 0%, var(--primary-light) 100%);
  color: white;
  text-align: center;
  padding: var(--space-xl);
}

.hero-placeholder h1 {
  font-size: 36px;
  margin-bottom: var(--space-md);
}

.hero-placeholder p {
  font-size: 18px;
}

.stats-section {
  padding: 40px 0;
  background: white;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: var(--space-lg);
}

.stat-item {
  text-align: center;
  padding: var(--space-lg);
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: var(--primary-color);
}

.stat-label {
  color: var(--text-secondary);
  font-size: 14px;
}

.pets-section {
  padding: 60px 0;
  background: var(--bg-color);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-xl);
}

.section-title {
  color: var(--primary-color);
  font-size: 24px;
}

.view-more {
  color: var(--text-secondary);
  font-size: 14px;
  transition: color 0.3s;
}

.view-more:hover {
  color: var(--primary-color);
}

.pets-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: var(--space-lg);
}

.features-section {
  padding: 60px 0;
  background: white;
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--space-xl);
}

.feature-card {
  text-align: center;
  padding: var(--space-xl);
  background: var(--bg-color);
  border-radius: var(--radius-lg);
  transition: transform 0.3s;
}

.feature-card:hover {
  transform: translateY(-4px);
}

.feature-icon {
  font-size: 48px;
  margin-bottom: var(--space-md);
}

.feature-card h3 {
  color: var(--text-primary);
  margin-bottom: var(--space-sm);
}

.feature-card p {
  color: var(--text-secondary);
  font-size: 14px;
}

.articles-section {
  padding: 60px 0;
  background: var(--bg-color);
}

.articles-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: var(--space-lg);
}

.article-card {
  background: white;
  border-radius: var(--radius-lg);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: all 0.3s;
}

.article-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-4px);
}

.article-card img {
  width: 100%;
  height: 160px;
  object-fit: cover;
}

.article-info {
  padding: var(--space-md);
}

.article-type {
  display: inline-block;
  padding: var(--space-xs) var(--space-sm);
  border-radius: var(--radius-sm);
  font-size: 12px;
  margin-bottom: var(--space-sm);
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

.article-info h4 {
  color: var(--text-primary);
  margin-bottom: var(--space-sm);
  font-size: 16px;
}

.article-info p {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.4;
}

/* 领养流程指引 */
.process-section {
  padding: 60px 0;
  background: white;
}

.process-steps {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-wrap: wrap;
  gap: var(--space-md);
}

.process-step {
  text-align: center;
  padding: var(--space-lg);
  background: var(--bg-color);
  border-radius: var(--radius-lg);
  min-width: 150px;
  position: relative;
}

.step-icon {
  font-size: 40px;
  margin-bottom: var(--space-sm);
}

.step-number {
  position: absolute;
  top: var(--space-sm);
  right: var(--space-sm);
  background: var(--primary-color);
  color: white;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: bold;
}

.process-step h3 {
  color: var(--text-primary);
  margin-bottom: var(--space-xs);
  font-size: 16px;
}

.process-step p {
  color: var(--text-tertiary);
  font-size: 13px;
}

.step-arrow {
  color: var(--primary-color);
  font-size: 24px;
  font-weight: bold;
}

@media (max-width: 768px) {
  .stat-value {
    font-size: 28px;
  }

  .section-title {
    font-size: 20px;
  }

  .process-steps {
    flex-direction: column;
  }

  .step-arrow {
    transform: rotate(90deg);
  }
}
</style>