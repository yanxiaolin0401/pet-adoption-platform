<template>
  <AdminLayout>
    <div class="admin-adoptions-page">
      <div class="page-header">
        <h1>领养申请管理</h1>
      <div class="stats-cards" v-if="stats">
        <div class="stat-card pending">
          <span class="stat-value">{{ stats.pending || 0 }}</span>
          <span class="stat-label">待审核</span>
        </div>
        <div class="stat-card approved">
          <span class="stat-value">{{ stats.approved || 0 }}</span>
          <span class="stat-label">已通过</span>
        </div>
        <div class="stat-card rejected">
          <span class="stat-value">{{ stats.rejected || 0 }}</span>
          <span class="stat-label">已拒绝</span>
        </div>
      </div>
    </div>

    <div class="filter-bar">
      <el-radio-group v-model="filterStatus" @change="handleFilterChange">
        <el-radio-button value="">全部</el-radio-button>
        <el-radio-button value="PENDING">待审核</el-radio-button>
        <el-radio-button value="APPROVED">已通过</el-radio-button>
        <el-radio-button value="REJECTED">已拒绝</el-radio-button>
      </el-radio-group>
    </div>

    <div class="adoptions-table" v-loading="loading">
      <el-table :data="adoptions" stripe style="width: 100%">
        <el-table-column prop="applicationNo" label="申请编号" width="180" />
        <el-table-column label="宠物信息" width="200">
          <template #default="{ row }">
            <div class="pet-cell">
              <img :src="row.petCoverImage" :alt="row.petName" class="pet-thumb" />
              <span>{{ row.petName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="applicantName" label="申请人" width="120" />
        <el-table-column prop="applicantPhone" label="联系电话" width="130" />
        <el-table-column label="住房类型" width="100">
          <template #default="{ row }">
            {{ housingTypeText(row.housingType) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.applicationStatus)" size="small">
              {{ statusText(row.applicationStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看</el-button>
            <el-button
              v-if="row.applicationStatus === 'PENDING'"
              size="small"
              type="primary"
              @click="showReviewDialog(row, 'approve')"
            >
              审核
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="totalElements"
        layout="total, prev, pager, next"
        @current-change="fetchAdoptions"
      />
    </div>

    <el-dialog v-model="detailVisible" title="申请详情" width="700px">
      <div class="detail-content" v-if="currentDetail">
        <div class="detail-section">
          <h4>宠物信息</h4>
          <div class="pet-detail">
            <img :src="currentDetail.petCoverImage" :alt="currentDetail.petName" />
            <div class="pet-info">
              <p><strong>名称：</strong>{{ currentDetail.petName }}</p>
              <p><strong>品种：</strong>{{ currentDetail.petSpecies }}</p>
            </div>
          </div>
        </div>

        <div class="detail-section">
          <h4>申请人信息</h4>
          <el-descriptions :column="2" border>
            <el-descriptions-item label="姓名">{{ currentDetail.applicantName }}</el-descriptions-item>
            <el-descriptions-item label="电话">{{ currentDetail.applicantPhone }}</el-descriptions-item>
            <el-descriptions-item label="住房类型">{{ housingTypeText(currentDetail.housingType) }}</el-descriptions-item>
            <el-descriptions-item label="申请时间">{{ formatTime(currentDetail.createdAt) }}</el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-section">
          <h4>申请理由</h4>
          <p class="reason-text">{{ currentDetail.applicationReason }}</p>
        </div>

        <div class="detail-section" v-if="currentDetail.housingDescription">
          <h4>住房描述</h4>
          <p class="reason-text">{{ currentDetail.housingDescription }}</p>
        </div>

        <div class="detail-section">
          <h4>身份证照片</h4>
          <div class="id-cards">
            <div class="id-card-item">
              <p>正面</p>
              <img :src="currentDetail.idCardFrontUrl" alt="身份证正面" />
            </div>
            <div class="id-card-item">
              <p>反面</p>
              <img :src="currentDetail.idCardBackUrl" alt="身份证反面" />
            </div>
          </div>
        </div>

        <div class="detail-section" v-if="currentDetail.reviewNotes">
          <h4>审核意见</h4>
          <p class="reason-text">{{ currentDetail.reviewNotes }}</p>
        </div>
      </div>

      <template #footer v-if="currentDetail?.applicationStatus === 'PENDING'">
        <el-button @click="detailVisible = false">取消</el-button>
        <el-button type="danger" @click="showReviewDialog(currentDetail, 'reject')">拒绝</el-button>
        <el-button type="primary" @click="showReviewDialog(currentDetail, 'approve')">通过</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="reviewVisible" :title="reviewType === 'approve' ? '审核通过' : '审核拒绝'" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="审核意见">
          <el-input
            v-model="reviewForm.reviewNotes"
            type="textarea"
            :rows="4"
            :placeholder="reviewType === 'approve' ? '请填写审核意见（可选）' : '请填写拒绝原因'"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button
          :type="reviewType === 'approve' ? 'primary' : 'danger'"
          :loading="submitting"
          @click="submitReview"
        >
          确认{{ reviewType === 'approve' ? '通过' : '拒绝' }}
        </el-button>
      </template>
    </el-dialog>
    </div>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import AdminLayout from '@/components/admin/AdminLayout.vue'
import * as adoptionApi from '@/api/adoption'

const loading = ref(false)
const submitting = ref(false)
const adoptions = ref([])
const stats = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const totalElements = ref(0)
const filterStatus = ref('')

const detailVisible = ref(false)
const currentDetail = ref(null)

const reviewVisible = ref(false)
const reviewType = ref('approve')
const reviewForm = ref({
  reviewNotes: ''
})
const reviewingApplication = ref(null)

const statusText = (status) => {
  const map = { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已拒绝' }
  return map[status] || status
}

const statusType = (status) => {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

const housingTypeText = (type) => {
  const map = { OWNED: '自有住房', RENTED: '租房', OTHER: '其他' }
  return map[type] || type
}

const formatTime = (dateString) => {
  if (!dateString) return ''
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

const fetchAdoptions = async () => {
  loading.value = true
  try {
    const result = await adoptionApi.getAllAdoptions({
      page: currentPage.value,
      size: pageSize.value,
      status: filterStatus.value || undefined
    })
    adoptions.value = result.content || []
    totalElements.value = result.totalElements || 0
  } catch (error) {
    console.error('获取申请列表失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    stats.value = await adoptionApi.getAdminAdoptionStats()
  } catch (error) {
    console.error('获取统计失败:', error)
  }
}

const handleFilterChange = () => {
  currentPage.value = 1
  fetchAdoptions()
}

const viewDetail = async (item) => {
  try {
    currentDetail.value = await adoptionApi.getAdminAdoptionById(item.id)
    detailVisible.value = true
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

const showReviewDialog = (item, type) => {
  reviewingApplication.value = item
  reviewType.value = type
  reviewForm.value.reviewNotes = ''
  reviewVisible.value = true
}

const submitReview = async () => {
  if (reviewType.value === 'reject' && !reviewForm.value.reviewNotes) {
    ElMessage.warning('请填写拒绝原因')
    return
  }

  submitting.value = true
  try {
    if (reviewType.value === 'approve') {
      await adoptionApi.approveAdoption(reviewingApplication.value.id, reviewForm.value.reviewNotes)
      ElMessage.success('审核通过')
    } else {
      await adoptionApi.rejectAdoption(reviewingApplication.value.id, reviewForm.value.reviewNotes)
      ElMessage.success('已拒绝申请')
    }
    reviewVisible.value = false
    detailVisible.value = false
    fetchAdoptions()
    fetchStats()
  } catch (error) {
    console.error('审核失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  fetchAdoptions()
  fetchStats()
})
</script>

<style scoped>
.admin-adoptions-page {
  padding: var(--space-lg);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-xl);
  flex-wrap: wrap;
  gap: var(--space-lg);
}

.page-header h1 {
  color: var(--text-primary);
}

.stats-cards {
  display: flex;
  gap: var(--space-md);
}

.stat-card {
  padding: var(--space-md) var(--space-lg);
  border-radius: var(--radius-md);
  text-align: center;
  min-width: 100px;
}

.stat-card.pending {
  background: #FFF3E0;
}

.stat-card.approved {
  background: #E8F5E9;
}

.stat-card.rejected {
  background: #FFEBEE;
}

.stat-value {
  display: block;
  font-size: 24px;
  font-weight: bold;
}

.stat-card.pending .stat-value {
  color: #FF9800;
}

.stat-card.approved .stat-value {
  color: #4CAF50;
}

.stat-card.rejected .stat-value {
  color: #F44336;
}

.stat-label {
  font-size: 13px;
  color: var(--text-secondary);
}

.filter-bar {
  margin-bottom: var(--space-lg);
}

.pet-cell {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.pet-thumb {
  width: 40px;
  height: 40px;
  object-fit: cover;
  border-radius: var(--radius-sm);
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: var(--space-lg);
}

.detail-content {
  max-height: 60vh;
  overflow-y: auto;
}

.detail-section {
  margin-bottom: var(--space-lg);
}

.detail-section h4 {
  color: var(--text-primary);
  margin-bottom: var(--space-md);
  padding-bottom: var(--space-sm);
  border-bottom: 1px solid var(--border-light);
}

.pet-detail {
  display: flex;
  gap: var(--space-lg);
  align-items: center;
}

.pet-detail img {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: var(--radius-md);
}

.pet-info p {
  margin-bottom: var(--space-xs);
  color: var(--text-secondary);
}

.reason-text {
  color: var(--text-secondary);
  line-height: 1.6;
  background: var(--bg-color);
  padding: var(--space-md);
  border-radius: var(--radius-md);
}

.id-cards {
  display: flex;
  gap: var(--space-xl);
}

.id-card-item p {
  color: var(--text-secondary);
  margin-bottom: var(--space-sm);
}

.id-card-item img {
  width: 240px;
  height: 150px;
  object-fit: cover;
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color);
}
</style>
