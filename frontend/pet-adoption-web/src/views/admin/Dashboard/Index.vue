<!--
  管理后台数据看板
  展示平台统计数据和图表

  @author sunhui
  @since 1.0.0
-->
<template>
  <AdminLayout>
    <div class="dashboard-page">
      <h1 class="page-title">数据看板</h1>

      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon pets">🐱</div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.totalPets || 0 }}</span>
            <span class="stat-label">宠物总数</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon available">✅</div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.availablePets || 0 }}</span>
            <span class="stat-label">可领养</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon adopted">🏠</div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.adoptedPets || 0 }}</span>
            <span class="stat-label">已领养</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon users">👥</div>
          <div class="stat-info">
            <span class="stat-value">{{ stats.totalUsers || 0 }}</span>
            <span class="stat-label">注册用户</span>
          </div>
        </div>
      </div>

      <div class="stats-grid second-row">
        <div class="stat-card">
          <div class="stat-icon pending">📋</div>
          <div class="stat-info">
            <span class="stat-value">{{ adoptionStats.pending || 0 }}</span>
            <span class="stat-label">待审核申请</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon approved">✓</div>
          <div class="stat-info">
            <span class="stat-value">{{ adoptionStats.approved || 0 }}</span>
            <span class="stat-label">已通过申请</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon articles">📰</div>
          <div class="stat-info">
            <span class="stat-value">{{ contentStats.articles || 0 }}</span>
            <span class="stat-label">资讯文章</span>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon posts">💬</div>
          <div class="stat-info">
            <span class="stat-value">{{ contentStats.posts || 0 }}</span>
            <span class="stat-label">论坛帖子</span>
          </div>
        </div>
      </div>

      <div class="dashboard-row">
        <div class="chart-section">
          <h2>宠物物种分布</h2>
          <div ref="speciesChartRef" class="chart-container"></div>
        </div>

        <div class="chart-section">
          <h2>领养状态分布</h2>
          <div ref="adoptionChartRef" class="chart-container"></div>
        </div>
      </div>

      <div class="dashboard-row">
        <div class="quick-actions">
          <h2>快捷操作</h2>
          <div class="actions-grid">
            <router-link to="/admin/pets/add" class="action-btn">
              <el-icon><Plus /></el-icon>
              添加宠物
            </router-link>
            <router-link to="/admin/adoptions" class="action-btn">
              <el-icon><Document /></el-icon>
              审核申请
            </router-link>
            <router-link to="/admin/articles/add" class="action-btn">
              <el-icon><Edit /></el-icon>
              发布资讯
            </router-link>
            <router-link to="/admin/consultations" class="action-btn">
              <el-icon><Service /></el-icon>
              回复咨询
            </router-link>
          </div>
        </div>

        <div class="pending-section">
          <h2>待处理事项</h2>
          <div class="pending-list">
            <div class="pending-item" @click="$router.push('/admin/adoptions')">
              <span class="pending-count">{{ adoptionStats.pending || 0 }}</span>
              <span class="pending-label">领养申请待审核</span>
            </div>
            <div class="pending-item" @click="$router.push('/admin/consultations')">
              <span class="pending-count">{{ pendingConsultations || 0 }}</span>
              <span class="pending-label">咨询待回复</span>
            </div>
            <div class="pending-item" @click="$router.push('/admin/complaints')">
              <span class="pending-count">{{ pendingComplaints || 0 }}</span>
              <span class="pending-label">投诉待处理</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import AdminLayout from '@/components/admin/AdminLayout.vue'
import { Plus, Document, Edit, Service } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import * as petApi from '@/api/pet'
import * as adoptionApi from '@/api/adoption'
import * as articleApi from '@/api/article'
import * as postApi from '@/api/post'
import * as consultationApi from '@/api/consultation'
import * as complaintApi from '@/api/complaint'

const stats = ref({})
const adoptionStats = ref({})
const contentStats = ref({})
const pendingConsultations = ref(0)
const pendingComplaints = ref(0)

// 图表引用
const speciesChartRef = ref(null)
const adoptionChartRef = ref(null)
let speciesChart = null
let adoptionChart = null

const fetchStats = async () => {
  try {
    stats.value = await petApi.getPetStats()
  } catch (error) {
    console.error('获取统计失败:', error)
  }
}

const fetchAdoptionStats = async () => {
  try {
    adoptionStats.value = await adoptionApi.getAdminAdoptionStats()
  } catch (error) {
    console.error('获取领养统计失败:', error)
  }
}

