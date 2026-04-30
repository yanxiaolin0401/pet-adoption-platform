<template>
  <div class="complaint-page">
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
              <span>投诉反馈</span>
            </template>

            <!-- 提交投诉表单 -->
            <el-form ref="formRef" :model="formData" :rules="rules" label-width="100px">
              <el-form-item label="投诉类型" prop="complaintType">
                <el-select v-model="formData.complaintType" placeholder="请选择投诉类型">
                  <el-option label="领养问题" value="ADOPTION_ISSUE" />
                  <el-option label="宠物虐待举报" value="PET_ABUSE" />
                  <el-option label="服务投诉" value="SERVICE_COMPLAINT" />
                  <el-option label="其他问题" value="OTHER" />
                </el-select>
              </el-form-item>
              <el-form-item label="投诉内容" prop="content">
                <el-input
                  v-model="formData.content"
                  type="textarea"
                  :rows="5"
                  placeholder="请详细描述您的问题或投诉内容"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="loading" @click="submitComplaint">提交投诉</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <!-- 我的投诉记录 -->
          <el-card style="margin-top: var(--space-lg)">
            <template #header>
              <span>我的投诉记录</span>
            </template>

            <el-table :data="complaints" stripe v-loading="listLoading">
              <el-table-column label="类型" width="120">
                <template #default="{ row }">
                  {{ complaintTypeText(row.complaintType) }}
                </template>
              </el-table-column>
              <el-table-column prop="content" label="内容" show-overflow-tooltip />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.status === 'PENDING' ? 'warning' : 'success'" size="small">
                    {{ row.status === 'PENDING' ? '待处理' : '已处理' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="reply" label="回复" show-overflow-tooltip />
              <el-table-column label="提交时间" width="160">
                <template #default="{ row }">
                  {{ formatTime(row.createdAt) }}
                </template>
              </el-table-column>
            </el-table>

            <el-empty v-if="!listLoading && complaints.length === 0" description="暂无投诉记录" />
          </el-card>
        </main>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Document, Star, EditPen, Bell, ChatDotRound, ChatLineRound, Warning, Setting } from '@element-plus/icons-vue'
import * as complaintApi from '@/api/complaint'

const route = useRoute()
const loading = ref(false)
const listLoading = ref(false)
const formRef = ref()

const userInfo = ref({})
const complaints = ref([])
const activeMenu = computed(() => route.path)

const formData = ref({
  complaintType: 'SERVICE_COMPLAINT',
  content: ''
})

const rules = {
  complaintType: [{ required: true, message: '请选择投诉类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入投诉内容', trigger: 'blur' }]
}

const formatTime = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

const complaintTypeText = (type) => {
  const map = {
    'ADOPTION_ISSUE': '领养问题',
    'PET_ABUSE': '宠物虐待举报',
    'SERVICE_COMPLAINT': '服务投诉',
    'OTHER': '其他问题'
  }
  return map[type] || type
}

const submitComplaint = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    await complaintApi.createComplaint(formData.value)
    ElMessage.success('投诉提交成功')
    formData.value = { complaintType: 'SERVICE_COMPLAINT', content: '' }
    fetchComplaints()
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const fetchComplaints = async () => {
  listLoading.value = true
  try {
    const result = await complaintApi.getMyComplaints()
    complaints.value = result.content || result || []
  } catch (error) {
    console.error(error)
  } finally {
    listLoading.value = false
  }
}

onMounted(() => {
  const user = localStorage.getItem('user')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
  fetchComplaints()
})
</script>

<style scoped>
.complaint-page {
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

@media (max-width: 768px) {
  .profile-layout {
    flex-direction: column;
  }

  .profile-sidebar {
    width: 100%;
  }
}
</style>