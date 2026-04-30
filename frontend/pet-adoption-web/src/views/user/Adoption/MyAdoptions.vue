<template>
  <div class="my-adoptions-page">
    <div class="container">
      <div class="profile-layout">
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

        <main class="profile-content">
          <el-card>
            <template #header>
              <span>我的领养申请</span>
            </template>

            <div v-if="stats" class="stats-bar">
              <div class="stat-item"><span class="stat-value">{{ stats.pending || 0 }}</span><span class="stat-label">待审核</span></div>
              <div class="stat-item"><span class="stat-value">{{ stats.approved || 0 }}</span><span class="stat-label">已通过</span></div>
              <div class="stat-item"><span class="stat-value">{{ stats.rejected || 0 }}</span><span class="stat-label">已拒绝</span></div>
              <div class="stat-item"><span class="stat-value">{{ stats.cancelled || 0 }}</span><span class="stat-label">已取消</span></div>
            </div>

            <div class="adoptions-list" v-loading="loading">
              <div v-if="adoptions.length === 0 && !loading" class="empty-state">
                <el-empty description="暂无领养申请">
                  <el-button type="primary" @click="goToPets">去领养</el-button>
                </el-empty>
              </div>

              <div v-for="item in adoptions" :key="item.id" class="adoption-card" @click="viewDetail(item)">
                <div class="pet-image">
                  <img :src="item.petCoverImage || '/placeholder-pet.jpg'" :alt="item.petName" />
                </div>

                <div class="adoption-info">
                  <div class="info-header">
                    <h3 class="pet-name">{{ item.petName }}</h3>
                    <span class="status-tag" :class="`status-${item.applicationStatus}`">
                      {{ statusText(item.applicationStatus) }}
                    </span>
                  </div>
                  <p class="application-no">申请编号：{{ item.applicationNo }}</p>
                  <p class="apply-time">{{ formatTime(item.createdAt) }} 提交</p>
                  <p class="reason-preview">{{ item.applicationReason || '-' }}</p>
                </div>

                <div class="adoption-actions">
                  <el-button size="small" @click.stop="viewDetail(item)">详情</el-button>
                  <el-button
                    v-if="item.applicationStatus === 'PENDING'"
                    size="small"
                    type="danger"
                    plain
                    @click.stop="cancelApplication(item)"
                  >
                    取消
                  </el-button>
                  <el-button
                    v-if="item.applicationStatus === 'APPROVED'"
                    size="small"
                    type="success"
                    plain
                    @click.stop="openAgreement(item)"
                  >
                    查看协议
                  </el-button>
                </div>
              </div>
            </div>

            <div v-if="totalPages > 1" class="pagination">
              <el-pagination
                v-model:current-page="currentPage"
                :page-size="pageSize"
                :total="totalElements"
                layout="prev, pager, next"
                @current-change="fetchAdoptions"
              />
            </div>
          </el-card>
        </main>
      </div>
    </div>

    <el-dialog v-model="detailVisible" title="申请详情" width="680px">
      <div v-if="currentDetail" class="detail-content">
        <div class="detail-header">
          <img :src="currentDetail.petCoverImage" :alt="currentDetail.petName" class="detail-pet-image" />
          <div>
            <h3>{{ currentDetail.petName }}</h3>
            <p>申请编号：{{ currentDetail.applicationNo }}</p>
          </div>
        </div>

        <el-divider />

        <el-descriptions :column="1" border>
          <el-descriptions-item label="状态">
            <el-tag :type="statusType(currentDetail.applicationStatus)">
              {{ statusText(currentDetail.applicationStatus) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="申请理由">{{ currentDetail.applicationReason }}</el-descriptions-item>
          <el-descriptions-item label="住房情况">{{ housingTypeText(currentDetail.housingType) }}</el-descriptions-item>
          <el-descriptions-item v-if="currentDetail.housingDescription" label="住房说明">
            {{ currentDetail.housingDescription }}
          </el-descriptions-item>
          <el-descriptions-item label="领取方式">{{ deliveryMethodText(currentDetail.deliveryMethod) }}</el-descriptions-item>
          <el-descriptions-item
            v-if="currentDetail.deliveryMethod === 'EXPRESS' && currentDetail.deliveryAddress"
            label="收货地址"
          >
            {{ currentDetail.deliveryAddress }}
          </el-descriptions-item>
          <el-descriptions-item v-if="currentDetail.cancelReason" label="取消原因">
            {{ currentDetail.cancelReason }}
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ formatFullTime(currentDetail.createdAt) }}</el-descriptions-item>
          <el-descriptions-item v-if="currentDetail.reviewNotes" label="审核备注">
            {{ currentDetail.reviewNotes }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>

    <el-dialog v-model="agreementVisible" title="领养协议" width="760px">
      <iframe
        src="/agreement.html"
        class="agreement-iframe"
        frameborder="0"
      ></iframe>
      <div class="agreement-footer">
        <el-button type="primary" @click="agreementVisible = false">我已阅读</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Document, Star, EditPen, Bell, ChatDotRound, ChatLineRound, Warning, Setting } from '@element-plus/icons-vue'
import { auth } from '@/utils/auth'
import * as adoptionApi from '@/api/adoption'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const adoptions = ref([])
const stats = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)
const userInfo = ref({})
const activeMenu = computed(() => route.path)