const fetchContentStats = async () => {
  try {
    const articles = await articleApi.getAllArticles({ page: 1, size: 1 })
    const posts = await postApi.getPostList({ page: 1, size: 1 })
    contentStats.value = {
      articles: articles.totalElements || 0,
      posts: posts.totalElements || 0
    }
  } catch (error) {
    console.error('获取内容统计失败:', error)
  }
}

const fetchPendingItems = async () => {
  try {
    const consultations = await consultationApi.getAllConsultations({ page: 1, size: 1, status: 'PENDING' })
    pendingConsultations.value = consultations.totalElements || 0

    const complaints = await complaintApi.getAllComplaints({ page: 1, size: 1, status: 'PENDING' })
    pendingComplaints.value = complaints.totalElements || 0
  } catch (error) {
    console.error('获取待处理事项失败:', error)
  }
}

// 初始化图表
const initCharts = () => {
  // 物种分布饼图
  if (speciesChartRef.value) {
    speciesChart = echarts.init(speciesChartRef.value)
    speciesChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0 },
      color: ['#FF8C9E', '#87CEEB', '#98FB98'],
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
        data: [
          { value: stats.value.catCount || 24, name: '猫咪' },
          { value: stats.value.dogCount || 24, name: '狗狗' },
          { value: stats.value.otherCount || 0, name: '其他' }
        ]
      }]
    })
  }

  // 领养状态饼图
  if (adoptionChartRef.value) {
    adoptionChart = echarts.init(adoptionChartRef.value)
    adoptionChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { bottom: 0 },
      color: ['#67C23A', '#E6A23C', '#909399'],
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
        data: [
          { value: stats.value.availablePets || 0, name: '可领养' },
          { value: stats.value.pendingPets || 0, name: '审核中' },
          { value: stats.value.adoptedPets || 0, name: '已领养' }
        ]
      }]
    })
  }
}

// 窗口大小变化时重绘图表
const handleResize = () => {
  speciesChart?.resize()
  adoptionChart?.resize()
}

onMounted(() => {
  fetchStats()
  fetchAdoptionStats()
  fetchContentStats()
  fetchPendingItems()
  setTimeout(initCharts, 500)
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  speciesChart?.dispose()
  adoptionChart?.dispose()
})
</script>

<style scoped>
.dashboard-page {
  max-width: 1400px;
}

.page-title {
  color: var(--text-primary);
  margin-bottom: var(--space-xl);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: var(--space-lg);
  margin-bottom: var(--space-lg);
}

.stats-grid.second-row {
  margin-bottom: var(--space-2xl);
}

.stat-card {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--space-lg);
  display: flex;
  align-items: center;
  gap: var(--space-lg);
  box-shadow: var(--shadow-sm);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.stat-icon.pets { background: #E3F2FD; }
.stat-icon.available { background: #E8F5E9; }
.stat-icon.adopted { background: #FFF3E0; }
.stat-icon.users { background: #F3E5F5; }
.stat-icon.pending { background: #FCE4EC; }
.stat-icon.approved { background: #E8F5E9; }
.stat-icon.articles { background: #E3F2FD; }
.stat-icon.posts { background: #FFF8E1; }

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: var(--text-primary);
}

.stat-label {
  color: var(--text-secondary);
  font-size: 14px;
}

.dashboard-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-lg);
}

.chart-section {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--space-xl);
  box-shadow: var(--shadow-sm);
}

.chart-section h2 {
  color: var(--text-primary);
  margin-bottom: var(--space-lg);
}

.chart-container {
  height: 250px;
}

.quick-actions,
.pending-section {
  background: white;
  border-radius: var(--radius-lg);
  padding: var(--space-xl);
  box-shadow: var(--shadow-sm);
}

.quick-actions h2,
.pending-section h2 {
  color: var(--text-primary);
  margin-bottom: var(--space-lg);
}

.actions-grid {
  display: flex;
  gap: var(--space-md);
  flex-wrap: wrap;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md) var(--space-xl);
  background: var(--bg-color);
  border-radius: var(--radius-md);
  color: var(--text-primary);
  transition: all 0.3s;
}

.action-btn:hover {
  background: var(--primary-color);
  color: white;
}

.pending-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.pending-item {
  display: flex;
  align-items: center;
  gap: var(--space-md);
  padding: var(--space-md);
  background: var(--bg-color);
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: all 0.3s;
}

.pending-item:hover {
  background: #FFF0F3;
}

.pending-count {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--primary-color);
  color: white;
  border-radius: 50%;
  font-weight: bold;
}

.pending-label {
  color: var(--text-primary);
}

@media (max-width: 768px) {
  .dashboard-row {
    grid-template-columns: 1fr;
  }
}
</style>