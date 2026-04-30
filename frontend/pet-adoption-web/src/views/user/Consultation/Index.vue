<template>
  <div class="consultation-page">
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
              <span>在线咨询</span>
            </template>

            <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
              <el-form-item label="咨询类型" prop="consultType">
                <el-select v-model="form.consultType" placeholder="请选择咨询类型">
                  <el-option value="ADOPTION" label="领养咨询" />
                  <el-option value="PET_CARE" label="宠物护理" />
                  <el-option value="TECHNICAL" label="技术问题" />
                  <el-option value="OTHER" label="其他" />
                </el-select>
              </el-form-item>
              <el-form-item label="咨询内容" prop="content">
                <el-input
                  v-model="form.content"
                  type="textarea"
                  :rows="5"
                  placeholder="请详细描述您的问题..."
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="submitting" @click="submitForm">
                  提交咨询
                </el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <el-card style="margin-top: var(--space-lg)" v-if="consultations.length > 0">
            <template #header>
              <span>我的咨询记录</span>
            </template>

            <div class="consultation-list">
              <div v-for="item in consultations" :key="item.id" class="consultation-item">
                <div class="item-header">
                  <span class="type-tag">{{ typeText(item.consultType) }}</span>
                  <span class="status-tag" :class="`status-${item.status}`">
                    {{ statusText(item.status) }}
                  </span>
                </div>
                <p class="item-content">{{ item.content }}</p>
                <div class="item-reply" v-if="item.replyContent">
                  <strong>回复：</strong>{{ item.replyContent }}
                </div>
                <span class="item-time">{{ formatDate(item.createdAt) }}</span>
              </div>
            </div>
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
import * as consultationApi from '@/api/consultation'

const route = useRoute()
const submitting = ref(false)
const consultations = ref([])
const formRef = ref(null)
const userInfo = ref({})
const activeMenu = computed(() => route.path)

const form = ref({
  consultType: 'ADOPTION',
  content: ''
})

const rules = {
  consultType: [{ required: true, message: '请选择咨询类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入咨询内容', trigger: 'blur' }]
}

const typeText = (type) => {
  const map = { ADOPTION: '领养咨询', PET_CARE: '宠物护理', TECHNICAL: '技术问题', OTHER: '其他' }
  return map[type] || type
}

const statusText = (status) => {
  const map = { PENDING: '待回复', REPLIED: '已回复', CLOSED: '已关闭' }
  return map[status] || status
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleString('zh-CN')
}

const fetchConsultations = async () => {
  try {
    consultations.value = await consultationApi.getMyConsultations()
  } catch (error) {
    console.error('获取咨询记录失败:', error)
  }
}

const submitForm = async () => {
  try {
    await formRef.value.validate()
  } catch (error) {
    return
  }

  submitting.value = true
  try {
    await consultationApi.createConsultation(form.value)
    ElMessage.success('提交成功，请等待回复')
    form.value = { consultType: 'ADOPTION', content: '' }
    fetchConsultations()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  const user = localStorage.getItem('user')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
  fetchConsultations()
})
</script>

<style scoped>
.consultation-page {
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

.consultation-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-md);
}

.consultation-item {
  background: var(--bg-color);
  border-radius: var(--radius-md);
  padding: var(--space-md);
}

.item-header {
  display: flex;
  gap: var(--space-sm);
  margin-bottom: var(--space-sm);
}

.type-tag {
  padding: 2px 8px;
  background: white;
  border-radius: var(--radius-sm);
  font-size: 12px;
  color: var(--text-secondary);
}

.status-tag {
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  font-size: 12px;
}

.status-PENDING { background: #FFF3E0; color: #F57C00; }
.status-REPLIED { background: #E8F5E9; color: #388E3C; }
.status-CLOSED { background: #F5F5F5; color: #757575; }

.item-content {
  color: var(--text-primary);
  font-size: 14px;
  margin-bottom: var(--space-sm);
}

.item-reply {
  background: white;
  padding: var(--space-sm);
  border-radius: var(--radius-sm);
  color: var(--text-secondary);
  font-size: 13px;
  margin-bottom: var(--space-sm);
}

.item-time {
  color: var(--text-tertiary);
  font-size: 12px;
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