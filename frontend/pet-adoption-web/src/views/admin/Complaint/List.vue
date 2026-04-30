<template>
  <AdminLayout>
    <div class="admin-complaints-page">
      <h1>投诉管理</h1>

      <div class="filter-bar">
        <el-radio-group v-model="filterStatus" @change="fetchList">
          <el-radio-button value="">全部</el-radio-button>
          <el-radio-button value="PENDING">待处理</el-radio-button>
          <el-radio-button value="REPLIED">已回复</el-radio-button>
        </el-radio-group>
      </div>

      <div class="complaints-table" v-loading="loading">
        <el-table :data="list" stripe>
          <el-table-column prop="userName" label="用户" width="120" />
          <el-table-column prop="userPhone" label="电话" width="130" />
          <el-table-column label="类型" width="120">
            <template #default="{ row }">{{ typeText(row.complaintType) }}</template>
          </el-table-column>
          <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="时间" width="160">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" fixed="right" width="120">
            <template #default="{ row }">
              <el-button size="small" @click="showReplyDialog(row)">处理</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <div class="pagination">
        <el-pagination v-model:current-page="currentPage" :page-size="pageSize" :total="totalElements" layout="total, prev, pager, next" @current-change="fetchList" />
      </div>
    </div>

    <el-dialog v-model="replyVisible" title="处理投诉" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="用户">{{ currentItem?.userName }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ typeText(currentItem?.complaintType) }}</el-descriptions-item>
        <el-descriptions-item label="内容">{{ currentItem?.content }}</el-descriptions-item>
      </el-descriptions>
      <el-input v-model="replyContent" type="textarea" :rows="4" placeholder="请输入处理意见..." style="margin-top: 16px" />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </AdminLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import AdminLayout from '@/components/admin/AdminLayout.vue'
import * as complaintApi from '@/api/complaint'

const loading = ref(false)
const submitting = ref(false)
const list = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const totalElements = ref(0)
const filterStatus = ref('')

const replyVisible = ref(false)
const currentItem = ref(null)
const replyContent = ref('')

const typeText = (type) => ({ ADOPTION_ISSUE: '领养问题', PET_ABUSE: '虐待动物', SERVICE_COMPLAINT: '服务投诉', OTHER: '其他' }[type] || type)
const statusText = (status) => ({ PENDING: '待处理', REPLIED: '已回复', CLOSED: '已关闭' }[status] || status)
const statusType = (status) => ({ PENDING: 'warning', REPLIED: 'success', CLOSED: 'info' }[status] || 'info')
const formatTime = (dateString) => dateString ? new Date(dateString).toLocaleString('zh-CN') : ''

const fetchList = async () => {
  loading.value = true
  try {
    const result = await complaintApi.getAllComplaints({ page: currentPage.value, size: pageSize.value, status: filterStatus.value || undefined })
    list.value = result.content || []
    totalElements.value = result.totalElements || 0
  } catch (error) { console.error(error) }
  finally { loading.value = false }
}

const showReplyDialog = (item) => {
  currentItem.value = item
  replyContent.value = item.replyContent || ''
  replyVisible.value = true
}

const submitReply = async () => {
  if (!replyContent.value.trim()) { ElMessage.warning('请输入处理意见'); return }
  submitting.value = true
  try {
    await complaintApi.replyComplaint(currentItem.value.id, replyContent.value)
    ElMessage.success('回复成功')
    replyVisible.value = false
    fetchList()
  } catch (error) { console.error(error) }
  finally { submitting.value = false }
}

onMounted(() => fetchList())
</script>

<style scoped>
.admin-complaints-page { max-width: 1200px; }
.admin-complaints-page h1 { color: var(--text-primary); margin-bottom: var(--space-xl); }
.filter-bar { margin-bottom: var(--space-lg); }
.pagination { display: flex; justify-content: center; margin-top: var(--space-lg); }
</style>