const detailVisible = ref(false)
const currentDetail = ref(null)
const agreementVisible = ref(false)

const statusText = (status) => {
  const map = { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已拒绝', CANCELLED: '已取消' }
  return map[status] || status
}

const statusType = (status) => {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', CANCELLED: 'info' }
  return map[status] || 'info'
}

const housingTypeText = (type) => {
  const map = { OWNED: '自有住房', RENTED: '租房', OTHER: '其他' }
  return map[type] || type
}

const deliveryMethodText = (type) => {
  const map = { SELF_PICKUP: '自取', EXPRESS: '快递配送' }
  return map[type] || type || '-'
}

const formatTime = (dateString) => (dateString ? new Date(dateString).toLocaleDateString('zh-CN') : '')
const formatFullTime = (dateString) => (dateString ? new Date(dateString).toLocaleString('zh-CN') : '')

const fetchAdoptions = async () => {
  loading.value = true
  try {
    const result = await adoptionApi.getMyAdoptions({ page: currentPage.value, size: pageSize.value })
    adoptions.value = result.content || []
    totalPages.value = result.totalPages || 0
    totalElements.value = result.totalElements || 0
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  stats.value = await adoptionApi.getAdoptionStats()
}

const viewDetail = async (item) => {
  currentDetail.value = await adoptionApi.getAdoptionById(item.id)
  detailVisible.value = true
}

const cancelApplication = async (item) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入取消原因（选填，最多100字）', '取消申请', {
      confirmButtonText: '确定',
      cancelButtonText: '返回',
      inputValidator: (val) => (val && val.length > 100 ? '最多100个字符' : true)
    })

    await adoptionApi.cancelAdoption(item.id, value || '')
    ElMessage.success('申请已取消')

    if (currentDetail.value?.id === item.id) {
      currentDetail.value = await adoptionApi.getAdoptionById(item.id)
    }
    await Promise.all([fetchAdoptions(), fetchStats()])
  } catch (error) {
    if (error === 'cancel' || error === 'close') return
  }
}

const openAgreement = () => {
  agreementVisible.value = true
}

const goToPets = () => router.push('/pets')

onMounted(async () => {
  if (!auth.isLogin()) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  const user = localStorage.getItem('user')
  if (user) userInfo.value = JSON.parse(user)
  await Promise.all([fetchAdoptions(), fetchStats()])
})
</script>

<style scoped>
.my-adoptions-page { min-height: calc(100vh - 60px); background: var(--bg-color); padding: var(--space-xl) 0; }
.profile-layout { display: flex; gap: var(--space-xl); }
.profile-sidebar { width: 240px; flex-shrink: 0; }
.user-card { background: #fff; border-radius: var(--radius-lg); padding: var(--space-xl); text-align: center; margin-bottom: var(--space-md); box-shadow: var(--shadow-sm); }
.user-role { color: var(--text-tertiary); font-size: 14px; }
.profile-content { flex: 1; min-width: 0; }
.stats-bar { display: grid; grid-template-columns: repeat(4, minmax(0, 1fr)); gap: var(--space-md); margin-bottom: var(--space-lg); padding: var(--space-md); background: var(--bg-color); border-radius: var(--radius-md); }
.stat-item { display: flex; flex-direction: column; align-items: center; }
.stat-value { font-size: 26px; font-weight: 700; color: var(--primary-color); }
.stat-label { color: var(--text-secondary); font-size: 13px; }
.adoptions-list { display: flex; flex-direction: column; gap: var(--space-md); }
.adoption-card { display: flex; gap: var(--space-md); padding: var(--space-md); background: var(--bg-color); border-radius: var(--radius-md); cursor: pointer; }
.pet-image { width: 100px; height: 100px; flex-shrink: 0; border-radius: var(--radius-md); overflow: hidden; }
.pet-image img { width: 100%; height: 100%; object-fit: cover; }
.adoption-info { flex: 1; min-width: 0; }
.info-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: var(--space-xs); }
.status-tag { padding: 2px 10px; border-radius: var(--radius-full); font-size: 12px; font-weight: 500; }
.status-PENDING { background: #fff3e0; color: #ff9800; }
.status-APPROVED { background: #e8f5e9; color: #4caf50; }
.status-REJECTED { background: #ffebee; color: #f44336; }
.status-CANCELLED { background: #eceff1; color: #607d8b; }
.application-no { color: var(--text-tertiary); font-size: 12px; margin-bottom: 2px; }
.apply-time { color: var(--text-secondary); font-size: 13px; margin-bottom: var(--space-xs); }
.reason-preview { color: var(--text-tertiary); font-size: 12px; display: -webkit-box; overflow: hidden; -webkit-box-orient: vertical; -webkit-line-clamp: 2; }
.adoption-actions { display: flex; flex-direction: column; gap: 8px; justify-content: center; }
.pagination { display: flex; justify-content: center; margin-top: var(--space-lg); }
.detail-content { padding: var(--space-md); }
.detail-header { display: flex; align-items: center; gap: var(--space-lg); }
.detail-pet-image { width: 100px; height: 100px; object-fit: cover; border-radius: var(--radius-md); }
.agreement-iframe { width: 100%; height: 60vh; border-radius: var(--radius-md); }
.agreement-footer { display: flex; justify-content: center; margin-top: var(--space-md); }
</style>
