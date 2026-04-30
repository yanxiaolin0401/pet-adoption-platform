<template>
  <div class="profile-page">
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
            <el-menu-item index="/profile">
              <el-icon><User /></el-icon>
              <span>个人信息</span>
            </el-menu-item>
            <el-menu-item index="/adoptions/my">
              <el-icon><Document /></el-icon>
              <span>我的领养</span>
            </el-menu-item>
            <el-menu-item index="/profile/favorites">
              <el-icon><Star /></el-icon>
              <span>我的收藏</span>
            </el-menu-item>
            <el-menu-item index="/profile/posts">
              <el-icon><EditPen /></el-icon>
              <span>我的帖子</span>
            </el-menu-item>
            <el-menu-item index="/profile/preference">
              <el-icon><Setting /></el-icon>
              <span>领养偏好</span>
            </el-menu-item>
            <el-menu-item index="/messages">
              <el-icon><ChatDotRound /></el-icon>
              <span>私信</span>
            </el-menu-item>
            <el-menu-item index="/notifications">
              <el-icon><Bell /></el-icon>
              <span>消息通知</span>
            </el-menu-item>
            <el-menu-item index="/consultation">
              <el-icon><ChatLineRound /></el-icon>
              <span>在线咨询</span>
            </el-menu-item>
            <el-menu-item index="/profile/complaint">
              <el-icon><Warning /></el-icon>
              <span>投诉反馈</span>
            </el-menu-item>
          </el-menu>
        </aside>

        <!-- 右侧内容 -->
        <main class="profile-content">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>个人信息</span>
              </div>
            </template>

            <el-form :model="userInfo" label-width="100px" v-loading="loading">
              <el-form-item label="头像">
                <el-avatar :size="60" :src="userInfo.avatarUrl">
                  {{ userInfo.nickname?.charAt(0) || '用' }}
                </el-avatar>
                <el-upload
                  :show-file-list="false"
                  :before-upload="beforeAvatarUpload"
                  :http-request="uploadAvatar"
                  accept="image/*"
                  style="margin-left: 16px; display: inline-block"
                >
                  <el-button size="small">更换头像</el-button>
                </el-upload>
              </el-form-item>
              <el-form-item label="用户名">
                <el-input v-model="userInfo.username" disabled />
              </el-form-item>
              <el-form-item label="昵称">
                <el-input v-model="userInfo.nickname" placeholder="请输入昵称" />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="userInfo.phone" placeholder="请输入手机号" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="userInfo.email" placeholder="请输入邮箱" />
              </el-form-item>
              <el-form-item label="家庭地址">
                <el-input v-model="userInfo.address" placeholder="请输入家庭地址" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="saveProfile">保存修改</el-button>
                <el-button @click="showPasswordDialog = true">修改密码</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </main>
      </div>
    </div>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="showPasswordDialog" title="修改密码" width="400px">
      <el-form :model="passwordForm" label-width="100px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPasswordDialog = false">取消</el-button>
        <el-button type="primary" @click="changePassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Document, Star, EditPen, Bell, ChatDotRound, ChatLineRound, Warning, Setting } from '@element-plus/icons-vue'
import * as userApi from '@/api/user'
import * as uploadApi from '@/api/upload'

const route = useRoute()
const loading = ref(false)
const showPasswordDialog = ref(false)

const userInfo = ref({
  username: '',
  nickname: '',
  phone: '',
  email: '',
  address: '',
  avatarUrl: '',
  role: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const activeMenu = computed(() => route.path)

const fetchUserInfo = async () => {
  loading.value = true
  try {
    const user = localStorage.getItem('user')
    if (user) {
      userInfo.value = { ...JSON.parse(user) }
    }
    const result = await userApi.getProfile()
    userInfo.value = { ...userInfo.value, ...result }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  } finally {
    loading.value = false
  }
}

const saveProfile = async () => {
  try {
    await userApi.updateProfile(userInfo.value)
    localStorage.setItem('user', JSON.stringify(userInfo.value))
    ElMessage.success('保存成功')
  } catch (error) {
    ElMessage.error('保存失败')
    console.error(error)
  }
}

const changePassword = async () => {
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.error('两次密码不一致')
    return
  }
  try {
    await userApi.changePassword(passwordForm.value)
    ElMessage.success('密码修改成功')
    showPasswordDialog.value = false
    passwordForm.value = { oldPassword: '', newPassword: '', confirmPassword: '' }
  } catch (error) {
    ElMessage.error('密码修改失败')
    console.error(error)
  }
}

const beforeAvatarUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const uploadAvatar = async (options) => {
  try {
    const formData = new FormData()
    formData.append('file', options.file)
    const result = await uploadApi.uploadImage(formData)
    userInfo.value.avatarUrl = result.url
    await userApi.updateProfile(userInfo.value)
    localStorage.setItem('user', JSON.stringify(userInfo.value))
    ElMessage.success('头像更换成功')
  } catch (error) {
    ElMessage.error('头像上传失败')
    console.error(error)
  }
}

onMounted(() => {
  fetchUserInfo()
})
</script>

<style scoped>
.profile-page {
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

@media (max-width: 768px) {
  .profile-layout {
    flex-direction: column;
  }

  .profile-sidebar {
    width: 100%;
  }
}
</style>
