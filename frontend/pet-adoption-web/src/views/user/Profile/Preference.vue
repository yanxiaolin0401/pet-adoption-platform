<template>
  <div class="preference-page">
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
              <div class="card-header">
                <span>领养偏好设置</span>
              </div>
            </template>

            <el-form :model="preference" label-width="100px" v-loading="loading">
              <el-form-item label="偏好物种">
                <el-select v-model="preference.preferredSpecies" placeholder="不限" clearable style="width: 200px">
                  <el-option label="猫" value="CAT" />
                  <el-option label="狗" value="DOG" />
                  <el-option label="其他" value="OTHER" />
                </el-select>
              </el-form-item>
              <el-form-item label="偏好品种">
                <el-input v-model="preference.preferredBreed" placeholder="如：布偶猫、金毛等" style="width: 300px" />
              </el-form-item>
              <el-form-item label="年龄范围">
                <div style="display: flex; align-items: center; gap: 10px">
                  <el-input-number v-model="preference.preferredMinAge" :min="0" :max="20" placeholder="最小年龄" style="width: 150px" />
                  <span>至</span>
                  <el-input-number v-model="preference.preferredMaxAge" :min="0" :max="20" placeholder="最大年龄" style="width: 150px" />
                  <span style="color: #999">岁</span>
                </div>
              </el-form-item>
              <el-form-item label="偏好性别">
                <el-select v-model="preference.preferredGender" placeholder="不限" clearable style="width: 200px">
                  <el-option label="公" value="MALE" />
                  <el-option label="母" value="FEMALE" />
                  <el-option label="不限" value="ANY" />
                </el-select>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="savePreference" :loading="saving">保存偏好</el-button>
                <el-button @click="resetPreference">重置</el-button>
              </el-form-item>
            </el-form>

            <el-alert type="info" :closable="false" style="margin-top: 20px">
              设置领养偏好后，系统将根据您的偏好为您推荐合适的宠物，帮助您更快找到心仪的伙伴
            </el-alert>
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
import * as userApi from '@/api/user'

const route = useRoute()
const loading = ref(false)
const saving = ref(false)
const userInfo = ref({})
const activeMenu = computed(() => route.path)

const preference = ref({
  preferredSpecies: '',
  preferredBreed: '',
  preferredMinAge: null,
  preferredMaxAge: null,
  preferredGender: ''
})

const fetchPreference = async () => {
  loading.value = true
  try {
    const result = await userApi.getPreference()
    if (result) {
      preference.value = {
        preferredSpecies: result.preferredSpecies || '',
        preferredBreed: result.preferredBreed || '',
        preferredMinAge: result.preferredMinAge || null,
        preferredMaxAge: result.preferredMaxAge || null,
        preferredGender: result.preferredGender || ''
      }
    }
  } catch (error) {
    console.error('获取偏好失败:', error)
  } finally {
    loading.value = false
  }
}

const savePreference = async () => {
  saving.value = true
  try {
    await userApi.updatePreference(preference.value)
    ElMessage.success('偏好设置已保存')
  } catch (error) {
    ElMessage.error('保存失败')
    console.error(error)
  } finally {
    saving.value = false
  }
}

const resetPreference = () => {
  preference.value = {
    preferredSpecies: '',
    preferredBreed: '',
    preferredMinAge: null,
    preferredMaxAge: null,
    preferredGender: ''
  }
  ElMessage.success('已重置偏好设置')
}

onMounted(() => {
  const user = localStorage.getItem('user')
  if (user) {
    userInfo.value = JSON.parse(user)
  }
  fetchPreference()
})
</script>

<style scoped>
.preference-page { min-height: calc(100vh - 60px); background: var(--bg-color); padding: var(--space-xl) 0; }
.profile-layout { display: flex; gap: var(--space-xl); }
.profile-sidebar { width: 240px; flex-shrink: 0; }
.user-card { background: white; border-radius: var(--radius-lg); padding: var(--space-xl); text-align: center; margin-bottom: var(--space-md); box-shadow: var(--shadow-sm); }
.user-card h3 { margin: var(--space-md) 0 var(--space-sm); color: var(--text-primary); }
.user-role { color: var(--text-tertiary); font-size: 14px; }
.profile-content { flex: 1; min-width: 0; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
@media (max-width: 768px) { .profile-layout { flex-direction: column; } .profile-sidebar { width: 100%; } }
</style>
